// Busca por número de mesa ou de comanda (só comandas abertas).
// A lista atualiza enquanto o usuário digita.
import 'package:material_ui/material_ui.dart';

import 'comanda_controller.dart';
import 'comandas_abertas.dart' show CartaoComanda;
import 'detalhe_comanda.dart';

class TelaBuscaMesa extends StatefulWidget {
  const TelaBuscaMesa({super.key});

  @override
  State<TelaBuscaMesa> createState() => _TelaBuscaMesaState();
}

class _TelaBuscaMesaState extends State<TelaBuscaMesa> {
  final _controller = ComandaController();
  final _campo = TextEditingController();

  Future<void> _abrirDetalhe(ComandaAberta item) async {
    await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (_) => TelaDetalheComanda(numero: item.numero),
      ),
    );
    if (mounted) setState(() {}); // se fechou, some dos resultados
  }

  @override
  void dispose() {
    _campo.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final texto = _campo.text.trim();
    final resultados = _controller.buscar(texto);

    Widget corpo;
    if (texto.isEmpty) {
      corpo = const Center(child: Text('Digite o número da mesa ou da comanda.'));
    } else if (int.tryParse(texto) == null) {
      corpo = const Center(child: Text('Use apenas números.'));
    } else if (resultados.isEmpty) {
      corpo = const Center(child: Text('Nenhuma comanda aberta encontrada.'));
    } else {
      corpo = ListView.builder(
        padding: const EdgeInsets.all(12),
        itemCount: resultados.length,
        itemBuilder: (_, i) => CartaoComanda(
          item: resultados[i],
          aoTocar: () => _abrirDetalhe(resultados[i]),
        ),
      );
    }

    return Scaffold(
      appBar: AppBar(title: const Text('Buscar Mesa')),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(12),
            child: TextField(
              controller: _campo,
              autofocus: true,
              keyboardType: TextInputType.number,
              onChanged: (_) => setState(() {}),
              decoration: InputDecoration(
                labelText: 'Mesa ou número da comanda',
                border: const OutlineInputBorder(),
                prefixIcon: const Icon(Icons.search),
                suffixIcon: texto.isEmpty
                    ? null
                    : IconButton(
                        tooltip: 'Limpar',
                        icon: const Icon(Icons.clear),
                        onPressed: () {
                          _campo.clear();
                          setState(() {});
                        },
                      ),
              ),
            ),
          ),
          Expanded(child: corpo),
        ],
      ),
    );
  }
}
