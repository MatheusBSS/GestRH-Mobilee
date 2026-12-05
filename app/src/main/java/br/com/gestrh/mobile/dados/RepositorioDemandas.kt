package br.com.gestrh.mobile.dados

import br.com.gestrh.mobile.dados.banco.DemandaDao
import br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda
import br.com.gestrh.mobile.dados.modelos.Demanda
import br.com.gestrh.mobile.dados.modelos.SituacaoDemanda
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class RepositorioDemandas(private val consultas: DemandaDao) {
    suspend fun excluir(id: Long) {
        check(consultas.excluir(id) == 1) { "O registro não está mais disponível." }
    }

    fun observarDemandas(): Flow<List<Demanda>> = consultas.observarTodas()

    suspend fun buscarDemanda(id: Long): Demanda? = consultas.buscarPorId(id)

    suspend fun editar(
        id: Long,
        titulo: String,
        prazo: LocalDate,
        observacao: String,
        situacao: SituacaoDemanda? = null,
        funcionarioId: Long? = null,
        atualizarVinculo: Boolean = false,
        prioridade: PrioridadeDemanda? = null
    ) {
        require(titulo.isNotBlank()) { "Informe o título da demanda." }
        check(consultas.editar(id, titulo.trim(), prazo, observacao.trim(), situacao?.name, funcionarioId, atualizarVinculo, prioridade?.name) == 1) {
            "A demanda não está mais disponível."
        }
    }

    suspend fun cadastrar(
        titulo: String,
        prazo: LocalDate,
        observacao: String = "",
        situacao: SituacaoDemanda = SituacaoDemanda.PENDENTE,
        funcionarioId: Long? = null,
        prioridade: PrioridadeDemanda = PrioridadeDemanda.MEDIA
    ): Long {
        val tituloAjustado = titulo.trim()
        require(tituloAjustado.isNotEmpty()) { "Informe o título da demanda." }
        return consultas.inserir(
            Demanda(
                titulo = tituloAjustado,
                prazo = prazo,
                observacao = observacao.trim(),
                situacao = situacao,
                funcionarioId = funcionarioId,
                prioridade = prioridade
            )
        )
    }
}
