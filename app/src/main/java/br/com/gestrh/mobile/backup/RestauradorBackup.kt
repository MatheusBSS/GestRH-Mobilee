package br.com.gestrh.mobile.backup

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.*
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

internal const val LIMITE_BACKUP = 10 * 1024 * 1024

data class ConteudoBackup(val criadoEm: Instant, val funcionarios: List<Funcionario>, val demandas: List<Demanda>)

class RestauradorBackup(private val banco: BancoDeDados, private val arquivos: ContentResolver) {
    suspend fun ler(origem: Uri): ConteudoBackup = withContext(Dispatchers.IO) {
        val bytes = checkNotNull(arquivos.openInputStream(origem)).use { entrada ->
            val saida = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val quantidade = entrada.read(buffer)
                if (quantidade < 0) break
                require(saida.size() + quantidade <= LIMITE_BACKUP)
                saida.write(buffer, 0, quantidade)
            }
            saida.toByteArray()
        }
        val texto = Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        interpretarBackup(texto)
    }

    suspend fun restaurar(conteudo: ConteudoBackup) = withContext(Dispatchers.IO) {
        validarRegistros(conteudo)
        banco.withTransaction {
            banco.demandas().excluirTodos()
            banco.funcionarios().excluirTodos()
            conteudo.funcionarios.forEach { banco.funcionarios().inserir(it) }
            conteudo.demandas.forEach { banco.demandas().inserir(it) }
        }
    }
}

fun interpretarBackup(texto: String): ConteudoBackup {
    require(texto.toByteArray(Charsets.UTF_8).size <= LIMITE_BACKUP)
    val leitor = JSONTokener(texto)
    val json = leitor.nextValue() as? JSONObject ?: error("Formato inválido")
    require(leitor.nextClean() == '\u0000')
    require(json.texto("aplicativo") == "br.com.gestrh.mobile")
    require(json.inteiro("versaoFormato") == 1L && json.inteiro("versaoBanco") == 4L)
    val funcionarios = json.getJSONArray("funcionarios").objetos().map {
        Funcionario(id = it.inteiro("id"), nome = it.texto("nome"), observacao = it.texto("observacao"))
    }
    val demandas = json.getJSONArray("demandas").objetos().map {
        Demanda(id = it.inteiro("id"), titulo = it.texto("titulo"), prazo = LocalDate.parse(it.texto("prazo")),
            observacao = it.texto("observacao"), situacao = SituacaoDemanda.valueOf(it.texto("situacao")),
            prioridade = PrioridadeDemanda.valueOf(it.texto("prioridade")),
            funcionarioId = if (it.get("funcionarioId") == JSONObject.NULL) null else it.inteiro("funcionarioId"))
    }
    return ConteudoBackup(Instant.parse(json.texto("criadoEm")), funcionarios, demandas).also(::validarRegistros)
}

private fun JSONObject.texto(chave: String) = get(chave) as? String ?: error("Texto inválido")
private fun JSONObject.inteiro(chave: String): Long {
    val valor = get(chave)
    require(valor is Int || valor is Long)
    return (valor as Number).toLong()
}
private fun JSONArray.objetos(): List<JSONObject> {
    require(length() <= 50000)
    return (0 until length()).map { getJSONObject(it) }
}
private fun validarRegistros(conteudo: ConteudoBackup) {
    require(conteudo.criadoEm >= Instant.parse("0001-01-02T00:00:00Z") && conteudo.criadoEm <= Instant.parse("9999-12-30T00:00:00Z"))
    val pessoas = conteudo.funcionarios
    val demandas = conteudo.demandas
    require(pessoas.size <= 50000 && demandas.size <= 50000)
    require(pessoas.all { it.id in 1 until Long.MAX_VALUE && it.nome.isNotBlank() })
    require(demandas.all { it.id in 1 until Long.MAX_VALUE && it.titulo.isNotBlank() && it.prazo.year in 1..9999 })
    val ids = pessoas.map { it.id }.toSet()
    require(ids.size == pessoas.size && demandas.map { it.id }.toSet().size == demandas.size)
    require(demandas.all { it.funcionarioId == null || it.funcionarioId in ids })
}
