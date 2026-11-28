package com.comanda.gestao.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.comanda.gestao.R
import com.comanda.gestao.data.novaFabricaDeViewModel
import kotlinx.coroutines.launch

/** Busca por número de mesa ou de comanda (só comandas abertas), atualizando enquanto digita. */
class BuscaMesaActivity : AppCompatActivity() {

    private val viewModel: ComandaViewModel by viewModels { novaFabricaDeViewModel() }

    private val adapter = ComandasAdapter { comanda ->
        startActivity(DetalheComandaActivity.intent(this, comanda.comanda.numero))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busca_mesa)
        title = getString(R.string.titulo_busca)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val campo = findViewById<EditText>(R.id.campoBusca)
        val mensagem = findViewById<TextView>(R.id.textoMensagem)
        val lista = findViewById<RecyclerView>(R.id.listaResultados)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adapter

        // Na rotação o campo restaura o próprio texto; só preenchemos se estiver vazio.
        if (campo.text.isNullOrEmpty()) campo.setText(viewModel.textoDaBusca.value)
        campo.doAfterTextChanged { viewModel.buscar(it?.toString().orEmpty()) }
        campo.setOnEditorActionListener { _, acao, _ ->
            if (acao == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.buscar(campo.text?.toString().orEmpty())
                true
            } else {
                false
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.busca.collect { estado ->
                    when (estado) {
                        EstadoBusca.Ocioso -> mostrarMensagem(mensagem, lista, R.string.busca_ocioso)
                        EstadoBusca.Invalida -> mostrarMensagem(mensagem, lista, R.string.busca_invalida)
                        is EstadoBusca.Resultado -> {
                            adapter.submitList(estado.comandas)
                            if (estado.comandas.isEmpty()) {
                                mostrarMensagem(mensagem, lista, R.string.busca_vazia)
                            } else {
                                mensagem.visibility = View.GONE
                                lista.visibility = View.VISIBLE
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun mostrarMensagem(mensagem: TextView, lista: RecyclerView, texto: Int) {
        adapter.submitList(emptyList())
        lista.visibility = View.GONE
        mensagem.setText(texto)
        mensagem.visibility = View.VISIBLE
    }
}
