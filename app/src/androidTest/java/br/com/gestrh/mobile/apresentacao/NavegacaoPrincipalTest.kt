package br.com.gestrh.mobile.apresentacao

import android.content.Context
import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.pressBack
import br.com.gestrh.mobile.apresentacao.tema.TemaGestRH
import br.com.gestrh.mobile.dados.RepositorioDemandas
import br.com.gestrh.mobile.dados.RepositorioFuncionarios
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test


internal fun registrarEvidencia(nome: String) {
    val instrumentacao = InstrumentationRegistry.getInstrumentation()
    val pasta = File(instrumentacao.targetContext.getExternalFilesDir(null), "capturas-navegacao")
    pasta.mkdirs()
    instrumentacao.waitForIdleSync()
    android.os.SystemClock.sleep(300)
    val imagem = requireNotNull(instrumentacao.uiAutomation.takeScreenshot())
    File(pasta, "$nome.png").outputStream().use { imagem.compress(Bitmap.CompressFormat.PNG, 100, it) }
    imagem.recycle()
}

class NavegacaoPrincipalTest {
    @get:Rule
    val tela = createAndroidComposeRule<ComponentActivity>()
    private lateinit var banco: BancoDeDados
    private lateinit var restauracao: StateRestorationTester

    @Before
    fun preparar() {
        banco = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), BancoDeDados::class.java
        ).build()
        restauracao = StateRestorationTester(tela)
        restauracao.setContent {
            TemaGestRH {
                AplicativoGestRH(RepositorioDemandas(banco.demandas()), RepositorioFuncionarios(banco.funcionarios()))
            }
        }
        tela.waitUntil(5_000) { tela.onAllNodesWithTag("resumo_demandas").fetchSemanticsNodes().isNotEmpty() }
    }

    @After
    fun limpar() {
        tela.runOnIdle { tela.activity.viewModelStore.clear() }
        banco.close()
    }

    private fun registrarTela(nome: String) {
        tela.waitForIdle()
        val instrumentacao = InstrumentationRegistry.getInstrumentation()
        val pasta = File(instrumentacao.targetContext.getExternalFilesDir(null), "capturas-navegacao")
        pasta.mkdirs()
        instrumentacao.waitForIdleSync()
        android.os.SystemClock.sleep(300)
        val imagem = requireNotNull(instrumentacao.uiAutomation.takeScreenshot())
        File(pasta, "$nome.png").outputStream().use { imagem.compress(Bitmap.CompressFormat.PNG, 100, it) }
        imagem.recycle()
    }

    @Test
    fun trocaSecoesPreservaConsultaERestauraSelecao() {
        registrarTela("01-inicio")
        tela.onNodeWithTag("navegacao_DEMANDAS").performClick()
        registrarTela("02-demandas")
        tela.onNodeWithTag("busca_demandas").performScrollTo().performTextInput("Férias")
        tela.onNodeWithTag("filtro_VENCIDAS").performScrollTo().performClick()
        tela.onNodeWithTag("navegacao_CONFIGURACOES").performClick()
        tela.onNodeWithText("Dados neste aparelho").assertIsDisplayed()
        registrarTela("04-configuracoes")
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").performClick()
        tela.onNodeWithText("Novo funcionário").assertIsDisplayed()
        registrarTela("03-funcionarios")
        tela.onNodeWithTag("navegacao_DEMANDAS").performClick()
        restauracao.emulateSavedInstanceStateRestore()
        tela.onNodeWithTag("navegacao_DEMANDAS").assertIsSelected()
        tela.onNodeWithTag("busca_demandas").performScrollTo().assertTextContains("Férias")
        tela.onNodeWithTag("filtro_VENCIDAS").performScrollTo().assertIsSelected()
        pressBack()
        tela.onNodeWithTag("navegacao_INICIO").assertIsSelected()
    }

    @Test
    fun formularioOcultaBarraECancelamentoRetornaAOrigem() {
        tela.onNodeWithTag("navegacao_DEMANDAS").performClick()
        tela.onNodeWithText("Nova demanda").performClick()
        tela.onNodeWithTag("navegacao_INICIO").assertDoesNotExist()
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        tela.onNodeWithTag("navegacao_DEMANDAS").assertIsSelected()
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").performClick()
        tela.onNodeWithText("Novo funcionário").performClick()
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").assertDoesNotExist()
        pressBack()
        tela.onNodeWithTag("navegacao_FUNCIONARIOS").assertIsSelected()
    }
}
