package com.comanda.gestao.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comanda.gestao.R
import com.comanda.gestao.data.ComandaComItens
import com.comanda.gestao.data.formatarReais
import com.comanda.gestao.data.novaFabricaDeViewModel
import kotlinx.coroutines.launch

/** Tela inicial: todas as comandas abertas. Toque abre o detalhe; a lupa abre a busca. */
class ComandasAbertasActivity : AppCompatActivity() {

    private val viewModel: ComandaViewModel by viewModels { novaFabricaDeViewModel() }

    private val adapter = ComandasAdapter { comanda ->
        startActivity(DetalheComandaActivity.intent(this, comanda.comanda.numero))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comandas_abertas)
        title = getString(R.string.titulo_comandas_abertas)

        val lista = findViewById<RecyclerView>(R.id.listaComandas)
        val estadoVazio = findViewById<View>(R.id.estadoVazio)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adapter
        findViewById<Button>(R.id.botaoExemplo).setOnClickListener { viewModel.gerarDadosDeExemplo() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.abertas.collect { comandas ->
                    adapter.submitList(comandas)
                    estadoVazio.visibility = if (comandas.isEmpty()) View.VISIBLE else View.GONE
                    lista.visibility = if (comandas.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_comandas_abertas, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.acaoBuscar -> {
                startActivity(Intent(this, BuscaMesaActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
}

/** Lista de comandas; também é usada pela tela de busca. */
class ComandasAdapter(
    private val aoClicar: (ComandaComItens) -> Unit,
) : ListAdapter<ComandaComItens, ComandasAdapter.Holder>(Diferenca) {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.textoTitulo)
        val resumo: TextView = view.findViewById(R.id.textoResumo)
        val observacao: TextView = view.findViewById(R.id.textoObservacao)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_comanda, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val contexto = holder.itemView.context
        val unidades = item.totalDeUnidades
        holder.titulo.text =
            contexto.getString(R.string.mesa_comanda, item.comanda.mesa, item.comanda.numero)
        holder.resumo.text = contexto.getString(
            R.string.resumo_comanda,
            contexto.resources.getQuantityString(R.plurals.itens, unidades, unidades),
            formatarReais(item.total),
        )
        holder.observacao.text = item.comanda.observacao
        holder.observacao.visibility = if (item.comanda.observacao.isBlank()) View.GONE else View.VISIBLE
        holder.itemView.setOnClickListener { aoClicar(item) }
    }

    private object Diferenca : DiffUtil.ItemCallback<ComandaComItens>() {
        override fun areItemsTheSame(a: ComandaComItens, b: ComandaComItens) =
            a.comanda.numero == b.comanda.numero

        override fun areContentsTheSame(a: ComandaComItens, b: ComandaComItens) = a == b
    }
}
