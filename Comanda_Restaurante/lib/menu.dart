// Menu principal em grade (2 colunas).
import 'package:material_ui/material_ui.dart';

import 'busca_mesa.dart';
import 'cadastro_produto.dart';
import 'comandas_abertas.dart';
import 'comandar.dart';
import 'login.dart';
import 'tema.dart';

class MenuPrincipal extends StatelessWidget {
  const MenuPrincipal({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Menu Principal'),
        actions: [
          IconButton(
            tooltip: 'Sair',
            icon: const Icon(Icons.logout),
            onPressed: () {
              Navigator.pushReplacement(
                context,
                MaterialPageRoute(builder: (_) => const TelaLogin()),
              );
            },
          ),
        ],
      ),
      body: GridView.count(
        crossAxisCount: 2,
        padding: const EdgeInsets.all(16),
        mainAxisSpacing: 16,
        crossAxisSpacing: 16,
        childAspectRatio: 1.5,
        children: [
          // Cada colega troca o "EmBreve" pela tela dele.
          botao(context, 'Comandar', Icons.restaurant_menu, azul,
              const TelaComandar()),
          botao(context, 'Comandas Abertas', Icons.receipt_long, verde,
              const TelaComandasAbertas()),
          botao(context, 'Buscar Mesa', Icons.search, verde,
              const TelaBuscaMesa()),
          botao(context, 'Produtos', Icons.fastfood, azul,
              const CadastroProduto()),
        ],
      ),
    );
  }

  Widget botao(BuildContext context, String texto, IconData icone, Color cor,
      Widget tela) {
    return FilledButton(
      style: FilledButton.styleFrom(
        backgroundColor: cor,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
      ),
      onPressed: () {
        Navigator.push(context, MaterialPageRoute(builder: (_) => tela));
      },
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icone, size: 40),
          const SizedBox(height: 8),
          Text(texto, textAlign: TextAlign.center),
        ],
      ),
    );
  }
}

// Tela provisória.
class EmBreve extends StatelessWidget {
  final String titulo;
  const EmBreve(this.titulo, {super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(titulo)),
      body: const Center(child: Text('Em construção')),
    );
  }
}