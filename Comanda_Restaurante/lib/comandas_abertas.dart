// Lista das comandas abertas + cartão reutilizado na busca.
import 'package:material_ui/material_ui.dart';

import 'busca_mesa.dart';
import 'comanda_controller.dart';
import 'comandar_controller.dart' show formatarReais;
import 'detalhe_comanda.dart';
import 'tema.dart';

class TelaComandasAbertas extends StatefulWidget {
  const TelaComandasAbertas({super.key});

  @override
  State<TelaComandasAbertas> createState() => _TelaComandasAbertasState();
}

class _TelaComandasAbertasState extends State<TelaComandasAbertas> {
  final _controller = ComandaController();

  Future<void> _abrirDetalhe(ComandaAberta item) async {
    final fechou = await Navigator.push<bool>(
      context,
      MaterialPageRoute(
        builder: (_) => TelaDetalheComanda(numero: item.numero),
      ),
    );
    if (!mounted) return;
    setState(() {}); // recarrega a lista
    if (fechou == true) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Comanda ${item.numero} fechada.'),
          backgroundColor: verde,
        ),
      );
    }
  }

  Future<void> _abrirBusca() async {
    await Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => const TelaBuscaMesa()),
    );
    if (mounted) setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    final comandas = _controller.abertas();

    return Scaffold(
      appBar: AppBar(
        title: const Text('Comandas Abertas'),
        actions: [
          IconButton(
            tooltip: 'Buscar mesa ou comanda',
            icon: const Icon(Icons.search),
            onPressed: _abrirBusca,
          ),
        ],
      ),
      body: comandas.isEmpty
          ? const Center(child: Text('Nenhuma comanda aberta.'))
          : ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: comandas.length,
              itemBuilder: (_, i) => CartaoComanda(
                item: comandas[i],
                aoTocar: () => _abrirDetalhe(comandas[i]),
              ),
            ),
    );
  }
}

// Cartão com mesa, número, quantidade de itens e total.
class CartaoComanda extends StatelessWidget {
  final ComandaAberta item;
  final VoidCallback aoTocar;

  const CartaoComanda({super.key, required this.item, required this.aoTocar});

  @override
  Widget build(BuildContext context) {
    final comanda = item.comanda;
    final unidades =
        comanda.itens.fold<int>(0, (soma, i) => soma + i.quantidade);

    return Card(
      child: ListTile(
        onTap: aoTocar,
        leading: CircleAvatar(
          backgroundColor: azul,
          foregroundColor: Colors.white,
          child: Text('${comanda.mesa}'),
        ),
        title: Text('Mesa ${comanda.mesa}  ·  Comanda ${item.numero}'),
        subtitle: Text(unidades == 1 ? '1 item' : '$unidades itens'),
        trailing: Text(
          formatarReais(comanda.total),
          style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
        ),
      ),
    );
  }
}
