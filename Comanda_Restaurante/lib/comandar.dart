import 'package:material_ui/material_ui.dart';

import 'comandar_controller.dart';
import 'produto_grid.dart';
import 'tema.dart';

class TelaComandar extends StatefulWidget {
  const TelaComandar({super.key});

  @override
  State<TelaComandar> createState() => _TelaComandarState();
}

class _TelaComandarState extends State<TelaComandar> {
  final _comandaController = TextEditingController();
  final _mesaController = TextEditingController();

  bool _abrindo = false;

  void _mostrarMensagem(String texto, {bool erro = false}) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(texto),
        backgroundColor: erro ? Colors.red.shade700 : verde,
      ),
    );
  }

  Future<void> _abrir() async {
    if (_abrindo) return;

    final numeroComanda = int.tryParse(_comandaController.text.trim());
    if (numeroComanda == null || numeroComanda <= 0) {
      _mostrarMensagem('Digite um número de comanda válido.', erro: true);
      return;
    }

    final mesa = int.tryParse(_mesaController.text.trim());
    if (mesa == null || mesa <= 0) {
      _mostrarMensagem('Digite um número de mesa válido.', erro: true);
      return;
    }

    _abrindo = true;
    final controller = ComandarController();
    final resultado = await controller.abrirComanda(
      numeroComanda: numeroComanda,
      mesa: mesa,
    );
    _abrindo = false;

    if (!mounted) {
      controller.dispose();
      return;
    }

    if (resultado.status == StatusAbertura.comandaEmOutraMesa) {
      controller.dispose();
      _mostrarMensagem(
        'A comanda nº $numeroComanda já está aberta na mesa ${resultado.mesaAtual}!',
        erro: true,
      );
      return;
    }

    _mostrarMensagem(
      resultado.status == StatusAbertura.continuada
          ? 'Comanda nº $numeroComanda (Mesa $mesa) já estava aberta. Continuando nela.'
          : 'Comanda nº $numeroComanda aberta para a mesa $mesa.',
    );

    await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (_) => TelaLancarPedido(controller: controller),
      ),
    );

    controller.dispose();
  }

  @override
  void dispose() {
    _comandaController.dispose();
    _mesaController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Comandar')),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 400),
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                const Icon(Icons.table_restaurant, size: 64, color: azul),
                const SizedBox(height: 24),
                TextField(
                  controller: _comandaController,
                  keyboardType: TextInputType.number,
                  textInputAction: TextInputAction.next,
                  decoration: const InputDecoration(
                    labelText: 'Número da comanda (ex.: 101)',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 16),
                TextField(
                  controller: _mesaController,
                  keyboardType: TextInputType.number,
                  onSubmitted: (_) => _abrir(),
                  decoration: const InputDecoration(
                    labelText: 'Número da mesa',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 16),
                FilledButton.icon(
                  style: FilledButton.styleFrom(
                    backgroundColor: verde,
                    padding: const EdgeInsets.symmetric(vertical: 16),
                  ),
                  onPressed: _abrir,
                  icon: const Icon(Icons.add),
                  label: const Text('Abrir / Continuar comanda'),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class TelaLancarPedido extends StatefulWidget {
  final ComandarController controller;

  const TelaLancarPedido({super.key, required this.controller});

  @override
  State<TelaLancarPedido> createState() => _TelaLancarPedidoState();
}

class _TelaLancarPedidoState extends State<TelaLancarPedido> {
  late final List<String> _subgrupos;

  @override
  void initState() {
    super.initState();
    _subgrupos = widget.controller.subgrupos();
  }

  void _mostrarResumo() {
    final c = widget.controller;
    final comanda = c.comanda!;

    showModalBottomSheet(
      context: context,
      builder: (_) {
        if (comanda.itens.isEmpty) {
          return const SizedBox(
            height: 150,
            child: Center(child: Text('Nenhum item lançado ainda.')),
          );
        }
        return ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Text(
              'Mesa ${comanda.mesa} • Comanda nº ${c.numero}',
              style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 8),
            for (final item in comanda.itens)
              ListTile(
                dense: true,
                title: Text(item.nomeProduto),
                subtitle: Text(
                  '${item.quantidade} x ${formatarReais(item.preco)}',
                ),
                trailing: Text(formatarReais(item.total)),
              ),
            const Divider(),
            Text(
              'Total: ${formatarReais(comanda.total)}',
              textAlign: TextAlign.end,
              style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
          ],
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final c = widget.controller;
    final titulo = 'Mesa ${c.comanda!.mesa} • Comanda nº ${c.numero}';

    if (_subgrupos.isEmpty) {
      return Scaffold(
        appBar: AppBar(title: Text(titulo)),
        body: const Center(
          child: Padding(
            padding: EdgeInsets.all(24),
            child: Text(
              'Nenhum produto cadastrado.\n'
              'Volte ao menu e cadastre em "Produtos".',
              textAlign: TextAlign.center,
            ),
          ),
        ),
      );
    }

    return DefaultTabController(
      length: _subgrupos.length,
      child: Scaffold(
        appBar: AppBar(
          title: Text(titulo),
          bottom: TabBar(
            isScrollable: true,
            labelColor: Colors.white,
            unselectedLabelColor: Colors.white70,
            indicatorColor: Colors.white,
            tabs: [for (final s in _subgrupos) Tab(text: s)],
          ),
        ),
        body: ListenableBuilder(
          listenable: c,
          builder: (context, _) {
            return Column(
              children: [
                Expanded(
                  child: TabBarView(
                    children: [
                      for (final s in _subgrupos)
                        ProdutoGrid(
                          produtos: c.produtosDoSubgrupo(s),
                          quantidadeDe: c.quantidadeDe,
                          aoTocar: c.adicionarProduto,
                        ),
                    ],
                  ),
                ),
                _barraResumo(c),
              ],
            );
          },
        ),
      ),
    );
  }

  Widget _barraResumo(ComandarController c) {
    return Material(
      elevation: 8,
      child: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          child: Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text('${c.totalDeUnidades} item(ns) lançado(s)'),
                    Text(
                      'Total: ${formatarReais(c.comanda!.total)}',
                      style: const TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                  ],
                ),
              ),
              OutlinedButton.icon(
                onPressed: _mostrarResumo,
                icon: const Icon(Icons.receipt_long),
                label: const Text('Ver itens'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}