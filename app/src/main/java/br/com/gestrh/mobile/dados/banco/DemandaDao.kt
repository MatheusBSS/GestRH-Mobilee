package br.com.gestrh.mobile.dados.banco

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import br.com.gestrh.mobile.dados.modelos.Demanda
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DemandaDao {
    @Query("DELETE FROM demandas")
    suspend fun excluirTodos()

    @Query("SELECT * FROM demandas ORDER BY id")
    suspend fun listarParaBackup(): List<Demanda>

    @Query("DELETE FROM demandas WHERE id = :id")
    suspend fun excluir(id: Long): Int

    @Insert
    suspend fun inserir(demanda: Demanda): Long

    @Query("UPDATE demandas SET titulo = :titulo, prazo = :prazo, observacao = :observacao, situacao = COALESCE(:situacao, situacao), prioridade = COALESCE(:prioridade, prioridade), funcionarioId = CASE WHEN :atualizarVinculo THEN :funcionarioId ELSE funcionarioId END WHERE id = :id")
    suspend fun editar(id: Long, titulo: String, prazo: LocalDate, observacao: String, situacao: String?, funcionarioId: Long?, atualizarVinculo: Boolean, prioridade: String? = null): Int

    @Query("SELECT * FROM demandas ORDER BY prazo ASC, id ASC")
    fun observarTodas(): Flow<List<Demanda>>

    @Query("SELECT * FROM demandas WHERE id = :id")
    suspend fun buscarPorId(id: Long): Demanda?
}
