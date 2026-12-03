package br.com.gestrh.mobile.apresentacao.telas

import br.com.gestrh.mobile.apresentacao.componentes.CabecalhoTela
import br.com.gestrh.mobile.apresentacao.componentes.BotaoPrincipal
import br.com.gestrh.mobile.apresentacao.funcionarios.EstadoFuncionarios
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.testTag
import br.com.gestrh.mobile.apresentacao.listagem.FiltroDemandas
import br.com.gestrh.mobile.apresentacao.listagem.ResumoDemandas
import br.com.gestrh.mobile.apresentacao.listagem.organizarDemandas
import br.com.gestrh.mobile.apresentacao.listagem.resumirDemandas
import br.com.gestrh.mobile.apresentacao.listagem.estaVencida
import java.time.LocalDate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.apresentacao.listagem.EstadoListaDemandas
import br.com.gestrh.mobile.apresentacao.tema.TemaGestRH
import br.com.gestrh.mobile.dados.modelos.Demanda
import br.com.gestrh.mobile.dados.modelos.SituacaoDemanda
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaInicial(
    modifier: Modifier = Modifier,
    estado: EstadoListaDemandas = EstadoListaDemandas(carregando = false),
    aoNovaDemanda: () -> Unit = {},
    aoTentarNovamente: () -> Unit = {},
    aoEditarDemanda: (Long) -> Unit = {},
    aoFuncionarios: () -> Unit = {},
    funcionarios: EstadoFuncionarios = EstadoFuncionarios(carregando = false),
    busca: String = "",
    filtro: FiltroDemandas = FiltroDemandas.TODAS,
    hoje: LocalDate = LocalDate.now(),
    aoBuscar: (String) -> Unit = {},
    aoFiltrar: (FiltroDemandas) -> Unit = {},
    exibirResumo: Boolean = true,
    exibirAtalhoFuncionarios: Boolean = true
) {
    val foco = LocalFocusManager.current
    val visiveis = remember(estado.demandas, filtro, busca, hoje) {
        organizarDemandas(estado.demandas, filtro, busca, hoje)
    }
    val resumo = remember(estado.demandas, hoje) { resumirDemandas(estado.demandas, hoje) }
    Scaffold(modifier = modifier) { espacoDasBarras ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(espacoDasBarras).testTag("lista_demandas"),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CabecalhoTela(
                    stringResource(if (exibirResumo) R.string.app_name else R.string.demands_title),
                    stringResource(if (exibirResumo) R.string.home_subtitle else R.string.lista_demandas_descricao)
                )
            }
            item {
                BotaoPrincipal(stringResource(R.string.nova_demanda), aoNovaDemanda)
            }
            if (exibirAtalhoFuncionarios) item {
                androidx.compose.material3.OutlinedButton(onClick = aoFuncionarios, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.funcionarios))
                }
            }
            if (!estado.carregando && !estado.falhou) {
                if (exibirResumo) {
                    item { ResumoInicial(resumo, aoFiltrar) }
                    item {
                        val proximoPrazo = estado.demandas
                            .filter { it.situacao != SituacaoDemanda.CONCLUIDA && !it.prazo.isBefore(hoje) }
                            .minOfOrNull { it.prazo }
                        Surface(color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(stringResource(R.string.proximo_prazo), style = MaterialTheme.typography.titleMedium)
                                Text(proximoPrazo?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                    ?: stringResource(R.string.sem_proximos_prazos),
                                    style = MaterialTheme.typography.titleLarge)
                                Text(stringResource(R.string.prazos_descricao),
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = busca, onValueChange = aoBuscar,
                        label = { Text(stringResource(R.string.buscar_demandas)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("busca_demandas"),
                        shape = MaterialTheme.shapes.medium,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
                        trailingIcon = if (busca.isNotEmpty()) {
                            { TextButton(onClick = { aoBuscar("") }) { Text(stringResource(R.string.limpar_busca)) } }
                        } else null
                    )
                }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FiltroDemandas.entries.forEach { opcao ->
                            FilterChip(
                                selected = filtro == opcao,
                                onClick = { aoFiltrar(opcao); foco.clearFocus() },
                                label = { Text(stringResource(rotuloFiltro(opcao))) },
                                modifier = Modifier.testTag("filtro_${opcao.name}")
                            )
                        }
                    }
                    Text(stringResource(R.string.ordem_demandas), style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Text(stringResource(R.string.resultados_demandas, visiveis.size), style = MaterialTheme.typography.titleLarge)
            }
            when {
                estado.carregando -> item {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.carregando_demandas))
                }
                estado.falhou -> item {
                    Text(stringResource(R.string.falha_consulta), color = MaterialTheme.colorScheme.error)
                    Button(onClick = aoTentarNovamente) {
                        Text(stringResource(R.string.tentar_novamente))
                    }
                }
                estado.demandas.isEmpty() -> item {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.empty_description))
                        }
                    }
                }
                visiveis.isEmpty() -> item {
                    Text(stringResource(R.string.nenhum_resultado), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.rever_busca_filtros))
                    TextButton(onClick = { aoBuscar(""); aoFiltrar(FiltroDemandas.TODAS); foco.clearFocus() }) {
                        Text(stringResource(R.string.limpar_busca_filtros))
                    }
                }
                else -> items(visiveis, key = { it.id }) { demanda ->
                    CartaoDemanda(demanda, hoje = hoje, nomeFuncionario = funcionarios.funcionarios.firstOrNull { it.id == demanda.funcionarioId }?.nome, aoEditar = { aoEditarDemanda(demanda.id) })
                }
            }
        }
    }
}

@Composable
internal fun CartaoDemanda(demanda: Demanda, hoje: LocalDate, nomeFuncionario: String?, aoEditar: () -> Unit) {
    val situacao = when (demanda.situacao) {
        SituacaoDemanda.PENDENTE -> R.string.situacao_pendente
        SituacaoDemanda.EM_ANDAMENTO -> R.string.situacao_em_andamento
        SituacaoDemanda.CONCLUIDA -> R.string.situacao_concluida
    }
    OutlinedCard(colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface), onClick = aoEditar, modifier = Modifier.fillMaxWidth().testTag("demanda_${demanda.id}")) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(demanda.titulo, style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.prioridade_valor, stringResource(rotuloPrioridade(demanda.prioridade))),
                            color = if (demanda.prioridade == br.com.gestrh.mobile.dados.modelos.PrioridadeDemanda.ALTA) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            if (demanda.estaVencida(hoje)) {
                Text(stringResource(R.string.demanda_vencida), color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge)
            }
            Text(stringResource(R.string.prazo_selecionado,
                demanda.prazo.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
            Surface(
                color = if (demanda.situacao == SituacaoDemanda.CONCLUIDA)
                    MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(stringResource(R.string.situacao_lista, stringResource(situacao)),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge)
            }
            if (demanda.funcionarioId != null) {
                Text(stringResource(R.string.funcionario_lista,
                    nomeFuncionario ?: stringResource(R.string.funcionario_indisponivel)))
            }
            if (demanda.observacao.isNotBlank()) {
                Text(demanda.observacao, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Preview(showBackground = true, locale = "pt-rBR")
@Composable
private fun PreviaTelaInicial() {
    TemaGestRH { TelaInicial() }
}


private fun rotuloFiltro(filtro: FiltroDemandas): Int = when (filtro) {
    FiltroDemandas.TODAS -> R.string.filtro_todas
    FiltroDemandas.PENDENTES -> R.string.filtro_pendentes
    FiltroDemandas.EM_ANDAMENTO -> R.string.situacao_em_andamento
    FiltroDemandas.CONCLUIDAS -> R.string.filtro_concluidas
    FiltroDemandas.VENCIDAS -> R.string.filtro_vencidas
}

@Composable
private fun ResumoInicial(resumo: ResumoDemandas, aoFiltrar: (FiltroDemandas) -> Unit) {
    Column(Modifier.fillMaxWidth().testTag("resumo_demandas"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.resumo_demandas), style = MaterialTheme.typography.titleLarge)
        val indicadores = listOf(
            Triple(R.string.resumo_pendentes, resumo.pendentes, FiltroDemandas.PENDENTES),
            Triple(R.string.resumo_andamento, resumo.emAndamento, FiltroDemandas.EM_ANDAMENTO),
            Triple(R.string.resumo_concluidas, resumo.concluidas, FiltroDemandas.CONCLUIDAS),
            Triple(R.string.resumo_vencidas, resumo.vencidas, FiltroDemandas.VENCIDAS)
        )
        indicadores.chunked(2).forEach { linha ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { (rotulo, quantidade, filtro) ->
                    OutlinedCard(
                        onClick = { aoFiltrar(filtro) },
                        modifier = Modifier.weight(1f).heightIn(min = 84.dp).testTag("resumo_${filtro.name}"),
                        colors = CardDefaults.outlinedCardColors(containerColor =
                            if (filtro == FiltroDemandas.VENCIDAS && quantidade > 0)
                                MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface)
                    ) {
                        Text(stringResource(rotulo, quantidade), modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        Text(stringResource(R.string.explicacao_resumo), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
