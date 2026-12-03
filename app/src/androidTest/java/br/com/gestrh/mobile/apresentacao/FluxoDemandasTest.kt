package br.com.gestrh.mobile.apresentacao

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withId
import br.com.gestrh.mobile.apresentacao.tema.TemaGestRH
import br.com.gestrh.mobile.dados.RepositorioDemandas
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.SituacaoDemanda
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FluxoDemandasTest {
    @get:Rule
    val tela = createAndroidComposeRule<ComponentActivity>()
    private lateinit var banco: BancoDeDados
    private lateinit var repositorio: RepositorioDemandas

    @Before
    fun preparar() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        banco = Room.inMemoryDatabaseBuilder(contexto, BancoDeDados::class.java).build()
        repositorio = RepositorioDemandas(banco.demandas())
        tela.setContent { TemaGestRH { AplicativoGestRH(repositorio, br.com.gestrh.mobile.dados.RepositorioFuncionarios(banco.funcionarios())) } }
        aguardarTexto("Nenhuma demanda cadastrada")
    }

    @After
    fun limpar() {
        tela.runOnIdle { tela.activity.viewModelStore.clear() }
        banco.close()
    }

    private fun aguardarTexto(texto: String) {
        tela.waitUntil(5_000) {
            runCatching {
                if (tela.onAllNodesWithText(texto).fetchSemanticsNodes().isEmpty()) {
                    tela.onNodeWithTag("lista_demandas").performScrollToNode(hasText(texto))
                }
                tela.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
            }.getOrDefault(false)
        }
        runCatching { tela.onNodeWithText(texto).performScrollTo() }
    }

    @Test
    fun cadastraEConsultaDemandaSemReabrirAplicativo() {
        tela.onNodeWithTag("lista_demandas").performScrollToNode(hasText("Nova demanda"))
        tela.onNodeWithText("Nova demanda").performClick()
        tela.onNodeWithText("Título *").performTextInput("Férias de exemplo")
        tela.onNodeWithText("Observação (opcional)").performScrollTo().performTextInput("Conferir datas")
        tela.onNodeWithText("Selecionar prazo *").performScrollTo().performClick()
        onView(withId(android.R.id.button1)).perform(click())
        tela.onNodeWithText("Em andamento").performScrollTo().performClick()
        tela.onNodeWithText("Alta").performScrollTo().performClick()
        tela.onNodeWithText("Salvar demanda").performScrollTo().performClick()
        aguardarTexto("Demanda salva no celular.")
        tela.onNodeWithText("Voltar ao início").performScrollTo().performClick()
        aguardarTexto("Férias de exemplo")
        tela.onNodeWithText("Férias de exemplo").performScrollTo().assertIsDisplayed()
        tela.onNodeWithText("Situação: Em andamento").performScrollTo().assertIsDisplayed()
        tela.onNodeWithText("Conferir datas").performScrollTo().assertIsDisplayed()
        tela.onNodeWithText("Nenhuma demanda cadastrada").assertDoesNotExist()
        runBlocking {
            val registros = repositorio.observarDemandas().first()
            assertEquals(1, registros.size)
            assertEquals(LocalDate.now(), registros.single().prazo)
            assertEquals(SituacaoDemanda.EM_ANDAMENTO, registros.single().situacao)
            assertEquals(br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda.ALTA, registros.single().prioridade)
        }
        tela.onNodeWithTag("lista_demandas").performScrollToNode(hasText("Nova demanda"))
        tela.onNodeWithText("Nova demanda").performClick()
        tela.onNodeWithText("Férias de exemplo").assertDoesNotExist()
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        runBlocking { assertEquals(1, repositorio.observarDemandas().first().size) }
    }

    @Test
    fun cancelarPreenchimentoNaoCriaDemanda() {
        tela.onNodeWithTag("lista_demandas").performScrollToNode(hasText("Nova demanda"))
        tela.onNodeWithText("Nova demanda").performClick()
        tela.onNodeWithText("Título *").performTextInput("Não salvar")
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        aguardarTexto("Nenhuma demanda cadastrada")
        runBlocking { assertEquals(0, repositorio.observarDemandas().first().size) }
    }
    @Test
    fun editaDemandaExistenteEAbreNovoCadastroVazio() {
        val id = runBlocking {
            repositorio.cadastrar("Demanda original", LocalDate.of(2026, 10, 25), "Observação original", SituacaoDemanda.EM_ANDAMENTO)
        }
        aguardarTexto("Demanda original")
        tela.onNodeWithText("Demanda original").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Título *").assertTextContains("Demanda original")
        tela.onNodeWithText("Observação (opcional)").assertTextContains("Observação original")
        tela.onNodeWithText("Título *").performTextReplacement("Demanda revisada")
        tela.onNodeWithText("Observação (opcional)").performScrollTo().performTextReplacement("Observação revisada")
        tela.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        aguardarTexto("Alterações salvas no celular.")
        tela.onNodeWithText("Voltar ao início").performScrollTo().performClick()
        aguardarTexto("Demanda revisada")
        runBlocking {
            val registros = repositorio.observarDemandas().first()
            assertEquals(1, registros.size)
            assertEquals(id, registros.single().id)
            assertEquals("Observação revisada", registros.single().observacao)
            assertEquals(SituacaoDemanda.EM_ANDAMENTO, registros.single().situacao)
        }
        tela.onNodeWithTag("lista_demandas").performScrollToNode(hasText("Nova demanda"))
        tela.onNodeWithText("Nova demanda").performClick()
        tela.onNodeWithText("Demanda revisada").assertDoesNotExist()
    }

    @Test
    fun cancelaEdicaoSemAlterarDemanda() {
        val original = runBlocking {
            val id = repositorio.cadastrar("Manter demanda", LocalDate.of(2026, 10, 25), "Manter observação")
            requireNotNull(repositorio.buscarDemanda(id))
        }
        aguardarTexto("Manter demanda")
        tela.onNodeWithText("Manter demanda").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Título *").performTextReplacement("Descartar alteração")
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        aguardarTexto("Manter demanda")
        runBlocking { assertEquals(listOf(original), repositorio.observarDemandas().first()) }
        tela.onNodeWithText("Manter demanda").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Título *").assertTextContains("Manter demanda")
    }

    @Test
    fun alteraSituacaoEPermiteCancelarNovaAlteracao() {
        val id = runBlocking {
            repositorio.cadastrar("Conferir folha", LocalDate.of(2026, 10, 25), "Conferir informações")
        }
        aguardarTexto("Conferir folha")
        tela.onNodeWithText("Conferir folha").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Pendente").performScrollTo().assertIsSelected()
        tela.onNodeWithText("Concluída").performScrollTo().performClick()
        tela.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        aguardarTexto("Alterações salvas no celular.")
        tela.onNodeWithText("Voltar ao início").performScrollTo().performClick()
        aguardarTexto("Situação: Concluída")
        runBlocking {
            val registros = repositorio.observarDemandas().first()
            assertEquals(1, registros.size)
            assertEquals(id, registros.single().id)
            assertEquals(SituacaoDemanda.CONCLUIDA, registros.single().situacao)
        }
        tela.onNodeWithText("Conferir folha").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Concluída").performScrollTo().assertIsSelected()
        tela.onNodeWithText("Em andamento").performScrollTo().performClick()
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        aguardarTexto("Situação: Concluída")
        runBlocking { assertEquals(SituacaoDemanda.CONCLUIDA, repositorio.buscarDemanda(id)?.situacao) }
    }

    @Test
    fun cadastraComFuncionarioTrocaCancelaERemoveVinculo() {
        val funcionarios = br.com.gestrh.mobile.dados.RepositorioFuncionarios(banco.funcionarios())
        val ana = runBlocking { funcionarios.cadastrar("Ana exemplo") }
        val bruno = runBlocking { funcionarios.cadastrar("Bruno exemplo") }
        tela.onNodeWithTag("lista_demandas").performScrollToNode(hasText("Nova demanda"))
        tela.onNodeWithText("Nova demanda").performClick()
        tela.onNodeWithText("Título *").performTextInput("Férias vinculadas")
        tela.onNodeWithText("Selecionar prazo *").performScrollTo().performClick()
        onView(withId(android.R.id.button1)).perform(click())
        tela.onNodeWithText("Sem funcionário").performScrollTo().performClick()
        aguardarTexto("Ana exemplo")
        tela.onNodeWithText("Ana exemplo").performClick()
        tela.onNodeWithText("Salvar demanda").performScrollTo().performClick()
        aguardarTexto("Demanda salva no celular.")
        tela.onNodeWithText("Voltar ao início").performScrollTo().performClick()
        aguardarTexto("Funcionário: Ana exemplo")
        val id = runBlocking {
            val demanda = repositorio.observarDemandas().first().single()
            assertEquals(ana, demanda.funcionarioId)
            demanda.id
        }
        tela.onNodeWithText("Férias vinculadas").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Ana exemplo").performScrollTo().performClick()
        tela.onNodeWithText("Bruno exemplo").performClick()
        tela.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        aguardarTexto("Alterações salvas no celular.")
        tela.onNodeWithText("Voltar ao início").performScrollTo().performClick()
        aguardarTexto("Funcionário: Bruno exemplo")
        tela.onNodeWithText("Férias vinculadas").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Remover vínculo").performScrollTo().performClick()
        tela.onNodeWithText("Cancelar").performScrollTo().performClick()
        aguardarTexto("Funcionário: Bruno exemplo")
        runBlocking { assertEquals(bruno, repositorio.buscarDemanda(id)?.funcionarioId) }
        tela.onNodeWithText("Férias vinculadas").performScrollTo().performClick()
        tela.onNodeWithText("Editar demanda").performScrollTo().performClick()
        aguardarTexto("Salvar alterações")
        tela.onNodeWithText("Remover vínculo").performScrollTo().performClick()
        tela.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        aguardarTexto("Alterações salvas no celular.")
        tela.onNodeWithText("Voltar ao início").performScrollTo().performClick()
        aguardarTexto("Férias vinculadas")
        tela.onNodeWithText("Funcionário: Bruno exemplo").assertDoesNotExist()
        runBlocking {
            assertEquals(null, repositorio.buscarDemanda(id)?.funcionarioId)
            assertEquals(1, repositorio.observarDemandas().first().size)
        }
    }

}
