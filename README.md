# Bora Rachar — divisão de contas em grupo

Aplicativo Android para dividir contas de refeições coletivas entre amigos, feito em **Kotlin + Jetpack Compose + Material 3 + Room (SQLite)** com arquitetura **MVVM**, como avaliação da disciplina *Android Aplicado* (Ciclo de Vida, SQLite e Listas) da Especialização em Programação para Dispositivos Móveis (UTFPR — Pato Branco).

As despesas comuns (refeições, bebidas compartilhadas, couvert, etc.) são rateadas igualmente entre todos os participantes, enquanto despesas individuais são cobradas apenas de quem as consumiu.

**Repositório:** <https://github.com/betoweber/BoraRachar-PosMoveis>

<p>
  <img src="docs/screenshots/home.png" width="190" alt="Menu principal com resumo da conta">
  <img src="docs/screenshots/pessoas.png" width="190" alt="Lista de pessoas participando do rateio">
  <img src="docs/screenshots/despesas.png" width="190" alt="Registro e lista de despesas">
  <img src="docs/screenshots/rateio.png" width="190" alt="Rateio final da conta por pessoa">
</p>

## Funcionalidades

- **Menu principal (`HomeScreen`)**: resumo ao vivo com o total gasto e a quantidade de pessoas na conta atual, além do acesso direto às três telas do app.
- **Cadastro de pessoas com sugestões (`PessoasScreen`)**:
  - Bottom sheet (`ModalBottomSheet`) para adicionar participantes;
  - Autocomplete em tempo real conforme digita, sugerindo nomes já cadastrados anteriormente na tabela `todasAsPessoas`;
  - Remoção individual de participantes ou limpeza completa da lista atual (mantendo o histórico de sugestões intacto).
- **Lançamento de despesas (`DespesasScreen`)**:
  - Campo de valor com máscara monetária em reais (`R$ 0,00`, separador de milhar e limite de 9 dígitos);
  - Opção **Despesa compartilhada**: quando marcada, desabilita automaticamente o seletor **Quem paga?** e ignora o pagador;
  - Lista das despesas já lançadas com opção de excluir qualquer item e feedback por `Snackbar`.
- **Rateio da conta (`RateioScreen`)**:
  - Card de destaque com o valor total da conta e o número de participantes;
  - Lista detalhada mostrando, para cada pessoa, o valor de rateio compartilhado, o valor individual (quando houver) e o total final a pagar;
  - Botão **Fazer um novo rateio?** com diálogo de confirmação que zera a conta atual (`despesas` e `pessoaParaRatear`) preservando o histórico de nomes (`todasAsPessoas`).
- **Rotação de tela e ciclo de vida**:
  - Dados persistidos em SQLite via Room e expostos como `StateFlow` no `AndroidViewModel`;
  - Estado temporário de formulários, sheets e diálogos preservado com `rememberSaveable`;
  - Layout adaptado para retrato e paisagem (scroll nas telas, botões que migram do `bottomBar` para o fim da lista em paisagem e proteção contra recorte de câmera/barras via `WindowInsets.safeDrawing`).
- **Identidade visual nativa**: Material 3 com Dynamic Color, logo e ícone adaptativo em **Vector Drawable** (sem perda de nitidez em nenhuma densidade) e Splash Screen nativa do Android 12+ em alta resolução (`xxxhdpi`).

## Fluxo de telas

A navegação é feita em *single-activity* (`MainActivity`) com `Navigation Compose` (`AppNavHost`), compartilhando uma única instância de `RachaContaViewModel`.

```mermaid
flowchart LR
    H["<b>HomeScreen</b><br/>menu principal + resumo"]
    P["<b>PessoasScreen</b><br/>participantes + bottom sheet<br/>com autocomplete"]
    D["<b>DespesasScreen</b><br/>lançamento + lista<br/>de despesas"]
    R["<b>RateioScreen</b><br/>total + divisão por pessoa<br/>+ novo rateio"]

    H -->|"Gerenciar Pessoas"| P
    H -->|"Registrar Despesas"| D
    H -->|"Rachar Conta"| R

    P -. "voltar" .-> H
    D -. "voltar" .-> H
    R -. "voltar / confirmar novo rateio" .-> H
```

## Arquitetura e banco de dados (MVVM + Room)

O app segue **MVVM** com fluxo unidirecional de dados: as telas observam `StateFlow`s via `collectAsStateWithLifecycle()` e disparam ações no `RachaContaViewModel`, que delega a persistência aos DAOs do **Room** (`racha_conta.db`).

### Tabelas no SQLite

| Entidade | Tabela | Papel |
|---|---|---|
| `PessoaHistorico` | `todasAsPessoas` | Histórico permanente de nomes (`nome` único) usado para sugestões de autocomplete |
| `PessoasRateio` | `pessoaParaRatear` | Pessoas participantes da conta atual (`nome` único) |
| `Despesa` | `despesas` | Despesas da conta atual (`valor`, `compartilhada`, `pagadorId` opcional com FK → `pessoaParaRatear.id` e `ON DELETE CASCADE`) |

- **Cadastro atômico (`@Transaction`)**: `PessoaDao.cadastrarPessoa(nome)` aplica `trim()`, ignora nomes vazios e grava em `todasAsPessoas` e `pessoaParaRatear` na mesma transação (`OnConflictStrategy.IGNORE` evita duplicatas).
- **Exclusão em cascata**: remover uma pessoa de `pessoaParaRatear` apaga automaticamente suas despesas individuais (via `ForeignKey.CASCADE`), mantém as despesas compartilhadas e preserva o nome em `todasAsPessoas`.
- **Novo rateio**: limpa `despesas` e `pessoaParaRatear`, mantendo `todasAsPessoas` para os próximos encontros.

### Onde vive o estado

| Tipo de estado | Onde fica | Sobrevive a |
|---|---|---|
| Pessoas (histórico e rateio) e despesas | SQLite (Room) | Rotação, fechamento e reinício do app |
| Lista de `ItemRateio` calculada | `RachaContaViewModel.rateio` (`combine` de `pessoaRateio` + `despesas`) | Rotação e recomposição |
| Campos de formulário, sheet e diálogos | `rememberSaveable` nas telas (`TextFieldValue.Saver` para o campo de valor) | Rotação de tela (`Activity.recreate()`) |

## Cálculo do rateio

O rateio é recalculado reativamente sempre que `pessoaParaRatear` ou `despesas` muda:

$$\text{cotaCompartilhada} = \frac{\sum \text{despesas compartilhadas}}{\text{qtd. de pessoas}}$$

$$\text{totalPessoa} = \text{cotaCompartilhada} + \sum \text{despesas individuais da pessoa}$$

**Exemplo (do enunciado da avaliação):**
3 pessoas (*Ana*, *Bruno* e *José Pereira*), jantar compartilhado de **R$ 45,00**, bebida compartilhada de **R$ 15,00** e bebida individual do José Pereira de **R$ 10,00**:
- Compartilhado total: `R$ 45,00 + R$ 15,00 = R$ 60,00` → **R$ 20,00** por pessoa
- **Ana**: R$ 20,00
- **Bruno**: R$ 20,00
- **José Pereira**: R$ 20,00 (rateio) + R$ 10,00 (individual) = **R$ 30,00**
- **Total da conta**: **R$ 70,00**

## Estrutura do projeto

```text
rachaconta/
└── app/src/
    ├── main/
    │   ├── java/br/edu/uftpr/racha_conta/
    │   │   ├── MainActivity.kt               ponto de entrada (enableEdgeToEdge + AppNavHost)
    │   │   ├── model/
    │   │   │   ├── AppDatabase.kt            singleton do banco Room (racha_conta.db)
    │   │   │   ├── ItemRateio.kt             modelo derivado exibido na tela de rateio
    │   │   │   ├── dao/
    │   │   │   │   ├── PessoaDao.kt          queries e @Transaction das tabelas de pessoas
    │   │   │   │   └── DespesaDao.kt         CRUD das despesas
    │   │   │   └── entity/
    │   │   │       ├── PessoaHistorico.kt    tabela todasAsPessoas
    │   │   │       ├── PessoasRateio.kt      tabela pessoaParaRatear
    │   │   │       └── Despesa.kt            tabela despesas (FK CASCADE para pessoaParaRatear)
    │   │   ├── viewmodel/
    │   │   │   └── RachaContaViewModel.kt    StateFlows, cálculo reativo do rateio e ações
    │   │   ├── view/
    │   │   │   ├── HomeScreen.kt             menu principal e card de resumo
    │   │   │   ├── PessoasScreen.kt          lista de participantes + bottom sheet com autocomplete
    │   │   │   ├── DespesasScreen.kt         formulário de despesa + lista de lançamentos
    │   │   │   ├── RateioScreen.kt           total da conta, rateio por pessoa e novo rateio
    │   │   │   ├── components/AppTopBar.kt   barra superior reutilizável
    │   │   │   └── navigation/AppNavHost.kt  rotas e NavHost do app
    │   │   ├── utils/
    │   │   │   └── CurrencyUtils.kt          máscara monetária (converterBrl) e formatação (toBrl)
    │   │   └── ui/theme/                     tema Material 3 (Color, Theme, Type)
    │   └── res/
    │       ├── drawable/                     logo_bora_rachar, ic_launcher_foreground/background (vetoriais)
    │       ├── drawable-xxxhdpi/             splash_icon_bora.png (1152×1152 para Android 12+ Splash)
    │       ├── mipmap-anydpi/                ícones adaptativos (ic_launcher e ic_launcher_round)
    │       └── values/                       colors, strings e themes (Splash Screen)
    ├── test/java/br/edu/uftpr/racha_conta/
    │   ├── CurrencyUtilsTest.kt              testes unitários da máscara e formatação BRL
    │   └── ItemRateioTest.kt                 testes unitários do cálculo do ItemRateio
    └── androidTest/java/br/edu/uftpr/racha_conta/
        ├── RachaContaDatabaseTest.kt         testes de banco Room em memória (DAOs, CASCADE, Transaction)
        └── RachaContaUiTest.kt               testes end-to-end de UI Compose e ciclo de vida
└── docs/screenshots/                         imagens deste README
```

## Como rodar

- **Requisitos**: Android Studio recente (AGP 9.5), dispositivo ou emulador com **Android 13+** (`minSdk` 33, `targetSdk` 37).
- **Pelo Android Studio**: abra a pasta `rachaconta`, aguarde o sync do Gradle e clique em **Run**.
- **Pelo terminal**: `./gradlew installDebug` com um emulador ou dispositivo conectado.
- **Principais dependências**: Jetpack Compose (BOM `2026.12.00`), Material 3, Navigation Compose, Lifecycle ViewModel/Runtime Compose e Room (`2.8.5`) com KSP.

## Testes

O projeto conta com **23 testes automatizados** (8 unitários + 5 de banco Room + 10 de UI Compose):

| Tipo | Arquivo | O que cobre | Comando |
|---|---|---|---|
| Unitários (JVM) | `CurrencyUtilsTest.kt` | `converterBrl` (vazio, zeros, centavos, milhares, milhões, caracteres inválidos, limite de 9 dígitos) e `Double.toBrl()` | `./gradlew testDebugUnitTest` |
| Unitários (JVM) | `ItemRateioTest.kt` | soma do `total` com despesas compartilhadas, individuais e combinadas | `./gradlew testDebugUnitTest` |
| Instrumentação (Room) | `RachaContaDatabaseTest.kt` | `cadastrarPessoa` nas duas tabelas com `trim`, duplicatas, `ON DELETE CASCADE` mantendo histórico, `limparRateio` e `DespesaDao` | `./gradlew connectedDebugAndroidTest` |
| Instrumentação (Compose UI) | `RachaContaUiTest.kt` | menu principal, cadastro/remoção/autocomplete, limpar lista, validações de botões desabilitados, checkbox desabilitando pagador, remoção de despesa, estado vazio no rateio, ciclo de vida (`Activity.recreate()`) e fluxo completo do exemplo da avaliação + novo rateio | `./gradlew connectedDebugAndroidTest` |

## Relação com o enunciado

| Questão do enunciado | Implementação no app |
|---|---|
| **Q1 – Menu principal** com Cadastrar Pessoas, Lançar Despesas e Ratear Conta | `HomeScreen` com os 3 botões de navegação + card de resumo em tempo real |
| **Q2 – Cadastrar Pessoa** com sugestões de `todasAsPessoas` e persistência em `pessoaParaRatear` | `PessoasScreen` + `CadastrarPessoaSheet` com autocomplete ao digitar e `PessoaDao.cadastrarPessoa` salvando nas duas tabelas SQLite |
| **Q3 – Lançar Despesas** com Valor, CheckBox "Despesa Compartilhada", seletor "Quem Paga" desabilitado quando compartilhada e botão Adicionar | `DespesasScreen` + `QuemPagaDropDown` salvando na tabela `despesas` + lista de lançamentos com remoção |
| **Q4 – Ratear Despesa** listando cada usuário e seu valor final (compartilhado + individual) | `RateioScreen` + `RachaContaViewModel.rateio` com detalhamento por pessoa e botão para iniciar um novo rateio |

## Decisões e limitações

- **Jetpack Compose + Room sobre SQLite**: o enunciado menciona componentes da época de Views/XML (`EditText`, `AutoCompleteTextView`, `Spinner`) e SQLite puro; aqui foram usados seus equivalentes modernos oficiais (`OutlinedTextField` com sugestões, `ExposedDropdownMenuBox`, `LazyColumn` e Room sobre SQLite), mantendo integralmente as tabelas, regras e fluxos pedidos.
- **Unicidade de nomes**: o índice `UNIQUE` em `nome` no SQLite é *case-sensitive* por padrão (ex.: `"Ana"` e `"ana"` são tratados como distintos).
- **Fora de escopo**: descrição textual por despesa, edição de despesa já lançada, histórico de contas encerradas e divisão personalizada por peso/percentual.
