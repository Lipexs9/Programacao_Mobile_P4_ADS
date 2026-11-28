// Cores do app (azul e verde).
import 'package:material_ui/material_ui.dart';

const azul = Color(0xFF1F5F8B);
const verde = Color(0xFF2E8B72);

final tema = ThemeData(
  colorScheme: ColorScheme.fromSeed(seedColor: azul),
  appBarTheme: const AppBarTheme(
    backgroundColor: azul,
    foregroundColor: Colors.white,
  ),
);