// Regras do módulo de gestão de comandas (Caio).
// Lê e altera as comandas direto no Hive (Banco.comandas).
import 'banco.dart';
import 'modelos.dart';

const int maxQuantidade = 99;

// Uma comanda junto com o número dela (a "chave" no Hive).
class ComandaAberta {
  final int numero;
  final Comanda comanda;
  ComandaAberta(this.numero, this.comanda);
}

enum ResultadoEdicao { alterado, removido, invalido, naoEncontrado }

class ComandaController {
  // Comandas abertas, ordenadas por mesa e depois por número.
  List<ComandaAberta> abertas() {
    final lista = <ComandaAberta>[];
    for (final chave in Banco.comandas.keys) {
      final mapa = Banco.comandas.get(chave);
      if (mapa == null) continue;
      final comanda = Comanda.deMapa(mapa);
      if (comanda.aberta) lista.add(ComandaAberta(chave as int, comanda));
    }
    lista.sort((a, b) {
      final porMesa = a.comanda.mesa.compareTo(b.comanda.mesa);
      return porMesa != 0 ? porMesa : a.numero.compareTo(b.numero);
    });
    return lista;
  }

  // O número digitado vale como mesa OU como número da comanda.
  // Só devolve comandas abertas.
  List<ComandaAberta> buscar(String texto) {
    final n = int.tryParse(texto.trim());
    if (n == null) return [];
    return abertas()
        .where((c) => c.comanda.mesa == n || c.numero == n)
        .toList();
  }

  // Carrega uma comanda aberta. Devolve null se não existe ou já foi fechada.
  ComandaAberta? carregar(int numero) {
    final mapa = Banco.comandas.get(numero);
    if (mapa == null) return null;
    final comanda = Comanda.deMapa(mapa);
    if (!comanda.aberta) return null;
    return ComandaAberta(numero, comanda);
  }

  // Muda a quantidade de um item. Quantidade 0 remove o item.
  Future<ResultadoEdicao> alterarQuantidade(
      int numero, int indice, int quantidade) async {
    if (quantidade < 0 || quantidade > maxQuantidade) {
      return ResultadoEdicao.invalido;
    }
    final atual = carregar(numero);
    if (atual == null || indice < 0 || indice >= atual.comanda.itens.length) {
      return ResultadoEdicao.naoEncontrado;
    }
    if (quantidade == 0) return removerItem(numero, indice);

    atual.comanda.itens[indice].quantidade = quantidade;
    await Banco.comandas.put(numero, atual.comanda.paraMapa());
    return ResultadoEdicao.alterado;
  }

  Future<ResultadoEdicao> removerItem(int numero, int indice) async {
    final atual = carregar(numero);
    if (atual == null || indice < 0 || indice >= atual.comanda.itens.length) {
      return ResultadoEdicao.naoEncontrado;
    }
    atual.comanda.itens.removeAt(indice);
    await Banco.comandas.put(numero, atual.comanda.paraMapa());
    return ResultadoEdicao.removido;
  }

  // Fecha a comanda. Depois de fechada, não pode mais ser editada.
  Future<bool> fechar(int numero) async {
    final atual = carregar(numero);
    if (atual == null) return false;
    atual.comanda.aberta = false;
    await Banco.comandas.put(numero, atual.comanda.paraMapa());
    return true;
  }
}
