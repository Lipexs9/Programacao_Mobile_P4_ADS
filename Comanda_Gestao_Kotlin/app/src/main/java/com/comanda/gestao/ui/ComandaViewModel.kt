package com.comanda.gestao.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.comanda.gestao.data.ComandaComItens
import com.comanda.gestao.data.ComandaRepository
import com.comanda.gestao.data.ItemComandaEntity
import com.comanda.gestao.data.ResultadoEdicao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** O que a tela de busca deve mostrar. */
sealed interface EstadoBusca {
    /** Campo vazio. */
    data object Ocioso : EstadoBusca

    /** Texto que não é um número. */
    data object Invalida : EstadoBusca

    /** Lista vazia = nenhuma comanda aberta encontrada. */
    data class Resultado(val comandas: List<ComandaComItens>) : EstadoBusca
}

/** Avisos pontuais para as telas (toast/snackbar). */
sealed interface EventoComanda {
    data class ItemRemovido(val nomeProduto: String) : EventoComanda

    /** Item inexistente ou comanda já fechada. */
    data object OperacaoNaoRealizada : EventoComanda

    data class QuantidadeInvalida(val maximo: Int) : EventoComanda
}

/**
 * [escopo] existe para os testes poderem rodar sem Android; no app fica nulo
 * e o ViewModel usa o viewModelScope.
 */
class ComandaViewModel(
    private val repositorio: ComandaRepository,
    escopo: CoroutineScope? = null,
) : ViewModel() {

    private val escopoDeTrabalho: CoroutineScope by lazy { escopo ?: viewModelScope }

    // ---- Comandas abertas ----

    val abertas: Flow<List<ComandaComItens>> = repositorio.abertas()

    fun comanda(numero: Long): Flow<ComandaComItens?> = repositorio.comanda(numero)

    // ---- Busca ----

    private val consulta = MutableStateFlow("")

    /** Último texto digitado (sobrevive à rotação de tela). */
    val textoDaBusca: StateFlow<String> = consulta

    @OptIn(ExperimentalCoroutinesApi::class)
    val busca: Flow<EstadoBusca> = consulta.flatMapLatest { texto ->
        val limpo = texto.trim()
        val numero = limpo.toLongOrNull()
        when {
            limpo.isEmpty() -> flowOf(EstadoBusca.Ocioso)
            numero == null || numero < 0 -> flowOf(EstadoBusca.Invalida)
            else -> repositorio.buscar(numero).map { EstadoBusca.Resultado(it) }
        }
    }

    fun buscar(texto: String) {
        consulta.value = texto
    }

    // ---- Edição ----

    private val _eventos = MutableSharedFlow<EventoComanda>(extraBufferCapacity = 16)
    val eventos: SharedFlow<EventoComanda> = _eventos.asSharedFlow()

    fun aumentarQuantidade(item: ItemComandaEntity) = alterar(item, item.quantidade + 1)

    /** Chegando a zero o item é removido. */
    fun diminuirQuantidade(item: ItemComandaEntity) = alterar(item, item.quantidade - 1)

    fun removerItem(item: ItemComandaEntity) {
        escopoDeTrabalho.launch {
            if (repositorio.removerItem(item.id)) {
                _eventos.tryEmit(EventoComanda.ItemRemovido(item.nomeProduto))
            } else {
                _eventos.tryEmit(EventoComanda.OperacaoNaoRealizada)
            }
        }
    }

    /** Em caso de sucesso a tela percebe pelo fluxo da comanda (aberta = false). */
    fun fecharComanda(numero: Long) {
        escopoDeTrabalho.launch {
            if (!repositorio.fecharComanda(numero)) {
                _eventos.tryEmit(EventoComanda.OperacaoNaoRealizada)
            }
        }
    }

    fun gerarDadosDeExemplo() {
        escopoDeTrabalho.launch { repositorio.criarDadosDeExemplo() }
    }

    private fun alterar(item: ItemComandaEntity, novaQuantidade: Int) {
        escopoDeTrabalho.launch {
            when (repositorio.alterarQuantidade(item.id, novaQuantidade)) {
                ResultadoEdicao.ATUALIZADO -> Unit
                ResultadoEdicao.REMOVIDO -> _eventos.tryEmit(EventoComanda.ItemRemovido(item.nomeProduto))
                ResultadoEdicao.NAO_ALTERADO -> _eventos.tryEmit(EventoComanda.OperacaoNaoRealizada)
                ResultadoEdicao.INVALIDO ->
                    _eventos.tryEmit(EventoComanda.QuantidadeInvalida(ComandaRepository.MAX_QUANTIDADE))
            }
        }
    }
}

class ComandaViewModelFactory(private val repositorio: ComandaRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ComandaViewModel::class.java)) {
            "ViewModel desconhecido: ${modelClass.name}"
        }
        return ComandaViewModel(repositorio) as T
    }
}
