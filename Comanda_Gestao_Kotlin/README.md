# Comanda – Módulo de Gestão de Comandas Abertas e Busca (Kotlin/Android)

Versão em Kotlin só com o módulo de **gestão de comandas abertas e busca**. O modelo de dados espelha o app Flutter (`Comanda`, `ItemComanda`, preços em centavos).

## O que o módulo faz
- Lista as comandas abertas (mesa, número, itens, total) em tempo real.
- Detalhe da comanda: aumentar/diminuir quantidade, remover item (com confirmação) e **fechar a comanda** (com confirmação).
- Busca por número de **mesa ou comanda** (só comandas abertas), atualizando enquanto digita.
- Comanda fechada não pode mais ser editada (garantido no SQL).

## Arquivos
| Arquivo | Papel |
|---|---|
| `data/ComandaDao.kt` | Consultas Room (abertas, detalhe, busca, editar, remover, fechar) |
| `data/ComandaRepository.kt` | Regras: limite de quantidade (1–99), 0 remove, resultados da edição |
| `ui/ComandaViewModel.kt` | Estado da busca, eventos (toasts) e ações das telas |
| `ui/ComandasAbertasActivity.kt` | Tela inicial com a lista (+ adapter de comandas) |
| `ui/DetalheComandaActivity.kt` | Itens, quantidade, remover, fechar |
| `ui/BuscaMesaActivity.kt` | Busca por mesa/comanda |
| `data/ComandaEntities.kt`, `data/ComandaDatabase.kt` | Apoio: entidades Room e banco (necessários para o módulo rodar sozinho) |

Se o resto do grupo já tem as entidades/banco, basta ajustar os nomes nesses dois arquivos.
Como não há tela de lançamento aqui, a lista vazia mostra o botão **Gerar dados de exemplo**.

## Rodar
Abra a pasta no Android Studio (JDK 17) e execute o app, ou:

```
./gradlew testDebugUnitTest          # testes unitários (JVM, sem emulador)
./gradlew connectedAndroidTest       # testes do DAO com Room em memória (precisa de emulador/dispositivo)
```

## Testes
- `ComandaRepositoryTest` (20) e `ComandaViewModelTest` (17): usam `FakeComandaDao` em memória, sem Android.
- `ComandaDaoTest` (androidTest): consultas SQL reais com Room.
