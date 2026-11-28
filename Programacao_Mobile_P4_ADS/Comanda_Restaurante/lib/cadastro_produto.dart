import 'package:material_ui/material_ui.dart';

import 'banco.dart';
import 'modelos.dart';
import 'tema.dart';

class CadastroProduto extends StatefulWidget {
  const CadastroProduto({super.key});

  @override
  State<CadastroProduto> createState() => _CadastroProdutoState();
}

class _CadastroProdutoState extends State<CadastroProduto> {
  final _nomeController = TextEditingController();
  final _precoController = TextEditingController();
  final _subgrupoController = TextEditingController();

  final List<String> _subgruposSugeridos = [
    'Bebidas',
    'Lanches',
    'Pratos',
    'Sobremesas',
  ];

  // Converte "12,50" ou "12.50" para 1250 centavos
  int? _converterParaCentavos(String texto) {
    final limpo = texto.trim().replaceAll(',', '.');
    final valor = double.tryParse(limpo);
    if (valor == null || valor <= 0) return null;
    return (valor * 100).round();
  }

  String _formatarReais(int centavos) {
    final reais = centavos / 100;
    return 'R\$ ${reais.toStringAsFixed(2).replaceAll('.', ',')}';
  }

  Future<void> _salvarProduto() async {
    final nome = _nomeController.text.trim();
    final subgrupo = _subgrupoController.text.trim();
    final precoCentavos = _converterParaCentavos(_precoController.text);

    if (nome.isEmpty || subgrupo.isEmpty || precoCentavos == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: const Text('Preencha nome, subgrupo e um preço válido.'),
          backgroundColor: Colors.red.shade700,
        ),
      );
      return;
    }

    final produto = Produto(
      nome: nome,
      preco: precoCentavos,
      subgrupo: subgrupo,
    );

    await Banco.produtos.add(produto.paraMapa());

    _nomeController.clear();
    _precoController.clear();
    setState(() {});

    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Produto cadastrado com sucesso!'),
        backgroundColor: verde,
      ),
    );
  }

  Future<void> _removerProduto(dynamic chave) async {
    await Banco.produtos.delete(chave);
    setState(() {});
  }

  @override
  void dispose() {
    _nomeController.dispose();
    _precoController.dispose();
    _subgrupoController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final chaves = Banco.produtos.keys.toList();

    return Scaffold(
      appBar: AppBar(title: const Text('Cadastro de Produtos')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            TextField(
              controller: _nomeController,
              decoration: const InputDecoration(
                labelText: 'Nome do Produto (ex.: Suco de Laranja)',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _precoController,
                    keyboardType:
                        const TextInputType.numberWithOptions(decimal: true),
                    decoration: const InputDecoration(
                      labelText: 'Preço (ex.: 12,50)',
                      border: OutlineInputBorder(),
                    ),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: TextField(
                    controller: _subgrupoController,
                    decoration: const InputDecoration(
                      labelText: 'Subgrupo (ex.: Bebidas)',
                      border: OutlineInputBorder(),
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              children: _subgruposSugeridos.map((grupo) {
                return ActionChip(
                  label: Text(grupo),
                  onPressed: () {
                    setState(() => _subgrupoController.text = grupo);
                  },
                );
              }).toList(),
            ),
            const SizedBox(height: 12),
            FilledButton.icon(
              style: FilledButton.styleFrom(
                backgroundColor: verde,
                padding: const EdgeInsets.symmetric(vertical: 14),
              ),
              onPressed: _salvarProduto,
              icon: const Icon(Icons.add),
              label: const Text('Adicionar Produto'),
            ),
            const Divider(height: 32),
            const Text(
              'Produtos Cadastrados',
              style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 8),
            Expanded(
              child: chaves.isEmpty
                  ? const Center(child: Text('Nenhum produto cadastrado.'))
                  : ListView.builder(
                      itemCount: chaves.length,
                      itemBuilder: (context, index) {
                        final chave = chaves[index];
                        final mapa = Banco.produtos.get(chave)!;
                        final produto = Produto.deMapa(mapa);

                        return Card(
                          child: ListTile(
                            title: Text(produto.nome),
                            subtitle: Text(
                              '${produto.subgrupo} • ${_formatarReais(produto.preco)}',
                            ),
                            trailing: IconButton(
                              icon: const Icon(Icons.delete, color: Colors.red),
                              onPressed: () => _removerProduto(chave),
                            ),
                          ),
                        );
                      },
                    ),
            ),
          ],
        ),
      ),
    );
  }
}