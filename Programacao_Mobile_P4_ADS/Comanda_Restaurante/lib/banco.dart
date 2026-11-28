// Banco de dados local (Hive). Cada "caixa" funciona como uma tabela.
//
// Exemplos para o grupo:
//   Salvar:    final numero = await Banco.comandas.add(Comanda(mesa: 3).paraMapa());
//   Ler uma:   final c = Comanda.deMapa(Banco.comandas.get(numero)!);
//   Ler todas: Banco.comandas.values.map((m) => Comanda.deMapa(m)).toList();
//   Atualizar: await Banco.comandas.put(numero, c.paraMapa());
//   Apagar:    await Banco.comandas.delete(numero);
//
// O número devolvido pelo add() é o número da comanda (começa em 0).
import 'package:hive_ce_flutter/hive_ce_flutter.dart';

class Banco {
  static late Box<Map> funcionarios;
  static late Box<Map> produtos;
  static late Box<Map> comandas;

  static Future<void> iniciar() async {
    await Hive.initFlutter();
    funcionarios = await Hive.openBox<Map>('funcionarios');
    produtos = await Hive.openBox<Map>('produtos');
    comandas = await Hive.openBox<Map>('comandas');
  }
}
