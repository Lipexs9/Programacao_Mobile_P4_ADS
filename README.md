# 🍽️ Comanda de Restaurante

Aplicativo para **lançar pedidos e finalizar comandas** de um restaurante. Feito 100% em **Flutter**, rodando no navegador, sem precisar do Android Studio.

Projeto final da disciplina de **Programação Mobile (ADS)**.

---

## 📋 Índice

- [Funcionalidades](#-funcionalidades)
- [Tecnologias](#-tecnologias)
- [Como rodar](#-como-rodar)
- [Como usar](#-como-usar)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Como funciona o banco de dados](#-como-funciona-o-banco-de-dados)
- [Regras de negócio](#-regras-de-negócio)
- [Equipe](#-equipe)
- [Trabalhando em grupo com Git](#-trabalhando-em-grupo-com-git)
- [Limitações conhecidas](#-limitações-conhecidas)

---

## ✨ Funcionalidades

| Módulo | O que faz |
|---|---|
| **Login e cadastro de funcionários** | Cria funcionários (nome, login e senha) e controla o acesso ao app |
| **Cadastro de produtos** | Cadastra produtos com nome, preço e subgrupo (ex.: Bebidas, Lanches) e permite apagá-los |
| **Comandar** | Abre uma comanda vinculada a uma mesa e lança produtos, organizados por subgrupo em abas com grade |
| **Comandas abertas** | Lista todas as comandas abertas com mesa, número, quantidade de itens e total |
| **Detalhe da comanda** | Aumenta/diminui a quantidade, remove itens e fecha a comanda |
| **Buscar mesa** | Busca por número de mesa ou de comanda, atualizando enquanto digita |

---

## 🛠️ Tecnologias

- [Flutter](https://flutter.dev) 3.50.1 ou mais novo (Dart 3.14+)
- [Hive CE](https://pub.dev/packages/hive_ce) (`hive_ce` e `hive_ce_flutter`) para o banco de dados local
- Material Design, com tema nas cores azul e verde

---

## 🚀 Como rodar

### 1. Instalar (uma vez só)

1. **Git**: https://git-scm.com
2. **VS Code**, com a extensão **Flutter**: https://code.visualstudio.com
3. **Flutter SDK** (3.50.1 ou mais novo): https://docs.flutter.dev/install/manual
   - Extraia em uma pasta **sem espaços e sem acentos** (ex.: `C:\dev\flutter`)
   - Adicione a pasta `flutter\bin` à variável de ambiente `Path`
4. Um navegador (Chrome ou Edge)

Confira no terminal:

```bash
git --version
flutter --version
```

> Ao rodar `flutter doctor`, os avisos sobre *Android toolchain* e *Visual Studio* podem ser ignorados: o projeto roda apenas no navegador.

### 2. Baixar e executar

```bash
git clone https://github.com/Lipexs9/Programacao_Mobile_P4_ADS.git
cd Programacao_Mobile_P4_ADS
cd Comanda_Restaurante        # pasta onde está o pubspec.yaml
flutter pub get
flutter run -d web-server --web-port 8080
```

Depois abra **http://localhost:8080** no navegador.

- Para parar o app, aperte `q` no terminal.
- ⚠️ **Use sempre a porta 8080.** Em outra porta o navegador trata como outro site, e os dados salvos não aparecem.
- Durante o desenvolvimento, aperte `r` no terminal para *hot reload* e `R` para *hot restart*.

---

## 📖 Como usar

1. **Primeiro acesso:** na tela de login, clique em *Primeiro acesso? Cadastrar Funcionário*, preencha os dados e salve. Depois entre com o login e a senha criados.
2. **Cadastre os produtos** em **Produtos** (nome, preço como `12,50` e subgrupo). Sem produtos cadastrados, não há o que lançar na comanda.
3. **Abra uma comanda** em **Comandar**: digite o número da mesa e toque em *Abrir comanda*. Se a mesa já tiver comanda aberta, o app continua nela.
4. **Lance os produtos** tocando neles nas abas de cada subgrupo.
5. **Acompanhe** em **Comandas Abertas**: toque em uma comanda para ajustar quantidades, remover itens ou fechá-la.
6. **Encontre rápido** uma comanda em **Buscar Mesa**, digitando o número da mesa ou da comanda.

---

## 📁 Estrutura do projeto

```
Comanda_Restaurante/
├── pubspec.yaml
├── web/                          # arquivos da versão web
└── lib/
    ├── main.dart                 # inicia o banco e abre o login
    ├── tema.dart                 # cores do app (azul e verde)
    ├── modelos.dart              # formato dos dados
    ├── banco.dart                # caixas do Hive
    ├── menu.dart                 # menu principal em grade
    ├── login.dart                # login e cadastro de funcionários
    ├── cadastro_produto.dart     # cadastro de produtos
    ├── comandar.dart             # abrir comanda e lançar pedido
    ├── comandar_controller.dart  # regras do lançamento
    ├── produto_grid.dart         # grade de produtos por subgrupo
    ├── comandas_abertas.dart     # lista de comandas abertas
    ├── detalhe_comanda.dart      # editar, remover itens e fechar
    ├── busca_mesa.dart           # busca por mesa ou comanda
    └── comanda_controller.dart   # regras de gestão das comandas
```

---

## 🗄️ Como funciona o banco de dados

O app usa o **Hive**, um banco local. Cada "caixa" funciona como uma tabela:

| Caixa | Guarda |
|---|---|
| `funcionarios` | nome, login e senha |
| `produtos` | nome, preço e subgrupo |
| `comandas` | mesa, se está aberta, observação e a lista de itens |

Os **itens ficam dentro da própria comanda**.

Cada modelo (`Funcionario`, `Produto`, `ItemComanda`, `Comanda`) tem dois métodos: `paraMapa()` prepara o objeto para salvar e `deMapa()` lê o que foi salvo.

Exemplo de uso:

```dart
// salvar (devolve o número da comanda, começando em 0)
final numero = await Banco.comandas.add(Comanda(mesa: 3).paraMapa());

// ler e alterar
final comanda = Comanda.deMapa(Banco.comandas.get(numero)!);
comanda.itens.add(ItemComanda(nomeProduto: 'Suco', preco: 800));
await Banco.comandas.put(numero, comanda.paraMapa());

// finalizar o pedido
comanda.aberta = false;
await Banco.comandas.put(numero, comanda.paraMapa());
```

**Pontos importantes:**

- 💰 **Preços em centavos:** R$ 12,50 = `1250`.
- 🔢 O **número da comanda** é gerado pelo Hive e **começa em 0**.
- 🌐 Os dados ficam **só no navegador de cada pessoa**. Não são compartilhados entre computadores.

---

## 📏 Regras de negócio

- Uma mesa só pode ter **uma comanda aberta** por vez. Abrir a mesma mesa de novo retoma a comanda existente.
- Lançar o mesmo produto de novo **soma na quantidade** do item, em vez de criar uma linha nova.
- A quantidade de cada item vai de **1 a 99**. Diminuir com 1 unidade pede confirmação para **remover** o item.
- **Remover itens e fechar a comanda pedem confirmação.**
- Comanda **fechada não pode mais ser editada** e deixa de aparecer na lista e na busca.
- A busca aceita **só números** e considera apenas comandas abertas.
- Não é possível cadastrar dois funcionários com o mesmo login.

---

## 👥 Equipe

| Integrante | Módulo |
|---|---|
| **Gabriel de Sousa** (líder) | Base do projeto, tema, banco de dados, menu principal e junção do código no Git |
| **João Felipe Macedo da Silva** | Login, cadastro de funcionários e cadastro de produtos |
| **Lucas André Seabra** | Abrir comanda, vincular mesa e lançar produtos por subgrupo |
| **Caio Elias Lins de Souza** | Comandas abertas, editar e remover itens, fechar comanda e busca |

### Como adicionar uma nova tela

1. Crie um arquivo em `lib`, por exemplo `minha_tela.dart`.
2. Em `menu.dart`, importe o arquivo e coloque sua tela no lugar do `EmBreve(...)`.

---

## 🔀 Trabalhando em grupo com Git

Cada pessoa trabalha no **seu próprio branch**:

```bash
git checkout main
git pull
git checkout -b meu-modulo
# programar e testar
git add .
git commit -m "O que foi feito"
git push -u origin meu-modulo
```

Depois, abra um **Pull Request** no GitHub.

⚠️ **Avise o grupo antes de mudar** `modelos.dart` ou `banco.dart`, pois todos os módulos dependem deles.

---

## ⚠️ Limitações conhecidas

- As senhas são guardadas **sem criptografia**. Serve para o projeto da disciplina, mas não para uso real.
- Como os dados ficam no navegador, **limpar os dados do site apaga tudo**.
- Não há sincronização entre dispositivos.
- Não há edição de produtos nem de funcionários já cadastrados (apenas cadastro e exclusão de produtos).
- Não há tela de histórico das comandas já fechadas.
