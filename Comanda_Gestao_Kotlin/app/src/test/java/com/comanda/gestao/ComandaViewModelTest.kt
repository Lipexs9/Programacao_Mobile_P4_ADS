package com.comanda.gestao

import com.comanda.gestao.data.ComandaEntity
import com.comanda.gestao.data.ComandaRepository
import com.comanda.gestao.data.ItemComandaEntity
import com.comanda.gestao.ui.ComandaViewModel
import com.comanda.gestao.ui.EstadoBusca
import com.comanda.gestao.ui.EventoComanda
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Roda sem Android: o escopo é Dispatchers.Unconfined e o DAO é em memória,
 * então cada ação termina antes da próxima linha do teste.
 */
class ComandaViewModelTest {

    private lateinit var dao: FakeComandaDao
    private lateinit var vm: ComandaViewModel
    private val eventos = mutableListOf<EventoComanda>()
    private var coletor: Job? = null

    @Before
    fun preparar() {
        dao = FakeComandaDao()
        vm = ComandaViewModel(ComandaRepository(dao), CoroutineScope(Dispatchers.Unconfined))
        coletor = CoroutineScope(Dispatchers.Unconfined).launch { vm.eventos.toList(eventos) }
    }

    @After
    fun encerrar() {
        coletor?.cancel()
    }

    private suspend fun criarComanda(mesa: Int, vararg itens: Triple<String, Int, Int>): Long {
        val numero = dao.inserirComanda(ComandaEntity(mesa = mesa))
        for ((nome, preco, qtd) in itens) {
            dao.inserirItem(ItemComandaEntity(comandaNumero = numero, nomeProduto = nome, preco = preco, quantidade = qtd))
        }
        return numero
    }

    private suspend fun item(numero: Long, indice: Int = 0): ItemComandaEntity =
        vm.comanda(numero).first()!!.itens[indice]

    // ---- visualização ----

    @Test
    fun abertas_acompanhaMudancasEmTempoReal() = runBlocking {
        assertTrue(vm.abertas.first().isEmpty())

        criarComanda(3)
        assertEquals(1, vm.abertas.first().size)

        criarComanda(1)
        assertEquals(listOf(1, 3), vm.abertas.first().map { it.comanda.mesa })
    }

    // ---- quantidade ----

    @Test
    fun aumentarQuantidade_soma1() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))

        vm.aumentarQuantidade(item(n))

        assertEquals(3, item(n).quantidade)
        assertTrue(eventos.isEmpty())
    }

    @Test
    fun diminuirQuantidade_subtrai1() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))

        vm.diminuirQuantidade(item(n))

        assertEquals(1, item(n).quantidade)
        assertTrue(eventos.isEmpty())
    }

    @Test
    fun diminuirQuantidade_noUmRemoveEAvisa() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 1), Triple("Burger", 2200, 1))

        vm.diminuirQuantidade(item(n, 0))

        assertEquals(listOf("Burger"), vm.comanda(n).first()!!.itens.map { it.nomeProduto })
        assertEquals(listOf<EventoComanda>(EventoComanda.ItemRemovido("Refri")), eventos)
    }

    @Test
    fun aumentarQuantidade_noLimiteAvisaEMantem() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, ComandaRepository.MAX_QUANTIDADE))

        vm.aumentarQuantidade(item(n))

        assertEquals(ComandaRepository.MAX_QUANTIDADE, item(n).quantidade)
        assertEquals(
            listOf<EventoComanda>(EventoComanda.QuantidadeInvalida(ComandaRepository.MAX_QUANTIDADE)),
            eventos,
        )
    }

    @Test
    fun alterarQuantidade_deComandaFechadaAvisaQueNaoFoiPossivel() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))
        val antigo = item(n)
        vm.fecharComanda(n)

        vm.aumentarQuantidade(antigo)
        vm.diminuirQuantidade(antigo)

        assertEquals(2, item(n).quantidade)
        assertEquals(listOf<EventoComanda>(EventoComanda.OperacaoNaoRealizada, EventoComanda.OperacaoNaoRealizada), eventos)
    }

    // ---- remoção e fechamento ----

    @Test
    fun removerItem_removeEAvisa() = runBlocking {
        val n = criarComanda(1, Triple("Refri", 600, 2))

        vm.removerItem(item(n))

        assertTrue(vm.comanda(n).first()!!.itens.isEmpty())
        assertEquals(listOf<EventoComanda>(EventoComanda.ItemRemovido("Refri")), eventos)
    }

    @Test
    fun removerItem_inexistenteAvisaQueNaoFoiPossivel() = runBlocking {
        vm.removerItem(ItemComandaEntity(id = 99, comandaNumero = 1, nomeProduto = "Fantasma", preco = 100))

        assertEquals(listOf<EventoComanda>(EventoComanda.OperacaoNaoRealizada), eventos)
    }

    @Test
    fun fecharComanda_saiDasAbertasEFicaMarcadaComoFechada() = runBlocking {
        val n = criarComanda(2, Triple("Refri", 600, 1))

        vm.fecharComanda(n)

        assertTrue(vm.abertas.first().isEmpty())
        assertFalse(vm.comanda(n).first()!!.comanda.aberta)
        assertTrue(eventos.isEmpty())
    }

    @Test
    fun fecharComanda_deNovoAvisaQueNaoFoiPossivel() = runBlocking {
        val n = criarComanda(2)

        vm.fecharComanda(n)
        vm.fecharComanda(n)

        assertEquals(listOf<EventoComanda>(EventoComanda.OperacaoNaoRealizada), eventos)
    }

    // ---- busca ----

    @Test
    fun busca_comecaOciosaEFicaOciosaComTextoEmBranco() = runBlocking {
        assertEquals(EstadoBusca.Ocioso, vm.busca.first())

        vm.buscar("   ")

        assertEquals(EstadoBusca.Ocioso, vm.busca.first())
    }

    @Test
    fun busca_textoNaoNumericoOuNegativoEInvalido() = runBlocking {
        for (texto in listOf("abc", "2a", "-3", "1.5", "99999999999999999999")) {
            vm.buscar(texto)
            assertEquals("texto: $texto", EstadoBusca.Invalida, vm.busca.first())
        }
    }

    @Test
    fun busca_achaPorMesaIgnorandoEspacos() = runBlocking {
        val n = criarComanda(8, Triple("Refri", 600, 1))
        criarComanda(9)

        vm.buscar("  8 ")

        val estado = vm.busca.first() as EstadoBusca.Resultado
        assertEquals(listOf(n), estado.comandas.map { it.comanda.numero })
    }

    @Test
    fun busca_semResultadoDevolveListaVazia() = runBlocking {
        criarComanda(1)

        vm.buscar("55")

        assertEquals(EstadoBusca.Resultado(emptyList()), vm.busca.first())
    }

    @Test
    fun busca_acompanhaMudancasDosDados() = runBlocking {
        val n = criarComanda(4)
        vm.buscar("4")
        assertEquals(1, (vm.busca.first() as EstadoBusca.Resultado).comandas.size)

        vm.fecharComanda(n)

        assertEquals(EstadoBusca.Resultado(emptyList()), vm.busca.first())
    }

    @Test
    fun busca_guardaOUltimoTexto() {
        vm.buscar("12")

        assertEquals("12", vm.textoDaBusca.value)
    }

    // ---- exemplo ----

    @Test
    fun gerarDadosDeExemplo_preencheAsComandasAbertas() = runBlocking {
        vm.gerarDadosDeExemplo()

        assertEquals(3, vm.abertas.first().size)
    }
}
