package br.com.gestrh.mobile.apresentacao.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.apresentacao.componentes.CabecalhoTela

@Composable
fun TelaConfiguracoes() {
    Scaffold { espaco ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(espaco),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { CabecalhoTela(stringResource(R.string.nav_configuracoes),
                stringResource(R.string.configuracoes_descricao)) }
            item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.dados_no_aparelho), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.armazenamento_local_descricao))
                        Text(stringResource(R.string.cuidado_desinstalacao), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { br.com.gestrh.mobile.apresentacao.componentes.ConfiguracaoLembretes() }
            item { br.com.gestrh.mobile.apresentacao.componentes.ConfiguracaoBackup() }
            item {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.home_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
