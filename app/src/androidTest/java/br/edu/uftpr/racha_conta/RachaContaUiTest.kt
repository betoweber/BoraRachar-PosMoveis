package br.edu.uftpr.racha_conta

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.uftpr.racha_conta.model.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RachaContaUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun limparBancoAntesDoTeste() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        runBlocking {
            db.clearAllTables()
        }
        composeRule.waitForIdle()
    }

    private fun cadastrarPessoaNaTela(nome: String) {
        composeRule.onNodeWithText("Adicionar pessoa").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Cadastrar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasSetTextAction()).performTextInput(nome)
        composeRule.onNodeWithText("Cadastrar").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(nome).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun homeScreen_exibeMenuPrincipalComTresOpcoes() {
        composeRule.onNodeWithText("Bora Rachar").assertIsDisplayed()
        composeRule.onNodeWithText("Gerenciar Pessoas").assertIsDisplayed()
        composeRule.onNodeWithText("Registrar Despesas").assertIsDisplayed()
        composeRule.onNodeWithText("Rachar Conta").assertIsDisplayed()
    }

    @Test
    fun pessoasScreen_cadastraRemoveESugereDoHistorico() {
        composeRule.onNodeWithText("Gerenciar Pessoas").performClick()

        cadastrarPessoaNaTela("José Pereira")
        composeRule.onNodeWithText("José Pereira").assertIsDisplayed()

        // Remove do rateio atual (mas mantém no histórico todasAsPessoas)
        composeRule.onNodeWithContentDescription("Remover José Pereira").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("José Pereira").fetchSemanticsNodes().isEmpty()
        }

        // Abre novamente e verifica sugestão automática ao digitar "jos"
        composeRule.onNodeWithText("Adicionar pessoa").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Cadastrar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("jos")
        composeRule.onNodeWithText("José Pereira").assertIsDisplayed()
        composeRule.onNodeWithText("José Pereira").performClick()
        composeRule.onNodeWithText("Cadastrar").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("1 Pessoa rachando").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("José Pereira").assertIsDisplayed()
    }

    @Test
    fun pessoasScreen_limparListaRemoveParticipantesEMantemHistorico() {
        composeRule.onNodeWithText("Gerenciar Pessoas").performClick()
        cadastrarPessoaNaTela("Carla")
        cadastrarPessoaNaTela("Diego")

        composeRule.onNodeWithContentDescription("Limpar lista").performClick()
        composeRule.onNodeWithText("Limpar").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Nenhuma pessoa no rateio ainda.", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Histórico de sugestões continua salvo
        composeRule.onNodeWithText("Adicionar pessoa").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Cadastrar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("car")
        composeRule.onNodeWithText("Carla").assertIsDisplayed()
    }

    @Test
    fun pessoasScreen_botaoCadastrarDesabilitadoQuandoNomeVazio() {
        composeRule.onNodeWithText("Gerenciar Pessoas").performClick()
        composeRule.onNodeWithText("Adicionar pessoa").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Cadastrar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Cadastrar").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("   ")
        composeRule.onNodeWithText("Cadastrar").assertIsNotEnabled()
    }

    @Test
    fun despesasScreen_botaoAdicionarDesabilitadoQuandoValorZeradoOuSemPagador() {
        composeRule.onNodeWithText("Registrar Despesas").performClick()

        // Valor zerado -> desabilitado
        composeRule.onNodeWithText("Adicionar despesa").assertIsNotEnabled()
        // Valor > 0 mas individual sem pessoa selecionada -> continua desabilitado
        composeRule.onNode(hasSetTextAction()).performTextInput("2500")
        composeRule.onNodeWithText("Adicionar despesa").assertIsNotEnabled()
        // Marca compartilhada -> agora habilita
        composeRule.onNodeWithText("Despesa compartilhada").performClick()
        composeRule.onNodeWithText("Adicionar despesa").assertIsEnabled()
    }

    @Test
    fun despesasScreen_despesaCompartilhadaDesabilitaQuemPaga() {
        composeRule.onNodeWithText("Registrar Despesas").performClick()

        composeRule.onNodeWithText("Quem paga?").assertIsEnabled()
        composeRule.onNodeWithText("Despesa compartilhada").performClick()

        composeRule.onNodeWithText("Dividindo entre todos").assertIsDisplayed()
        composeRule.onNodeWithText("Quem paga?").assertIsNotEnabled()
    }

    @Test
    fun despesasScreen_removeDespesaDaLista() {
        composeRule.onNodeWithText("Registrar Despesas").performClick()

        composeRule.onNodeWithText("Despesa compartilhada").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("3000")
        composeRule.onNodeWithText("Adicionar despesa").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Despesas lançadas (1)").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithContentDescription("Remover despesa").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Despesas lançadas (1)").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun rateioScreen_estadoVazioQuandoSemPessoas() {
        composeRule.onNodeWithText("Rachar Conta").performClick()

        composeRule.onNodeWithText("Nenhuma pessoa cadastrada no rateio ainda.").assertIsDisplayed()
        composeRule.onNodeWithText("Fazer um novo rateio?").assertDoesNotExist()
    }

    @Test
    fun cicloDeVida_recreatePreservaFormularioEDados() {
        composeRule.onNodeWithText("Registrar Despesas").performClick()
        composeRule.onNodeWithText("Despesa compartilhada").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("12345")

        // Simula recriação da Activity (ex: rotação de tela)
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Registro de Despesas").assertIsDisplayed()
        composeRule.onNodeWithText("123,45").assertIsDisplayed()
        composeRule.onNodeWithText("Dividindo entre todos").assertIsDisplayed()
        composeRule.onNodeWithText("Adicionar despesa").assertIsEnabled()
    }

    @Test
    fun fluxoCompleto_exemploDaAvaliacaoENovoRateio() {
        // 1. Cadastrar 3 pessoas (Ana, Bruno, José Pereira)
        composeRule.onNodeWithText("Gerenciar Pessoas").performClick()
        cadastrarPessoaNaTela("Ana")
        cadastrarPessoaNaTela("Bruno")
        cadastrarPessoaNaTela("José Pereira")
        composeRule.onNodeWithContentDescription("Voltar").performClick()

        // 2. Lançar despesas: R$ 45,00 (compartilhada), R$ 15,00 (compartilhada), R$ 10,00 (José Pereira)
        composeRule.onNodeWithText("Registrar Despesas").performClick()

        // Marca compartilhada e lança R$ 45,00
        composeRule.onNodeWithText("Despesa compartilhada").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("4500")
        composeRule.onNodeWithText("Adicionar despesa").performClick()
        composeRule.waitForIdle()

        // Ainda compartilhada, lança R$ 15,00
        composeRule.onNode(hasSetTextAction()).performTextInput("1500")
        composeRule.onNodeWithText("Adicionar despesa").performClick()
        composeRule.waitForIdle()

        // Desmarca compartilhada e lança R$ 10,00 para José Pereira
        composeRule.onNodeWithText("Despesa compartilhada").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("1000")
        composeRule.onNodeWithText("Quem paga?").performClick()
        composeRule.onNodeWithText("José Pereira").performClick()
        composeRule.onNodeWithText("Adicionar despesa").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Despesas lançadas (3)").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithContentDescription("Voltar").performClick()

        // 3. Abrir Rateio e validar cálculo: Total R$ 70,00 | José R$ 30,00 | Ana e Bruno R$ 20,00
        composeRule.onNodeWithText("Rachar Conta").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("3 pessoas").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("70,00", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("30,00", substring = true).assertIsDisplayed()
        composeRule.onAllNodesWithText("20,00", substring = true)[0].assertIsDisplayed()

        // 4. Fazer um novo rateio e validar retorno para Home zerada
        composeRule.onNodeWithText("Fazer um novo rateio?").performClick()
        composeRule.onNodeWithText("Confirmar").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Bora Rachar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("0").assertIsDisplayed()
    }
}
