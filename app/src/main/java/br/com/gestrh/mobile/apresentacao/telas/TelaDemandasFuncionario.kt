package br.com.gestrh.mobile.apresentacao.telas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.apresentacao.componentes.*
import br.com.gestrh.mobile.apresentacao.listagem.EstadoListaDemandas
import br.com.gestrh.mobile.apresentacao.funcionarios.EstadoFuncionarios
import java.time.LocalDate

@Composable
fun TelaDemandasFuncionario(id: Long, funcionarios: EstadoFuncionarios, estado: EstadoListaDemandas,
    hoje: LocalDate, aoAbrir: (Long) -> Unit, aoVoltar: () -> Unit, aoRecarregar: () -> Unit, exclusao: @Composable (String) -> Unit = {}) {
    val funcionario = funcionarios.funcionarios.firstOrNull { it.id == id }
    val demandas = estado.demandas.filter { it.funcionarioId == id }.sortedWith(compareBy({ it.prazo }, { it.id }))
    BackHandler(onBack = aoVoltar)
    Scaffold { espaco ->
        LazyColumn(Modifier.fillMaxSize().padding(espaco).testTag("demandas_funcionario"),
            contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                CabecalhoTela(funcionario?.nome ?: stringResource(R.string.funcionarios),
                    stringResource(R.string.demandas_funcionario))
                TextButton(onClick = aoVoltar) { Text(stringResource(R.string.voltar_funcionarios)) }
                if (funcionario != null && !funcionarios.falhou && !funcionarios.carregando) exclusao(funcionario.nome)
            }
            when {
                estado.carregando || funcionarios.carregando -> item { CircularProgressIndicator() }
                estado.falhou || funcionarios.falhou -> item {
                    MensagemFormulario(stringResource(R.string.falha_consulta), erro = true)
                    BotaoPrincipal(stringResource(R.string.tentar_novamente), aoRecarregar)
                }
                funcionario == null -> item { MensagemFormulario(stringResource(R.string.funcionario_indisponivel)) }
                demandas.isEmpty() -> item { MensagemFormulario(stringResource(R.string.sem_demandas_funcionario)) }
                else -> {
                    item { Text(stringResource(R.string.resultados_demandas, demandas.size)) }
                    items(demandas, key = { it.id }) { demanda ->
                        CartaoDemanda(demanda, hoje, funcionario.nome, aoEditar = { aoAbrir(demanda.id) })
                    }
                }
            }
        }
    }
}
