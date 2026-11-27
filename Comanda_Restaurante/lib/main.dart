// Ponto de partida: abre o banco e depois mostra o menu.
import 'package:material_ui/material_ui.dart';

import 'banco.dart';
import 'menu.dart';
import 'tema.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Banco.iniciar();
  runApp(
    MaterialApp(
      title: 'Comanda',
      debugShowCheckedModeBanner: false,
      theme: tema,
      home: const MenuPrincipal(),
    ),
  );
}
