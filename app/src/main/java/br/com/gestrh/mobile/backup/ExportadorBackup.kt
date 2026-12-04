package br.com.gestrh.mobile.backup

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.*
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class ExportadorBackup(private val banco: BancoDeDados, private val arquivos: ContentResolver) {
    suspend fun criarConteudo(): String = banco.withTransaction {
        serializarBackup(banco.demandas().listarParaBackup(), banco.funcionarios().listarParaBackup())
    }

    suspend fun exportar(destino: Uri) = withContext(Dispatchers.IO) {
        val conteudo = criarConteudo()
        val saida = checkNotNull(arquivos.openOutputStream(destino, "wt")) { "Destino indisponível" }
        saida.bufferedWriter(Charsets.UTF_8).use { it.write(conteudo) }
    }
}

fun serializarBackup(demandas: List<Demanda>, funcionarios: List<Funcionario>, criadoEm: Instant = Instant.now()): String {
    val pessoas = JSONArray()
    funcionarios.forEach { pessoas.put(JSONObject().put("id", it.id).put("nome", it.nome).put("observacao", it.observacao)) }
    val atividades = JSONArray()
    demandas.forEach {
        atividades.put(JSONObject().put("id", it.id).put("titulo", it.titulo)
            .put("prazo", it.prazo.toString()).put("observacao", it.observacao)
            .put("situacao", it.situacao.name).put("prioridade", it.prioridade.name)
            .put("funcionarioId", it.funcionarioId ?: JSONObject.NULL))
    }
    return JSONObject().put("aplicativo", "br.com.gestrh.mobile").put("versaoFormato", 1)
        .put("versaoBanco", 4).put("criadoEm", criadoEm.toString())
        .put("funcionarios", pessoas).put("demandas", atividades).toString(2)
}
