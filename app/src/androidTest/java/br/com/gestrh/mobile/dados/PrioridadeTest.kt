package br.com.gestrh.mobile.dados

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PrioridadeTest {
    @Test
    fun migraVersaoTresEPreservaPrioridadeEVinculoAposReabrir() = runBlocking {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val nome = "prioridade-${UUID.randomUUID()}.db"
        val arquivo = contexto.getDatabasePath(nome)
        arquivo.parentFile?.mkdirs()
        try {
            SQLiteDatabase.openOrCreateDatabase(arquivo, null).use { db ->
                db.execSQL("CREATE TABLE funcionarios (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nome TEXT NOT NULL, observacao TEXT NOT NULL)")
                db.execSQL("CREATE TABLE demandas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, titulo TEXT NOT NULL, prazo INTEGER NOT NULL, observacao TEXT NOT NULL, situacao TEXT NOT NULL, funcionarioId INTEGER REFERENCES funcionarios(id) ON DELETE SET NULL)")
                db.execSQL("CREATE INDEX index_demandas_funcionarioId ON demandas(funcionarioId)")
                db.execSQL("INSERT INTO funcionarios VALUES (4, 'Ana', 'Exemplo')")
                db.execSQL("INSERT INTO demandas VALUES (7, 'Folha', 20750, 'Texto completo', 'PENDENTE', 4)")
                db.version = 3
            }
            val banco = Room.databaseBuilder(contexto, BancoDeDados::class.java, nome)
                .addMigrations(BancoDeDados.MIGRACAO_3_4).build()
            try {
                val repo = RepositorioDemandas(banco.demandas())
                val demanda = requireNotNull(repo.buscarDemanda(7))
                assertEquals(PrioridadeDemanda.MEDIA, demanda.prioridade)
                assertEquals(4L, demanda.funcionarioId)
                assertEquals("Texto completo", demanda.observacao)
                repo.editar(7, demanda.titulo, demanda.prazo, demanda.observacao, prioridade = PrioridadeDemanda.ALTA)
                repo.editar(7, "Folha revisada", demanda.prazo, demanda.observacao)
            } finally { banco.close() }
            val reaberto = Room.databaseBuilder(contexto, BancoDeDados::class.java, nome).build()
            try {
                val demanda = requireNotNull(RepositorioDemandas(reaberto.demandas()).buscarDemanda(7))
                assertEquals(PrioridadeDemanda.ALTA, demanda.prioridade)
                assertEquals(4L, demanda.funcionarioId)
                assertEquals("Folha revisada", demanda.titulo)
            } finally { reaberto.close() }
        } finally { contexto.deleteDatabase(nome) }
    }
}
