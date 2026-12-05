package br.com.gestrh.mobile.dados.banco

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import br.com.gestrh.mobile.dados.modelos.Funcionario
import kotlinx.coroutines.flow.Flow

@Dao
interface FuncionarioDao {
    @Query("DELETE FROM funcionarios")
    suspend fun excluirTodos()

    @Query("SELECT * FROM funcionarios ORDER BY id")
    suspend fun listarParaBackup(): List<Funcionario>

    @Query("DELETE FROM funcionarios WHERE id = :id")
    suspend fun excluir(id: Long): Int

    @Insert
    suspend fun inserir(funcionario: Funcionario): Long

    @Query("SELECT * FROM funcionarios ORDER BY nome COLLATE NOCASE ASC, id ASC")
    fun observarTodos(): Flow<List<Funcionario>>
}
