package com.comanda.gestao.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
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
import com.comanda.gestao.data.ItemComandaEntity
import com.comanda.gestao.data.formatarReais
import com.comanda.gestao.data.novaFabricaDeViewModel
import kotlinx.coroutines.launch

/** Itens de uma comanda: mudar quantidade, remover item e fechar a comanda. */
class DetalheComandaActivity : AppCompatActivity() {

    private val viewModel: ComandaViewModel by viewModels { novaFabricaDeViewModel() }

    private var numero: Long = -1
    private var comandaAtual: ComandaComItens? = null

    private val adapter = ItensAdapter(
        aoAumentar = { viewModel.aumentarQuantidade(it) },
        aoDiminuir = { item ->
            // No 1 o "−" removeria o item, então pedimos confirmação.
            if (item.quantidade <= 1) confirmarRemocao(item) else viewModel.diminuirQuantidade(item)
        },
        aoRemover = { confirmarRemocao(it) },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhe_comanda)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        numero = intent.getLongExtra(EXTRA_NUMERO, -1)
        if (numero < 0) {
            finish()
            return
        }

        val lista = findViewById<RecyclerView>(R.id.listaItens)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adapter
        findViewById<Button>(R.id.botaoFechar).setOnClickListener { confirmarFechamento() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.comanda(numero).collect { comanda ->
                        when {
                            comanda == null -> finish()
                            !comanda.comanda.aberta -> {
                                Toast.makeText(
                                    applicationContext,
                                    R.string.comanda_fechada,
                                    Toast.LENGTH_SHORT,
                                ).show()
                                finish()
                            }
                            else -> mostrar(comanda)
                        }
                    }
                }
                launch { viewModel.eventos.collect { avisar(it) } }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun mostrar(comanda: ComandaComItens) {
        comandaAtual = comanda
        title = getString(R.string.titulo_detalhe, comanda.comanda.numero)
        findViewById<TextView>(R.id.textoCabecalho).text =
            getString(R.string.cabecalho_detalhe, comanda.comanda.mesa)
        findViewById<TextView>(R.id.textoTotal).text =
            getString(R.string.total_label, formatarReais(comanda.total))
        findViewById<View>(R.id.textoSemItens).visibility =
            if (comanda.itens.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(comanda.itens)
    }

    private fun avisar(evento: EventoComanda) {
        val mensagem = when (evento) {
            is EventoComanda.ItemRemovido -> getString(R.string.item_removido, evento.nomeProduto)
            EventoComanda.OperacaoNaoRealizada -> getString(R.string.operacao_nao_realizada)
            is EventoComanda.QuantidadeInvalida -> getString(R.string.quantidade_maxima, evento.maximo)
        }
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
    }

    private fun confirmarRemocao(item: ItemComandaEntity) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialogo_remover_titulo)
            .setMessage(getString(R.string.dialogo_remover_mensagem, item.nomeProduto))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.remover) { _, _ -> viewModel.removerItem(item) }
            .show()
    }

    private fun confirmarFechamento() {
        val comanda = comandaAtual ?: return
        AlertDialog.Builder(this)
            .setTitle(R.string.dialogo_fechar_titulo)
            .setMessage(
                getString(
                    R.string.dialogo_fechar_mensagem,
                    comanda.comanda.mesa,
                    formatarReais(comanda.total),
                ),
            )
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.fechar) { _, _ -> viewModel.fecharComanda(numero) }
            .show()
    }

    companion object {
        private const val EXTRA_NUMERO = "numero_comanda"

        fun intent(contexto: Context, numeroDaComanda: Long): Intent =
            Intent(contexto, DetalheComandaActivity::class.java).putExtra(EXTRA_NUMERO, numeroDaComanda)
    }
}

class ItensAdapter(
    private val aoAumentar: (ItemComandaEntity) -> Unit,
    private val aoDiminuir: (ItemComandaEntity) -> Unit,
    private val aoRemover: (ItemComandaEntity) -> Unit,
) : ListAdapter<ItemComandaEntity, ItensAdapter.Holder>(Diferenca) {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val nome: TextView = view.findViewById(R.id.textoNome)
        val precoUnitario: TextView = view.findViewById(R.id.textoPrecoUnitario)
        val quantidade: TextView = view.findViewById(R.id.textoQuantidade)
        val totalDoItem: TextView = view.findViewById(R.id.textoTotalItem)
        val menos: Button = view.findViewById(R.id.botaoMenos)
        val mais: Button = view.findViewById(R.id.botaoMais)
        val remover: Button = view.findViewById(R.id.botaoRemover)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_item_comanda, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.nome.text = item.nomeProduto
        holder.precoUnitario.text = formatarReais(item.preco)
        holder.quantidade.text = item.quantidade.toString()
        holder.totalDoItem.text = formatarReais(item.total)
        holder.menos.setOnClickListener { aoDiminuir(item) }
        holder.mais.setOnClickListener { aoAumentar(item) }
        holder.remover.setOnClickListener { aoRemover(item) }
    }

    private object Diferenca : DiffUtil.ItemCallback<ItemComandaEntity>() {
        override fun areItemsTheSame(a: ItemComandaEntity, b: ItemComandaEntity) = a.id == b.id

        override fun areContentsTheSame(a: ItemComandaEntity, b: ItemComandaEntity) = a == b
    }
}
