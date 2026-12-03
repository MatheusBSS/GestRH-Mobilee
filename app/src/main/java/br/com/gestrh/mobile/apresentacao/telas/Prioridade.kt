package br.com.gestrh.mobile.apresentacao.telas

import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda

fun rotuloPrioridade(prioridade: PrioridadeDemanda): Int = when (prioridade) {
    PrioridadeDemanda.BAIXA -> R.string.prioridade_baixa
    PrioridadeDemanda.MEDIA -> R.string.prioridade_media
    PrioridadeDemanda.ALTA -> R.string.prioridade_alta
}
