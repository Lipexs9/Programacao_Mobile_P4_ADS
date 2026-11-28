package com.comanda.gestao

import com.comanda.gestao.data.ComandaEntity
import com.comanda.gestao.data.ComandaRepository
import com.comanda.gestao.data.ItemComandaEntity
import com.comanda.gestao.data.ResultadoEdicao
import com.comanda.gestao.data.formatarReais
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ComandaRepositoryTest {

    private lateinit var dao: FakeComandaDao
    private lateinit var repo: ComandaRepository

    @Before
    fun preparar() {
        dao = FakeComandaDao()
        repo = ComandaRepository(dao)
    }

    private suspend fun criarComanda(mesa: Int, vararg itens: Triple<String, Int, Int>): Long {
        val numero = dao.inserirComanda(ComandaEntity(mesa = mesa))
        for ((nome, preco, qtd) in itens) {
            dao.inserirItem(ItemComandaEntity(comandaNumero = numero, nomeProduto = nome, preco = preco, quantidade = qtd))
        }
        return numero
    }

    private suspend fun idDoItem(numero: Long, indice: Int = 0): Long =
        repo.comanda(numero).first()!!.itens[indice].id

    // ---- visualização ----

    @Test
    fun abertas_listaSoAbertasOrdenadasPorMesa() = runBlocking {
        val c5 = criarComanda(5)
        criarComanda(2)
        val fechada = criarComanda(1)
        repo.fecharComanda(fechada)

        val mesas = repo.abertas().first().map { it.comanda.mesa }

        assertEquals(listOf(2, 5), mesas)
        assertTrue(repo.abertas().first().any { it.comanda.numero == c5 })
    }

    @Test
    fun comanda_calculaTotalEUnidades() = runBlocking {
        val n = criarComanda(3, Triple("Refri", 600, 2), Triple("Burger", 2200, 1))

        val comanda = repo.comanda(n).first()!!

        assertEquals(3400, comanda.total)
        assertEquals(3, comanda.totalDeUnidades)
    }

    @Test
    fun comanda_inexistenteDevolveNulo() = runBlocking {
        assertNull(repo.comanda(999).first())
    }

    @Test
    fun comanda_itensVemNaOrdemDeLancamento() = runBlocking {
        val n = criarComanda(1, Triple("A", 100, 1), Triple("B", 200, 1), Triple("C", 300, 1))

        assertEquals(listOf("A", "B", "C"), repo.comanda(n).first()!!.itens.map { it.nomeProduto })
    }

    // ---- edição de quantidade ----

    @Test
    fun alterarQuantidade_atualizaOItemEOTotal() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 1))

        val resultado = repo.alterarQuantidade(idDoItem(n), 4)

        assertEquals(ResultadoEdicao.ATUALIZADO, resultado)
        val comanda = repo.comanda(n).first()!!
        assertEquals(4, comanda.itens[0].quantidade)
        assertEquals(2400, comanda.total)
    }

    @Test
    fun alterarQuantidade_zeroRemoveOItem() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 1), Triple("Burger", 2200, 1))

        val resultado = repo.alterarQuantidade(idDoItem(n, 0), 0)

        assertEquals(ResultadoEdicao.REMOVIDO, resultado)
        assertEquals(listOf("Burger"), repo.comanda(n).first()!!.itens.map { it.nomeProduto })
    }

    @Test
    fun alterarQuantidade_negativaEInvalidaESemEfeito() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))

        val resultado = repo.alterarQuantidade(idDoItem(n), -1)

        assertEquals(ResultadoEdicao.INVALIDO, resultado)
        assertEquals(2, repo.comanda(n).first()!!.itens[0].quantidade)
    }

    @Test
    fun alterarQuantidade_acimaDoLimiteEInvalida() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))

        assertEquals(ResultadoEdicao.ATUALIZADO, repo.alterarQuantidade(idDoItem(n), ComandaRepository.MAX_QUANTIDADE))
        assertEquals(ResultadoEdicao.INVALIDO, repo.alterarQuantidade(idDoItem(n), ComandaRepository.MAX_QUANTIDADE + 1))
        assertEquals(ComandaRepository.MAX_QUANTIDADE, repo.comanda(n).first()!!.itens[0].quantidade)
    }

    @Test
    fun alterarQuantidade_itemInexistenteNaoAltera() = runBlocking {
        assertEquals(ResultadoEdicao.NAO_ALTERADO, repo.alterarQuantidade(12345, 3))
        assertEquals(ResultadoEdicao.NAO_ALTERADO, repo.alterarQuantidade(12345, 0))
    }

    @Test
    fun alterarQuantidade_naoEditaComandaFechada() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))
        val id = idDoItem(n)
        repo.fecharComanda(n)

        assertEquals(ResultadoEdicao.NAO_ALTERADO, repo.alterarQuantidade(id, 5))
        assertEquals(ResultadoEdicao.NAO_ALTERADO, repo.alterarQuantidade(id, 0))
        assertEquals(2, repo.comanda(n).first()!!.itens[0].quantidade)
    }

    // ---- remoção e fechamento ----

    @Test
    fun removerItem_removeEDevolveTrue() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))

        assertTrue(repo.removerItem(idDoItem(n)))
        assertTrue(repo.comanda(n).first()!!.itens.isEmpty())
    }

    @Test
    fun removerItem_inexistenteOuDeComandaFechadaDevolveFalse() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))
        val id = idDoItem(n)
        repo.fecharComanda(n)

        assertFalse(repo.removerItem(id))
        assertFalse(repo.removerItem(777))
        assertEquals(1, repo.comanda(n).first()!!.itens.size)
    }

    @Test
    fun fecharComanda_tiraDasAbertasMasMantemOsDados() = runBlocking {
        val n = criarComanda(4, Triple("Refri", 600, 2))

        assertTrue(repo.fecharComanda(n))

        assertTrue(repo.abertas().first().isEmpty())
        val fechada = repo.comanda(n).first()
        assertNotNull(fechada)
        assertFalse(fechada!!.comanda.aberta)
        assertEquals(1200, fechada.total)
    }

    @Test
    fun fecharComanda_segundaVezOuInexistenteDevolveFalse() = runBlocking {
        val n = criarComanda(4)

        assertTrue(repo.fecharComanda(n))
        assertFalse(repo.fecharComanda(n))
        assertFalse(repo.fecharComanda(999))
    }

    // ---- busca ----

    @Test
    fun buscar_porNumeroDeMesa() = runBlocking {
        criarComanda(2)
        val c = criarComanda(8)
        criarComanda(9)

        val achadas = repo.buscar(8).first()

        assertEquals(listOf(c), achadas.map { it.comanda.numero })
    }

    @Test
    fun buscar_porNumeroDaComanda() = runBlocking {
        criarComanda(10) // comanda 1, mesa 10
        val c2 = criarComanda(20) // comanda 2, mesa 20

        val achadas = repo.buscar(c2).first()

        assertEquals(listOf(20), achadas.map { it.comanda.mesa })
    }

    @Test
    fun buscar_numeroQueEMesaDeUmaENumeroDeOutraTrazAsDuas() = runBlocking {
        criarComanda(2) // comanda 1, mesa 2
        criarComanda(1) // comanda 2, mesa 1
        criarComanda(2) // comanda 3, mesa 2

        // 2 é mesa das comandas 1 e 3 e número da comanda 2
        val achadas = repo.buscar(2).first()

        assertEquals(listOf(1L, 2L, 3L), achadas.map { it.comanda.numero }.sorted())
    }

    @Test
    fun buscar_ignoraComandasFechadasENaoAcha() = runBlocking {
        val n = criarComanda(6)
        assertEquals(1, repo.buscar(6).first().size)

        repo.fecharComanda(n)

        assertTrue(repo.buscar(6).first().isEmpty())
        assertTrue(repo.buscar(4242).first().isEmpty())
    }

    // ---- extras ----

    @Test
    fun criarDadosDeExemplo_criaComandasAbertasComItens() = runBlocking {
        repo.criarDadosDeExemplo()

        val abertas = repo.abertas().first()

        assertEquals(3, abertas.size)
        assertTrue(abertas.all { it.itens.isNotEmpty() && it.total > 0 })
    }

    @Test
    fun formatarReais_formataCentavos() {
        assertEquals("R$ 0,00", formatarReais(0))
        assertEquals("R$ 0,05", formatarReais(5))
        assertEquals("R$ 12,50", formatarReais(1250))
        assertEquals("R$ 1000,00", formatarReais(100000))
        assertEquals("-R$ 3,40", formatarReais(-340))
    }
}
