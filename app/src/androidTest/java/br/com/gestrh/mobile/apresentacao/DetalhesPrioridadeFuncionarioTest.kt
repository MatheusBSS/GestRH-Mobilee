package br.com.gestrh.mobile.apresentacao

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.gestrh.mobile.apresentacao.tema.TemaGestRH
import br.com.gestrh.mobile.dados.*
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.assertEquals

class DetalhesPrioridadeFuncionarioTest {
    @get:Rule val tela = createAndroidComposeRule<ComponentActivity>()
    private lateinit var banco: BancoDeDados
    private lateinit var demandas: RepositorioDemandas
    private var id = 0L
    private val observacao = "Observação completa para conferir o vínculo e o prazo da atividade. ".repeat(12)

    @Before fun preparar() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), BancoDeDados::class.java).build()
        demandas = RepositorioDemandas(banco.demandas())
        val funcionarios = RepositorioFuncionarios(banco.funcionarios())
        runBlocking {
            val ana = funcionarios.cadastrar("Ana teste")
            val bruno = funcionarios.cadastrar("Bruno teste")
            funcionarios.cadastrar("Carla sem demandas")
            id = demandas.cadastrar("Férias Ana", LocalDate.now().plusDays(3), observacao, funcionarioId = ana)
            demandas.cadastrar("Folha Bruno", LocalDate.now(), funcionarioId = bruno)
            demandas.cadastrar("Atividade geral", LocalDate.now())
        }
        tela.setContent { TemaGestRH { AplicativoGestRH(demandas, funcionarios) } }
    }
    @After fun limpar() {
        tela.runOnIdle { tela.activity.viewModelStore.clear() }
        banco.close()
    }
    private fun aguardar(texto: String) {
        tela.waitUntil(5_000) { tela.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }
    @Test fun consultaPessoaAbreDetalhesEditaPrioridadeEPreservaOrigem() {
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").performClick()
        aguardar("Ana teste")
        tela.onNodeWithText("Ana teste").performScrollTo().assertIsDisplayed()
        tela.waitForIdle(); registrarEvidencia("05-funcionarios-cadastrados")
        tela.onNodeWithText("Ana teste").performClick()
        aguardar("Férias Ana")
        tela.onNodeWithText("Folha Bruno").assertDoesNotExist()
        tela.onNodeWithText("Atividade geral").assertDoesNotExist()
        tela.waitForIdle(); registrarEvidencia("06-demandas-do-funcionario")
        tela.onNodeWithText("Férias Ana").performClick()
        aguardar("Detalhes da demanda")
        tela.waitForIdle(); registrarEvidencia("07-detalhes-demanda")
        tela.onNodeWithText(observacao.trim()).assertExists()
        tela.onNodeWithText("Prioridade: Média").performScrollTo().assertIsDisplayed()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        tela.onNodeWithText("Alta").performScrollTo().performClick()
        tela.waitForIdle(); registrarEvidencia("08-edicao-prioridade")
        tela.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        aguardar("Alterações salvas no celular.")
        tela.onNodeWithText("Voltar à lista").performScrollTo().performClick()
        aguardar("Férias Ana")
        runBlocking { assertEquals(PrioridadeDemanda.ALTA, demandas.buscarDemanda(id)?.prioridade) }
        tela.onNodeWithText("Férias Ana").performClick()
        tela.onNodeWithText("Prioridade: Alta").performScrollTo().assertIsDisplayed()
        tela.waitForIdle(); registrarEvidencia("09-prioridade-salva")
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        tela.onNodeWithText("Baixa").performScrollTo().performClick()
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        runBlocking { assertEquals(PrioridadeDemanda.ALTA, demandas.buscarDemanda(id)?.prioridade) }
    }
    @Test fun informaPessoaSemDemandas() {
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").performClick()
        aguardar("Carla sem demandas")
        tela.onNodeWithText("Carla sem demandas").performScrollTo().performClick()
        aguardar("Nenhuma demanda vinculada a este funcionário.")
        tela.onNodeWithText("Férias Ana").assertDoesNotExist()
        tela.onNodeWithText("Voltar aos funcionários").performClick()
        aguardar("Novo funcionário")
    }
}
