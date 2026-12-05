package br.com.gestrh.mobile.lembretes

import br.com.gestrh.mobile.dados.modelos.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PoliticaLembretesTest {
    private val hoje = LocalDate.of(2026, 12, 4)
    @Test fun incluiVencidasHojeEAmanha() {
        for (prazo in listOf(hoje.minusDays(30), hoje, hoje.plusDays(1)))
            assertTrue(precisaLembrete(listOf(Demanda(titulo = "Teste", prazo = prazo)), hoje))
    }
    @Test fun ignoraConcluidasFuturasEListaVazia() {
        assertFalse(precisaLembrete(emptyList(), hoje))
        assertFalse(precisaLembrete(listOf(Demanda(titulo = "Teste", prazo = hoje.plusDays(2))), hoje))
        assertFalse(precisaLembrete(listOf(Demanda(titulo = "Teste", prazo = hoje.minusDays(1), situacao = SituacaoDemanda.CONCLUIDA)), hoje))
    }
    @Test fun consideraPassagemDoDia() {
        val demanda = Demanda(titulo = "Teste", prazo = hoje.plusDays(2), situacao = SituacaoDemanda.EM_ANDAMENTO)
        assertFalse(precisaLembrete(listOf(demanda), hoje))
        assertTrue(precisaLembrete(listOf(demanda), hoje.plusDays(1)))
    }
}
