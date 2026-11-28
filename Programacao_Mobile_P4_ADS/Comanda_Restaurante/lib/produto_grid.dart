
import 'package:material_ui/material_ui.dart';

import 'comandar_controller.dart';
import 'modelos.dart';
import 'tema.dart';

class ProdutoGrid extends StatelessWidget {
  final List<Produto> produtos;

 
  final int Function(Produto) quantidadeDe;

 
  final void Function(Produto) aoTocar;

  const ProdutoGrid({
    super.key,
    required this.produtos,
    required this.quantidadeDe,
    required this.aoTocar,
  });

  @override
  Widget build(BuildContext context) {
    if (produtos.isEmpty) {
      return const Center(child: Text('Nenhum produto neste subgrupo.'));
    }

    
    return GridView.builder(
      padding: const EdgeInsets.all(12),

      gridDelegate: const SliverGridDelegateWithMaxCrossAxisExtent(
        maxCrossAxisExtent: 180,
        mainAxisSpacing: 12,
        crossAxisSpacing: 12,
        childAspectRatio: 1.1,
      ),
      itemCount: produtos.length,
      itemBuilder: (context, index) {
        final produto = produtos[index];
        final quantidade = quantidadeDe(produto);

        
        return Stack(
          children: [
            Positioned.fill(
              child: Card(
                margin: EdgeInsets.zero,
                child: InkWell(
                  borderRadius: BorderRadius.circular(12),
                  onTap: () => aoTocar(produto),
                  child: Padding(
                    padding: const EdgeInsets.all(8),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Text(
                          produto.nome,
                          textAlign: TextAlign.center,
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(
                            fontSize: 15,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                        const SizedBox(height: 8),
                        Text(
                          formatarReais(produto.preco),
                          style: const TextStyle(
                            color: verde,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
           
            if (quantidade > 0)
              Positioned(
                top: 6,
                right: 6,
                
                child: IgnorePointer(
                  child: CircleAvatar(
                    radius: 13,
                    backgroundColor: verde,
                    child: Text(
                      '$quantidade',
                      style: const TextStyle(color: Colors.white, fontSize: 12),
                    ),
                  ),
                ),
              ),
          ],
        );
      },
    );
  }
}
