import 'package:flutter/foundation.dart';

import 'banco.dart';
import 'modelos.dart';

String formatarReais(int centavos) {
  final reais = centavos / 100;
  return 'R\$ ${reais.toStringAsFixed(2).replaceAll('.', ',')}';
}

enum StatusAbertura { criada, continuada, comandaEmOutraMesa }

class ResultadoAbertura {
  final StatusAbertura status;
  final int? mesaAtual;
  ResultadoAbertura(this.status, {this.mesaAtual});
}

class ComandarController extends ChangeNotifier {
  // Número específico da comanda no Hive (a "chave" da caixa).
  int? _numero;

  // A comanda em si, carregada na memória.
  Comanda? _comanda;

  int? get numero => _numero;
  Comanda? get comanda => _comanda;

  int get totalDeUnidades =>
      _comanda?.itens.fold<int>(0, (soma, item) => soma + item.quantidade) ??
      0;

  // Abre uma comanda com número específico vinculada a uma mesa.
  // Permite várias comandas abertas na mesma mesa.
  Future<ResultadoAbertura> abrirComanda({
    required int numeroComanda,
    required int mesa,
  }) async {
    final mapaExistente = Banco.comandas.get(numeroComanda);

    if (mapaExistente != null) {
      final existente = Comanda.deMapa(mapaExistente);

      // Se a comanda já está aberta:
      if (existente.aberta) {
        // Se for na mesma mesa, continua lançando itens nela.
        if (existente.mesa == mesa) {
          _numero = numeroComanda;
          _comanda = existente;
          notifyListeners();
          return ResultadoAbertura(StatusAbertura.continuada);
        } else {
          // Impede usar o mesmo número de comanda em duas mesas ao mesmo tempo.
          return ResultadoAbertura(
            StatusAbertura.comandaEmOutraMesa,
            mesaAtual: existente.mesa,
          );
        }
      }
    }

    // Não existe ou já foi fechada anteriormente: cria uma nova com o número escolhido.
    final nova = Comanda(mesa: mesa);
    await Banco.comandas.put(numeroComanda, nova.paraMapa());
    _numero = numeroComanda;
    _comanda = nova;
    notifyListeners();
    return ResultadoAbertura(StatusAbertura.criada);
  }

  List<String> subgrupos() {
    final nomes = <String>{};
    for (final mapa in Banco.produtos.values) {
      nomes.add(Produto.deMapa(mapa).subgrupo);
    }
    return nomes.toList()..sort();
  }

  List<Produto> produtosDoSubgrupo(String subgrupo) {
    return Banco.produtos.values
        .map((mapa) => Produto.deMapa(mapa))
        .where((produto) => produto.subgrupo == subgrupo)
        .toList();
  }

  int quantidadeDe(Produto produto) {
    final c = _comanda;
    if (c == null) return 0;
    for (final item in c.itens) {
      if (item.nomeProduto == produto.nome && item.preco == produto.preco) {
        return item.quantidade;
      }
    }
    return 0;
  }

  Future<void> adicionarProduto(Produto produto) async {
    final c = _comanda;
    final n = _numero;
    if (c == null || n == null) return;

    final posicao = c.itens.indexWhere(
      (item) => item.nomeProduto == produto.nome && item.preco == produto.preco,
    );
    if (posicao >= 0) {
      c.itens[posicao].quantidade++;
    } else {
      c.itens.add(ItemComanda(nomeProduto: produto.nome, preco: produto.preco));
    }

    notifyListeners();
    await Banco.comandas.put(n, c.paraMapa());
  }
}