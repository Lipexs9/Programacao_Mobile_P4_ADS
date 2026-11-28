// Ponto de partida: abre o banco e depois mostra o login.
import 'package:material_ui/material_ui.dart';

import 'banco.dart';
import 'login.dart';
import 'tema.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Banco.iniciar();
  runApp(
    MaterialApp(
      title: 'Comanda',
      debugShowCheckedModeBanner: false,
      theme: tema,
      home: const TelaLogin(),
    ),
  );
}