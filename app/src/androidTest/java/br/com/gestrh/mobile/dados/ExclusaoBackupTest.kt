package br.com.gestrh.mobile.dados

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.gestrh.mobile.backup.ExportadorBackup
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.*
import java.io.File
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ExclusaoBackupTest {
    @Test fun excluirFuncionarioMantemDemandasEPersisteDepoisDeReabrir() = runBlocking {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val nome = "exclusao-${UUID.randomUUID()}.db"
        val banco = Room.databaseBuilder(contexto, BancoDeDados::class.java, nome).build()
        var id = 0L
        try {
            val funcionarios = RepositorioFuncionarios(banco.funcionarios())
            val demandas = RepositorioDemandas(banco.demandas())
            val pessoa = funcionarios.cadastrar("Ana")
            id = demandas.cadastrar("Férias", LocalDate.now(), funcionarioId = pessoa, prioridade = PrioridadeDemanda.ALTA)
            funcionarios.excluir(pessoa)
            assertNull(demandas.buscarDemanda(id)?.funcionarioId)
            assertEquals(PrioridadeDemanda.ALTA, demandas.buscarDemanda(id)?.prioridade)
        } finally { banco.close() }
        val reaberto = Room.databaseBuilder(contexto, BancoDeDados::class.java, nome).build()
        try {
            assertTrue(reaberto.funcionarios().listarParaBackup().isEmpty())
            val demandas = RepositorioDemandas(reaberto.demandas())
            assertEquals("Férias", demandas.buscarDemanda(id)?.titulo)
            demandas.excluir(id)
            assertNull(demandas.buscarDemanda(id))
        } finally { reaberto.close(); contexto.deleteDatabase(nome) }
    }
    @Test fun exportaArquivoCompletoSemModificarDados() = runBlocking {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val banco = Room.inMemoryDatabaseBuilder(contexto, BancoDeDados::class.java).build()
        val arquivo = File(contexto.cacheDir, "backup-${UUID.randomUUID()}.json")
        try {
            val pessoa = RepositorioFuncionarios(banco.funcionarios()).cadastrar("João \"Teste\"", "Área administrativa\nRH")
            val demandas = RepositorioDemandas(banco.demandas())
            val id = demandas.cadastrar("Férias", LocalDate.of(2026, 12, 10), "Linha 1\nLinha 2", SituacaoDemanda.EM_ANDAMENTO, pessoa, PrioridadeDemanda.ALTA)
            demandas.cadastrar("Geral", LocalDate.now())
            val antes = banco.demandas().listarParaBackup()
            ExportadorBackup(banco, contexto.contentResolver).exportar(Uri.fromFile(arquivo))
            val json = JSONObject(arquivo.readText())
            assertEquals(1, json.getInt("versaoFormato"))
            assertEquals(4, json.getInt("versaoBanco"))
            assertEquals("br.com.gestrh.mobile", json.getString("aplicativo"))
            val pessoaJson = json.getJSONArray("funcionarios").getJSONObject(0)
            assertEquals(pessoa, pessoaJson.getLong("id"))
            assertEquals("João \"Teste\"", pessoaJson.getString("nome"))
            val lista = json.getJSONArray("demandas")
            assertEquals(2, lista.length())
            val atividade = lista.getJSONObject(0)
            assertEquals(id, atividade.getLong("id"))
            assertEquals(pessoa, atividade.getLong("funcionarioId"))
            assertEquals("2026-12-10", atividade.getString("prazo"))
            assertEquals("ALTA", atividade.getString("prioridade"))
            assertEquals("EM_ANDAMENTO", atividade.getString("situacao"))
            assertEquals("Linha 1\nLinha 2", atividade.getString("observacao"))
            assertTrue(lista.getJSONObject(1).isNull("funcionarioId"))
            assertEquals(antes, banco.demandas().listarParaBackup())
        } finally { banco.close(); arquivo.delete() }
    }
    @Test fun exportaBancoVazioERecusaDestinoInvalido() = runBlocking {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val banco = Room.inMemoryDatabaseBuilder(contexto, BancoDeDados::class.java).build()
        try {
            val exportador = ExportadorBackup(banco, contexto.contentResolver)
            val json = JSONObject(exportador.criarConteudo())
            assertEquals(0, json.getJSONArray("demandas").length())
            assertEquals(0, json.getJSONArray("funcionarios").length())
            try { exportador.exportar(Uri.parse("content://provedor.inexistente/backup")); fail("Deveria falhar") }
            catch (_: java.io.FileNotFoundException) { }
        } finally { banco.close() }
    }
}
