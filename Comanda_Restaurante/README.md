# Comanda de Restaurante (Flutter)

App para lançar pedidos e finalizar comandas. Feito em Flutter, rodando no navegador, sem Android Studio.

## Módulos
- **João:** login, cadastro de funcionários e cadastro de produtos (`login.dart`, `cadastro_produto.dart`)
- **Lucas:** abrir comanda, vincular mesa e lançar produtos por subgrupo (`comandar.dart`, `comandar_controller.dart`, `produto_grid.dart`)
- **Caio:** comandas abertas, editar e remover itens, fechar e buscar (`comandas_abertas.dart`, `detalhe_comanda.dart`, `busca_mesa.dart`, `comanda_controller.dart`)
- **Gabriel:** base do projeto e junção do código no Git (`main.dart`, `menu.dart`, `tema.dart`, `modelos.dart`, `banco.dart`)

## Instalar (uma vez)
Git, VS Code (com a extensão Flutter) e Flutter SDK. Confira com `git --version` e `flutter --version`.

## Baixar e rodar
```
git clone URL_DO_REPOSITORIO
cd Comanda_Restaurante
flutter pub get
flutter run -d web-server --web-port 8080
```
Abra http://localhost:8080. Para parar, aperte `q` no terminal.
Use sempre a porta 8080: em outra porta, os dados salvos não aparecem.

## Banco
Hive: cada "caixa" funciona como uma tabela (funcionarios, produtos, comandas). Os itens ficam dentro da própria comanda. Preços em centavos (R$ 12,50 = 1250). Os dados ficam só no navegador de cada pessoa.

## Git no dia a dia
```
git checkout main
git pull
git checkout -b meu-modulo
git add .
git commit -m "O que foi feito"
git push -u origin meu-modulo
```
Depois abra um Pull Request. Avise o grupo antes de mudar `modelos.dart` ou `banco.dart`.
