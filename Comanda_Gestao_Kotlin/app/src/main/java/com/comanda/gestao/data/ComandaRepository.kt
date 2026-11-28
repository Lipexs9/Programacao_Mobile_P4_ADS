package com.comanda.gestao.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ResultadoEdicao {
    ATUALIZADO,
    REMOVIDO,
    NAO_ALTERADO, // item não existe ou a comanda já está fechada
    INVALIDO, // quantidade negativa ou acima do limite
}

class ComandaRepository(private val dao: ComandaDao) {

    fun abertas(): Flow<List<ComandaComItens>> = dao.observarAbertas().map(::ordenar)

    fun comanda(numero: Long): Flow<ComandaComItens?> =
        dao.observarComanda(numero).map { it?.comItensOrdenados() }

    /** O número buscado vale como mesa ou como número da comanda. Só comandas abertas. */
    fun buscar(numero: Long): Flow<List<ComandaComItens>> =
        dao.buscarAbertasPorMesaOuNumero(numero).map(::ordenar)

    /** Quantidade 0 remove o item. */
    suspend fun alterarQuantidade(itemId: Long, quantidade: Int): ResultadoEdicao {
        if (quantidade < 0 || quantidade > MAX_QUANTIDADE) return ResultadoEdicao.INVALIDO
        if (quantidade == 0) {
            return if (dao.removerItem(itemId) > 0) ResultadoEdicao.REMOVIDO else ResultadoEdicao.NAO_ALTERADO
        }
        return if (dao.atualizarQuantidade(itemId, quantidade) > 0) {
            ResultadoEdicao.ATUALIZADO
        } else {
            ResultadoEdicao.NAO_ALTERADO
        }
    }

    suspend fun removerItem(itemId: Long): Boolean = dao.removerItem(itemId) > 0

    /** false se a comanda não existe ou já estava fechada. */
    suspend fun fecharComanda(numero: Long): Boolean = dao.fecharComanda(numero) > 0

    /** Cria algumas comandas abertas para poder testar o módulo sem o resto do app. */
    suspend fun criarDadosDeExemplo() {
        val exemplos = listOf(
            2 to listOf(Triple("Refrigerante lata", 600, 2), Triple("X-Burger", 2200, 2)),
            5 to listOf(
                Triple("Porção de batata", 3200, 1),
                Triple("Suco de laranja", 900, 3),
                Triple("Água sem gás", 400, 1),
            ),
            7 to listOf(Triple("Pizza grande", 5800, 1)),
        )
        for ((mesa, itens) in exemplos) {
            val numero = dao.inserirComanda(ComandaEntity(mesa = mesa))
            for ((nome, preco, quantidade) in itens) {
                dao.inserirItem(
                    ItemComandaEntity(
                        comandaNumero = numero,
                        nomeProduto = nome,
                        preco = preco,
                        quantidade = quantidade,
                    ),
                )
            }
        }
    }

    private fun ordenar(lista: List<ComandaComItens>) = lista.map { it.comItensOrdenados() }

    private fun ComandaComItens.comItensOrdenados() = copy(itens = itens.sortedBy { it.id })

    companion object {
        const val MAX_QUANTIDADE = 99
    }
}
