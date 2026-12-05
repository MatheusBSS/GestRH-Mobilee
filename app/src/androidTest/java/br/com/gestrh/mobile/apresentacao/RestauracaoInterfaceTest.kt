package br.com.gestrh.mobile.apresentacao

import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.gestrh.mobile.apresentacao.componentes.ConfiguracaoBackup
import br.com.gestrh.mobile.apresentacao.tema.TemaGestRH
import br.com.gestrh.mobile.backup.*
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.Demanda
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*

class RestauracaoInterfaceTest {
    @get:Rule val tela = createAndroidComposeRule<ComponentActivity>()
    @Test fun cancelarMantemDadosEConfirmarSubstitui() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val banco = Room.inMemoryDatabaseBuilder(contexto, BancoDeDados::class.java).build()
        val arquivo = File(contexto.cacheDir, "restauracao-interface.json")
        val modelo = BackupViewModel(ExportadorBackup(banco, contexto.contentResolver), RestauradorBackup(banco, contexto.contentResolver))
        try {
            runBlocking { banco.demandas().inserir(Demanda(titulo = "Atual", prazo = LocalDate.now())) }
            arquivo.writeText(serializarBackup(listOf(Demanda(25, "Restaurada", LocalDate.now())), emptyList()))
            tela.setContent { TemaGestRH { ConfiguracaoBackup(modelo) } }
            fun selecionar() {
                tela.runOnIdle { modelo.selecionar(Uri.fromFile(arquivo)) }
                tela.waitUntil(5000) { tela.onAllNodesWithText("Substituir e restaurar").fetchSemanticsNodes().isNotEmpty() }
            }
            selecionar()
            tela.onNodeWithText("Cancelar").performClick()
            tela.onNodeWithText("Substituir e restaurar").assertDoesNotExist()
            runBlocking { assertEquals("Atual", banco.demandas().listarParaBackup().single().titulo) }
            selecionar()
            tela.onNodeWithText("Substituir e restaurar").performClick()
            tela.waitUntil(5000) { tela.onAllNodesWithText("Backup restaurado. Seus registros já estão disponíveis.").fetchSemanticsNodes().isNotEmpty() }
            runBlocking { assertEquals("Restaurada", banco.demandas().listarParaBackup().single().titulo) }
        } finally { arquivo.delete(); banco.close() }
    }
}
