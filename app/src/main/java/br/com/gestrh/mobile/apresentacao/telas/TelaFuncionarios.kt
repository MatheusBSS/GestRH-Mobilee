package br.com.gestrh.mobile.apresentacao.telas

import br.com.gestrh.mobile.apresentacao.componentes.CabecalhoTela
import br.com.gestrh.mobile.apresentacao.componentes.BotaoPrincipal
import br.com.gestrh.mobile.apresentacao.componentes.MensagemFormulario
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.apresentacao.funcionarios.EstadoFuncionarios

@Composable
fun TelaFuncionarios(
    estado: EstadoFuncionarios,
    aoNovoFuncionario: () -> Unit,
    aoTentarNovamente: () -> Unit,
    aoVoltar: () -> Unit,
    aoAbrirFuncionario: (Long) -> Unit = {}
) {
    BackHandler(onBack = aoVoltar)
    Scaffold { espacoDasBarras ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(espacoDasBarras),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CabecalhoTela(stringResource(R.string.funcionarios), stringResource(R.string.funcionarios_descricao))
                TextButton(onClick = aoVoltar) { Text(stringResource(R.string.voltar_inicio)) }
                BotaoPrincipal(stringResource(R.string.novo_funcionario), aoNovoFuncionario)
            }
            when {
                estado.carregando -> item {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.carregando_funcionarios))
                }
                estado.falhou -> item {
                    Text(stringResource(R.string.falha_consulta_funcionarios), color = MaterialTheme.colorScheme.error)
                    Button(onClick = aoTentarNovamente) { Text(stringResource(R.string.tentar_novamente)) }
                }
                estado.funcionarios.isEmpty() -> item {
                    MensagemFormulario(stringResource(R.string.nenhum_funcionario))
                    Text(stringResource(R.string.convite_funcionarios), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> items(estado.funcionarios, key = { it.id }) { funcionario ->
                    OutlinedCard(onClick = { aoAbrirFuncionario(funcionario.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                    androidx.compose.foundation.layout.Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        Text(funcionario.nome.trim().take(1).uppercase(), style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                                Text(funcionario.nome, style = MaterialTheme.typography.titleMedium)
                            }
                            if (funcionario.observacao.isNotBlank()) Text(funcionario.observacao)
                        }
                    }
                }
            }
        }
    }
}
