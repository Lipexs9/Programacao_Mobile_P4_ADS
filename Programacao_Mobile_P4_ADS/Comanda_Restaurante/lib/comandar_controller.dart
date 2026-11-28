
import 'package:flutter/foundation.dart'; 

import 'banco.dart';
import 'modelos.dart';


String formatarReais(int centavos) {
  final reais = centavos / 100;
  return 'R\$ ${reais.toStringAsFixed(2).replaceAll('.', ',')}';
}

class ComandarController extends ChangeNotifier {
  // Número da comanda no Hive (a "chave" da caixa). Começa em 0.
  int? _numero;

  // A comanda em si, carregada na memória.
  Comanda? _comanda;

  // Os "getters" deixam as telas LER esses valores, mas não trocar à mão.
  int? get numero => _numero;
  Comanda? get comanda => _comanda;

  // Quantas unidades (somando todos os itens) já foram lançadas.
  int get totalDeUnidades =>
      _comanda?.itens.fold<int>(0, (soma, item) => soma + item.quantidade) ??
      0;

 
  Future<bool> abrirComanda(int mesa) async {
   
    for (final chave in Banco.comandas.keys) {
      final existente = Comanda.deMapa(Banco.comandas.get(chave)!);
      if (existente.aberta && existente.mesa == mesa) {
        _numero = chave as int;
        _comanda = existente;
        notifyListeners();
        return true;
      }
    }

    // Não achou: cria uma comanda nova ligada à mesa.
    final nova = Comanda(mesa: mesa);
    // add() salva e devolve o número da comanda.
    _numero = await Banco.comandas.add(nova.paraMapa());
    _comanda = nova;
    notifyListeners();
    return false;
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
