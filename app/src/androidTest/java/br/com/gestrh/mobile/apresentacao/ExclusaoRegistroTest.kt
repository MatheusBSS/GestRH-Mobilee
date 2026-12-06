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
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*

class ExclusaoRegistroTest {
    @get:Rule val tela = createAndroidComposeRule<ComponentActivity>()
    private lateinit var banco: BancoDeDados
    private lateinit var demandas: RepositorioDemandas
    private var id = 0L
    private var pessoa = 0L
    @Before fun preparar() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), BancoDeDados::class.java).build()
        demandas = RepositorioDemandas(banco.demandas())
        val funcionarios = RepositorioFuncionarios(banco.funcionarios())
        runBlocking {
            pessoa = funcionarios.cadastrar("Ana exclusão")
            id = demandas.cadastrar("Atividade vinculada", LocalDate.now(), funcionarioId = pessoa)
        }
        tela.setContent { TemaGestRH { AplicativoGestRH(demandas, funcionarios) } }
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").performClick()
        aguardar("Ana exclusão")
        tela.onNodeWithText("Ana exclusão").performClick()
        aguardar("Atividade vinculada")
    }
    @After fun limpar() { tela.runOnIdle { tela.activity.viewModelStore.clear() }; banco.close() }
    private fun aguardar(texto: String) {
        tela.waitUntil(5000) { tela.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }
    @Test fun cancelarPreservaEConfirmarExcluiSomenteDemanda() {
        tela.onNodeWithText("Atividade vinculada").performScrollTo().performClick()
        tela.onNodeWithText("Excluir demanda").performScrollTo().performClick()
        tela.onNodeWithText("Confirmar exclusão").assertIsDisplayed()
        tela.waitForIdle(); registrarEvidencia("10-confirmacao-exclusao")
        tela.onNodeWithText("Cancelar").performClick()
        runBlocking { assertNotNull(demandas.buscarDemanda(id)) }
        tela.onNodeWithText("Excluir demanda").performScrollTo().performClick()
        tela.onNodeWithText("Sim, excluir").performClick()
        aguardar("Nenhuma demanda vinculada a este funcionário.")
        runBlocking {
            assertNull(demandas.buscarDemanda(id))
            assertEquals(1, banco.funcionarios().listarParaBackup().size)
        }
    }
    @Test fun confirmaExclusaoDaPessoaEPreservaDemanda() {
        tela.onNodeWithText("Excluir funcionário").performClick()
        tela.waitForIdle(); registrarEvidencia("11-exclusao-funcionario")
        tela.onNodeWithText("Cancelar").performClick()
        runBlocking { assertEquals(pessoa, demandas.buscarDemanda(id)?.funcionarioId) }
        tela.onNodeWithText("Excluir funcionário").performClick()
        tela.onNodeWithText("Sim, excluir").performClick()
        aguardar("Nenhum funcionário cadastrado")
        runBlocking {
            assertNotNull(demandas.buscarDemanda(id))
            assertNull(demandas.buscarDemanda(id)?.funcionarioId)
        }
    }
}
