// Detalhe de uma comanda: editar quantidade, remover item e fechar.
import 'package:material_ui/material_ui.dart';

import 'comanda_controller.dart';
import 'comandar_controller.dart' show formatarReais;
import 'tema.dart';

Future<bool> _confirmar(BuildContext context, String titulo, String texto,
    {String botao = 'Confirmar'}) async {
  final resposta = await showDialog<bool>(
    context: context,
    builder: (_) => AlertDialog(
      title: Text(titulo),
      content: Text(texto),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context, false),
          child: const Text('Cancelar'),
        ),
        FilledButton(
          onPressed: () => Navigator.pop(context, true),
          child: Text(botao),
        ),
      ],
    ),
  );
  return resposta == true;
}

class TelaDetalheComanda extends StatefulWidget {
  final int numero; // número da comanda no Hive

  const TelaDetalheComanda({super.key, required this.numero});

  @override
  State<TelaDetalheComanda> createState() => _TelaDetalheComandaState();
}

class _TelaDetalheComandaState extends State<TelaDetalheComanda> {
  final _controller = ComandaController();

  void _mensagem(String texto, {bool erro = false}) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(texto),
        backgroundColor: erro ? Colors.red.shade700 : verde,
      ),
    );
  }

  Future<void> _mudarQuantidade(int indice, int quantidade) async {
    final resultado =
        await _controller.alterarQuantidade(widget.numero, indice, quantidade);
    if (!mounted) return;
    if (resultado == ResultadoEdicao.invalido) {
      _mensagem('Quantidade deve ficar entre 1 e $maxQuantidade.', erro: true);
    }
    setState(() {});
  }

  Future<void> _remover(int indice, String nome) async {
    final ok = await _confirmar(
      context,
      'Remover item',
      'Remover "$nome" da comanda?',
      botao: 'Remover',
    );
    if (!ok || !mounted) return;
    await _controller.removerItem(widget.numero, indice);
    if (!mounted) return;
    setState(() {});
    _mensagem('Item removido.');
  }

  Future<void> _fechar() async {
    final ok = await _confirmar(
      context,
      'Fechar comanda',
      'Depois de fechada, a comanda não poderá mais ser editada.',
      botao: 'Fechar',
    );
    if (!ok || !mounted) return;
    final fechou = await _controller.fechar(widget.numero);
    if (!mounted) return;
    if (fechou) {
      Navigator.pop(context, true);
    } else {
      _mensagem('Não foi possível fechar a comanda.', erro: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final atual = _controller.carregar(widget.numero);

    // Comanda sumiu ou já foi fechada.
    if (atual == null) {
      return Scaffold(
        appBar: AppBar(title: Text('Comanda ${widget.numero}')),
        body: const Center(child: Text('Esta comanda não está mais aberta.')),
      );
    }

    final comanda = atual.comanda;

    return Scaffold(
      appBar: AppBar(
        title: Text('Mesa ${comanda.mesa}  ·  Comanda ${atual.numero}'),
      ),
      body: comanda.itens.isEmpty
          ? const Center(child: Text('Nenhum item lançado ainda.'))
          : ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: comanda.itens.length,
              itemBuilder: (_, i) {
                final item = comanda.itens[i];
                return Card(
                  child: ListTile(
                    title: Text(item.nomeProduto),
                    subtitle: Text(
                      '${formatarReais(item.preco)} cada  ·  '
                      'subtotal ${formatarReais(item.total)}',
                    ),
                    trailing: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        IconButton(
                          tooltip: 'Diminuir',
                          icon: const Icon(Icons.remove_circle_outline),
                          // Com 1 unidade, diminuir significa remover.
                          onPressed: item.quantidade <= 1
                              ? () => _remover(i, item.nomeProduto)
                              : () => _mudarQuantidade(i, item.quantidade - 1),
                        ),
                        Text(
                          '${item.quantidade}',
                          style: const TextStyle(
                              fontWeight: FontWeight.bold, fontSize: 16),
                        ),
                        IconButton(
                          tooltip: 'Aumentar',
                          icon: const Icon(Icons.add_circle_outline),
                          onPressed: item.quantidade >= maxQuantidade
                              ? null
                              : () => _mudarQuantidade(i, item.quantidade + 1),
                        ),
                        IconButton(
                          tooltip: 'Remover item',
                          icon: Icon(Icons.delete_outline,
                              color: Colors.red.shade700),
                          onPressed: () => _remover(i, item.nomeProduto),
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
      bottomNavigationBar: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Expanded(
                child: Text(
                  'Total: ${formatarReais(comanda.total)}',
                  style: const TextStyle(
                      fontSize: 20, fontWeight: FontWeight.bold),
                ),
              ),
              FilledButton.icon(
                style: FilledButton.styleFrom(
                  backgroundColor: verde,
                  padding:
                      const EdgeInsets.symmetric(horizontal: 20, vertical: 14),
                ),
                onPressed: _fechar,
                icon: const Icon(Icons.check),
                label: const Text('Fechar comanda'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
