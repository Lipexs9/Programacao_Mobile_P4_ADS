package com.comanda.gestao

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.comanda.gestao.data.ComandaDao
import com.comanda.gestao.data.ComandaDatabase
import com.comanda.gestao.data.ComandaEntity
import com.comanda.gestao.data.ItemComandaEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Testa as consultas SQL reais com Room em memória. Rode com: ./gradlew connectedAndroidTest */
@RunWith(AndroidJUnit4::class)
class ComandaDaoTest {

    private lateinit var banco: ComandaDatabase
    private lateinit var dao: ComandaDao

    @Before
    fun abrirBanco() {
        val contexto: Context = InstrumentationRegistry.getInstrumentation().targetContext
        banco = Room.inMemoryDatabaseBuilder(contexto, ComandaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = banco.comandaDao()
    }

    @After
    fun fecharBanco() {
        banco.close()
    }

    private suspend fun criar(mesa: Int, vararg itens: Triple<String, Int, Int>): Long {
        val numero = dao.inserirComanda(ComandaEntity(mesa = mesa))
        for ((nome, preco, qtd) in itens) {
            dao.inserirItem(ItemComandaEntity(comandaNumero = numero, nomeProduto = nome, preco = preco, quantidade = qtd))
        }
        return numero
    }

    @Test
    fun abertas_trazSoAbertasOrdenadasPorMesaComItens() = runBlocking {
        criar(5, Triple("Refri", 600, 2))
        criar(2)
        val fechada = criar(1)
        dao.fecharComanda(fechada)

        val abertas = dao.observarAbertas().first()

        assertEquals(listOf(2, 5), abertas.map { it.comanda.mesa })
        assertEquals(1200, abertas[1].total)
    }

    @Test
    fun atualizarERemoverItem_funcionamSoEmComandaAberta() = runBlocking {
        val n = criar(1, Triple("Refri", 600, 1))
        val id = dao.observarComanda(n).first()!!.itens[0].id

        assertEquals(1, dao.atualizarQuantidade(id, 3))
        assertEquals(3, dao.observarComanda(n).first()!!.itens[0].quantidade)

        assertEquals(1, dao.fecharComanda(n))
        assertEquals(0, dao.atualizarQuantidade(id, 9))
        assertEquals(0, dao.removerItem(id))
        assertEquals(3, dao.observarComanda(n).first()!!.itens[0].quantidade)
    }

    @Test
    fun removerItem_apagaALinha() = runBlocking {
        val n = criar(1, Triple("Refri", 600, 1), Triple("Burger", 2200, 1))
        val id = dao.observarComanda(n).first()!!.itens[0].id

        assertEquals(1, dao.removerItem(id))

        assertEquals(1, dao.observarComanda(n).first()!!.itens.size)
        assertEquals(0, dao.removerItem(id))
    }

    @Test
    fun fecharComanda_soFechaUmaVez() = runBlocking {
        val n = criar(1)

        assertEquals(1, dao.fecharComanda(n))
        assertEquals(0, dao.fecharComanda(n))
        assertEquals(0, dao.fecharComanda(999))
        assertTrue(dao.observarAbertas().first().isEmpty())
        assertEquals(false, dao.observarComanda(n).first()!!.comanda.aberta)
    }

    @Test
    fun busca_valeComoMesaOuNumeroDaComanda() = runBlocking {
        criar(2) // comanda 1, mesa 2
        criar(1) // comanda 2, mesa 1
        criar(2) // comanda 3, mesa 2

        val achadas = dao.buscarAbertasPorMesaOuNumero(2).first()

        assertEquals(listOf(1L, 2L, 3L), achadas.map { it.comanda.numero }.sorted())
        assertTrue(dao.buscarAbertasPorMesaOuNumero(77).first().isEmpty())
    }

    @Test
    fun observarComanda_inexistenteDevolveNulo() = runBlocking {
        assertNull(dao.observarComanda(404).first())
    }
}
