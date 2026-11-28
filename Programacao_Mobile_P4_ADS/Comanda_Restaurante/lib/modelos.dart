// Os "moldes" dos dados.
// paraMapa() prepara para salvar. deMapa() lê o que foi salvo.
// Preços em centavos: R$ 12,50 = 1250.

class Funcionario {
  String nome;
  String login;
  String senha;

  Funcionario({required this.nome, required this.login, required this.senha});

  Map paraMapa() => {'nome': nome, 'login': login, 'senha': senha};

  static Funcionario deMapa(Map m) =>
      Funcionario(nome: m['nome'], login: m['login'], senha: m['senha']);
}

class Produto {
  String nome;
  int preco;
  String subgrupo; // ex.: Bebidas, Lanches

  Produto({required this.nome, required this.preco, required this.subgrupo});

  Map paraMapa() => {'nome': nome, 'preco': preco, 'subgrupo': subgrupo};

  static Produto deMapa(Map m) =>
      Produto(nome: m['nome'], preco: m['preco'], subgrupo: m['subgrupo']);
}

class ItemComanda {
  String nomeProduto;
  int preco;
  int quantidade;

  ItemComanda({
    required this.nomeProduto,
    required this.preco,
    this.quantidade = 1,
  });

  int get total => preco * quantidade;

  Map paraMapa() =>
      {'nomeProduto': nomeProduto, 'preco': preco, 'quantidade': quantidade};

  static ItemComanda deMapa(Map m) => ItemComanda(
        nomeProduto: m['nomeProduto'],
        preco: m['preco'],
        quantidade: m['quantidade'],
      );
}

class Comanda {
  int mesa;
  bool aberta; // false = pedido finalizado
  String observacao;
  List<ItemComanda> itens;

  Comanda({
    required this.mesa,
    this.aberta = true,
    this.observacao = '',
    List<ItemComanda>? itens,
  }) : itens = itens ?? [];

  int get total => itens.fold(0, (soma, item) => soma + item.total);

  Map paraMapa() => {
        'mesa': mesa,
        'aberta': aberta,
        'observacao': observacao,
        'itens': itens.map((item) => item.paraMapa()).toList(),
      };

  static Comanda deMapa(Map m) => Comanda(
        mesa: m['mesa'],
        aberta: m['aberta'],
        observacao: m['observacao'],
        itens: (m['itens'] as List)
            .map((item) => ItemComanda.deMapa(item as Map))
            .toList(),
      );
}
