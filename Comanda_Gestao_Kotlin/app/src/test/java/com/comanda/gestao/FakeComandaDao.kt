package com.comanda.gestao

import com.comanda.gestao.data.ComandaComItens
import com.comanda.gestao.data.ComandaDao
import com.comanda.gestao.data.ComandaEntity
import com.comanda.gestao.data.ItemComandaEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * DAO em memória que imita as consultas SQL do ComandaDao real
 * (as consultas reais são testadas em androidTest/ComandaDaoTest).
 */
class FakeComandaDao : ComandaDao {

    private val comandas = MutableStateFlow<List<ComandaEntity>>(emptyList())
    private val itens = MutableStateFlow<List<ItemComandaEntity>>(emptyList())
    private var proximaComanda = 1L
    private var proximoItem = 1L

    private val tudo: Flow<List<ComandaComItens>> = combine(comandas, itens) { cs, its ->
        cs.map { c -> ComandaComItens(c, its.filter { it.comandaNumero == c.numero }) }
    }

    private fun ordenadas(lista: List<ComandaComItens>) =
        lista.sortedWith(compareBy({ it.comanda.mesa }, { it.comanda.numero }))

    private fun comandaEstaAberta(numero: Long) = comandas.value.any { it.numero == numero && it.aberta }

    override suspend fun inserirComanda(comanda: ComandaEntity): Long {
        val numero = if (comanda.numero == 0L) proximaComanda++ else comanda.numero
        comandas.value = comandas.value + comanda.copy(numero = numero)
        return numero
    }

    override suspend fun inserirItem(item: ItemComandaEntity): Long {
        val id = if (item.id == 0L) proximoItem++ else item.id
        itens.value = itens.value + item.copy(id = id)
        return id
    }

    override fun observarAbertas(): Flow<List<ComandaComItens>> =
        tudo.map { lista -> ordenadas(lista.filter { it.comanda.aberta }) }

    override fun observarComanda(numero: Long): Flow<ComandaComItens?> =
        tudo.map { lista -> lista.firstOrNull { it.comanda.numero == numero } }

    override fun buscarAbertasPorMesaOuNumero(numero: Long): Flow<List<ComandaComItens>> =
        tudo.map { lista ->
            ordenadas(
                lista.filter { it.comanda.aberta && (it.comanda.mesa.toLong() == numero || it.comanda.numero == numero) },
            )
        }

    override suspend fun atualizarQuantidade(itemId: Long, quantidade: Int): Int {
        val item = itens.value.firstOrNull { it.id == itemId } ?: return 0
        if (!comandaEstaAberta(item.comandaNumero)) return 0
        itens.value = itens.value.map { if (it.id == itemId) it.copy(quantidade = quantidade) else it }
        return 1
    }

    override suspend fun removerItem(itemId: Long): Int {
        val item = itens.value.firstOrNull { it.id == itemId } ?: return 0
        if (!comandaEstaAberta(item.comandaNumero)) return 0
        itens.value = itens.value.filter { it.id != itemId }
        return 1
    }

    override suspend fun fecharComanda(numero: Long): Int {
        if (!comandaEstaAberta(numero)) return 0
        comandas.value = comandas.value.map { if (it.numero == numero) it.copy(aberta = false) else it }
        return 1
    }
}
