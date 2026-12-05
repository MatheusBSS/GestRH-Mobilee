package br.com.gestrh.mobile.dados

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.gestrh.mobile.backup.*
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.*
import java.io.File
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.*
import org.junit.Assert.*

class RestauracaoBackupTest {
    private val contexto = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var banco: BancoDeDados
    private lateinit var restaurador: RestauradorBackup
    private lateinit var arquivo: File
    @Before fun preparar() {
        banco = Room.inMemoryDatabaseBuilder(contexto, BancoDeDados::class.java).build()
        restaurador = RestauradorBackup(banco, contexto.contentResolver)
        arquivo = File(contexto.cacheDir, "restauracao-${UUID.randomUUID()}.json")
    }
    @After fun limpar() { banco.close(); arquivo.delete() }
    private fun exemplo(): String = serializarBackup(listOf(
        Demanda(30, "Férias", LocalDate.of(2026, 12, 12), "Conferir documentação", SituacaoDemanda.EM_ANDAMENTO, 20, PrioridadeDemanda.ALTA),
        Demanda(31, "Folha", LocalDate.of(2026, 12, 15))
    ), listOf(Funcionario(20, "João", "RH")))
    @Test fun restauraArquivoPreservandoIdsVinculosEPrioridades() = runBlocking {
        banco.demandas().inserir(Demanda(titulo = "Antiga", prazo = LocalDate.now()))
        arquivo.writeText(exemplo())
        val previa = restaurador.ler(Uri.fromFile(arquivo))
        assertEquals("Antiga", banco.demandas().listarParaBackup().single().titulo)
        restaurador.restaurar(previa)
        assertEquals(previa.demandas, banco.demandas().listarParaBackup())
        assertEquals(previa.funcionarios, banco.funcionarios().listarParaBackup())
        assertTrue(banco.demandas().inserir(Demanda(titulo = "Nova", prazo = LocalDate.now())) > 31)
    }
    @Test fun backupVazioSubstituiSomenteQuandoRestaurado() = runBlocking {
        banco.demandas().inserir(Demanda(titulo = "Manter", prazo = LocalDate.now()))
        val vazio = interpretarBackup(serializarBackup(emptyList(), emptyList()))
        assertEquals(1, banco.demandas().listarParaBackup().size)
        restaurador.restaurar(vazio)
        assertTrue(banco.demandas().listarParaBackup().isEmpty())
    }
    @Test fun rejeitaArquivosInvalidosSemAlterarRegistros() = runBlocking {
        banco.demandas().inserir(Demanda(titulo = "Manter", prazo = LocalDate.now()))
        val original = banco.demandas().listarParaBackup()
        val invalidos = mutableListOf("{", "[]", exemplo() + " lixo")
        fun alterar(acao: (JSONObject) -> Unit) { val json = JSONObject(exemplo()); acao(json); invalidos.add(json.toString()) }
        alterar { it.put("criadoEm", "+1000000000-12-31T23:59:59.999999999Z") }
        alterar { it.put("versaoFormato", 2) }
        alterar { it.put("versaoBanco", 999) }
        alterar { it.put("aplicativo", "outro") }
        alterar { it.getJSONArray("demandas").getJSONObject(0).put("funcionarioId", 999) }
        alterar { it.getJSONArray("demandas").getJSONObject(0).put("prioridade", "URGENTE") }
        alterar { it.getJSONArray("demandas").getJSONObject(0).put("situacao", "DESCONHECIDA") }
        alterar { it.getJSONArray("demandas").getJSONObject(0).put("prazo", "2026-02-30") }
        alterar { it.getJSONArray("demandas").getJSONObject(0).put("id", 1.5) }
        alterar { it.getJSONArray("demandas").getJSONObject(0).put("titulo", "  ") }
        alterar { it.getJSONArray("demandas").getJSONObject(1).put("id", 30) }
        alterar { it.getJSONArray("funcionarios").put(it.getJSONArray("funcionarios").getJSONObject(0)) }
        for (texto in invalidos) {
            arquivo.writeText(texto)
            try { restaurador.restaurar(restaurador.ler(Uri.fromFile(arquivo))); fail("Aceitou arquivo inválido") }
            catch (_: Exception) { }
            assertEquals(original, banco.demandas().listarParaBackup())
        }
    }
    @Test fun falhaDuranteGravacaoDesfazTodaATransacao() = runBlocking {
        banco.demandas().inserir(Demanda(titulo = "Preservada", prazo = LocalDate.now()))
        val antes = banco.demandas().listarParaBackup()
        banco.openHelper.writableDatabase.execSQL("CREATE TRIGGER falha_teste BEFORE INSERT ON demandas BEGIN SELECT RAISE(ABORT, 'falha simulada'); END")
        try { restaurador.restaurar(interpretarBackup(exemplo())); fail("Deveria falhar") }
        catch (_: Exception) { }
        assertEquals(antes, banco.demandas().listarParaBackup())
        assertTrue(banco.funcionarios().listarParaBackup().isEmpty())
    }
    @Test fun recusaArquivoGrandeUtf8InvalidoEOrigemInexistente() = runBlocking {
        arquivo.writeBytes(ByteArray(10 * 1024 * 1024 + 1) { 32 })
        try { restaurador.ler(Uri.fromFile(arquivo)); fail("Aceitou arquivo grande") } catch (_: Exception) { }
        arquivo.writeBytes(byteArrayOf(0xC3.toByte(), 0x28))
        try { restaurador.ler(Uri.fromFile(arquivo)); fail("Aceitou UTF-8 inválido") } catch (_: Exception) { }
        arquivo.delete()
        try { restaurador.ler(Uri.fromFile(arquivo)); fail("Aceitou origem ausente") } catch (_: Exception) { }
    }
    @Test fun registrosRestauradosContinuamDepoisDeReabrir() = runBlocking {
        val nome = "restaurado-${UUID.randomUUID()}.db"
        val persistente = Room.databaseBuilder(contexto, BancoDeDados::class.java, nome).build()
        val conteudo = interpretarBackup(exemplo())
        try { RestauradorBackup(persistente, contexto.contentResolver).restaurar(conteudo) } finally { persistente.close() }
        val reaberto = Room.databaseBuilder(contexto, BancoDeDados::class.java, nome).build()
        try {
            assertEquals(conteudo.demandas, reaberto.demandas().listarParaBackup())
            assertEquals(conteudo.funcionarios, reaberto.funcionarios().listarParaBackup())
        } finally { reaberto.close(); contexto.deleteDatabase(nome) }
    }
}
