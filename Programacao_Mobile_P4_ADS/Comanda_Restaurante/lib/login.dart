import 'package:material_ui/material_ui.dart';

import 'banco.dart';
import 'menu.dart';
import 'modelos.dart';
import 'tema.dart';

class TelaLogin extends StatefulWidget {
  const TelaLogin({super.key});

  @override
  State<TelaLogin> createState() => _TelaLoginState();
}

class _TelaLoginState extends State<TelaLogin> {
  final _nomeController = TextEditingController();
  final _loginController = TextEditingController();
  final _senhaController = TextEditingController();

  bool _modoCadastro = false;

  void _mostrarMensagem(String texto, {bool erro = false}) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(texto),
        backgroundColor: erro ? Colors.red.shade700 : verde,
      ),
    );
  }

  Future<void> _entrar() async {
    final login = _loginController.text.trim();
    final senha = _senhaController.text.trim();

    if (login.isEmpty || senha.isEmpty) {
      _mostrarMensagem('Preencha login e senha.', erro: true);
      return;
    }

    final lista = Banco.funcionarios.values
        .map((m) => Funcionario.deMapa(m))
        .toList();

    final encontrou = lista.any((f) => f.login == login && f.senha == senha);

    if (encontrou) {
      if (!mounted) return;
      Navigator.pushReplacement(
        context,
        MaterialPageRoute(builder: (_) => const MenuPrincipal()),
      );
    } else {
      _mostrarMensagem('Login ou senha inválidos.', erro: true);
    }
  }

  Future<void> _cadastrar() async {
    final nome = _nomeController.text.trim();
    final login = _loginController.text.trim();
    final senha = _senhaController.text.trim();

    if (nome.isEmpty || login.isEmpty || senha.isEmpty) {
      _mostrarMensagem('Preencha todos os campos.', erro: true);
      return;
    }

    final jaExiste = Banco.funcionarios.values
        .map((m) => Funcionario.deMapa(m))
        .any((f) => f.login == login);

    if (jaExiste) {
      _mostrarMensagem('Este login já está cadastrado.', erro: true);
      return;
    }

    final novo = Funcionario(nome: nome, login: login, senha: senha);
    await Banco.funcionarios.add(novo.paraMapa());

    _nomeController.clear();
    _senhaController.clear();
    setState(() => _modoCadastro = false);
    _mostrarMensagem('Funcionário cadastrado! Agora faça login.');
  }

  @override
  void dispose() {
    _nomeController.dispose();
    _loginController.dispose();
    _senhaController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(_modoCadastro ? 'Cadastrar Funcionário' : 'Login - Comanda'),
      ),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 400),
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Icon(
                  _modoCadastro ? Icons.person_add : Icons.restaurant,
                  size: 64,
                  color: azul,
                ),
                const SizedBox(height: 24),
                if (_modoCadastro) ...[
                  TextField(
                    controller: _nomeController,
                    decoration: const InputDecoration(
                      labelText: 'Nome do Funcionário',
                      border: OutlineInputBorder(),
                    ),
                  ),
                  const SizedBox(height: 16),
                ],
                TextField(
                  controller: _loginController,
                  decoration: const InputDecoration(
                    labelText: 'Login',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 16),
                TextField(
                  controller: _senhaController,
                  obscureText: true,
                  decoration: const InputDecoration(
                    labelText: 'Senha',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 24),
                FilledButton(
                  style: FilledButton.styleFrom(
                    backgroundColor: _modoCadastro ? verde : azul,
                    padding: const EdgeInsets.symmetric(vertical: 16),
                  ),
                  onPressed: _modoCadastro ? _cadastrar : _entrar,
                  child: Text(_modoCadastro ? 'Salvar Cadastro' : 'Entrar'),
                ),
                const SizedBox(height: 12),
                TextButton(
                  onPressed: () {
                    setState(() => _modoCadastro = !_modoCadastro);
                  },
                  child: Text(
                    _modoCadastro
                        ? 'Já tem conta? Voltar para o Login'
                        : 'Primeiro acesso? Cadastrar Funcionário',
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}