package br.com.gestrh.mobile.apresentacao.telas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.apresentacao.componentes.*
import br.com.gestrh.mobile.apresentacao.listagem.estaVencida
import br.com.gestrh.mobile.dados.modelos.Demanda
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TelaDetalhesDemanda(demanda: Demanda?, nomeFuncionario: String?, carregando: Boolean,
    falhou: Boolean, hoje: LocalDate, aoEditar: () -> Unit, aoVoltar: () -> Unit,
    aoTentarNovamente: () -> Unit, exclusao: @Composable (String) -> Unit = {}) {
    BackHandler(onBack = aoVoltar)
    Scaffold { espaco ->
        Column(Modifier.fillMaxSize().padding(espaco).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CabecalhoTela(stringResource(R.string.detalhes_demanda), stringResource(R.string.detalhes_descricao))
            when {
                carregando -> CircularProgressIndicator()
                falhou -> {
                    MensagemFormulario(stringResource(R.string.falha_consulta), erro = true)
                    BotaoPrincipal(stringResource(R.string.tentar_novamente), aoTentarNovamente)
                }
                demanda == null -> MensagemFormulario(stringResource(R.string.falha_carregar_demanda), erro = true)
                else -> {
                    SecaoFormulario(demanda.titulo) {
                        Text(stringResource(R.string.prioridade_valor, stringResource(rotuloPrioridade(demanda.prioridade))),
                            color = if (demanda.prioridade == br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda.ALTA) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.prazo_selecionado, demanda.prazo.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                        Text(stringResource(R.string.situacao_lista, when (demanda.situacao.name) {
                            "CONCLUIDA" -> stringResource(R.string.situacao_concluida)
                            "EM_ANDAMENTO" -> stringResource(R.string.situacao_em_andamento)
                            else -> stringResource(R.string.situacao_pendente)
                        }))
                        if (demanda.estaVencida(hoje)) Text(stringResource(R.string.demanda_vencida), color = MaterialTheme.colorScheme.error)
                    }
                    SecaoFormulario(stringResource(R.string.funcionarios)) {
                        Text(if (demanda.funcionarioId == null) stringResource(R.string.sem_funcionario)
                            else nomeFuncionario ?: stringResource(R.string.funcionario_indisponivel))
                    }
                    SecaoFormulario(stringResource(R.string.observacoes)) {
                        Text(demanda.observacao.ifBlank { stringResource(R.string.sem_observacoes) })
                    }
                    BotaoPrincipal(stringResource(R.string.editar_demanda), aoEditar)
                    exclusao(demanda.titulo)
                }
            }
            TextButton(onClick = aoVoltar, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.voltar_lista)) }
        }
    }
}
