package br.com.gestrh.mobile.apresentacao.componentes

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.lembretes.Lembretes

@Composable
fun ConfiguracaoLembretes() {
    val rotulo = stringResource(R.string.ativar_lembretes)
    val contexto = LocalContext.current
    var ativo by remember { mutableStateOf(Lembretes.ativo(contexto)) }
    var permitido by remember { mutableStateOf(Lembretes.permitido(contexto)) }
    var negado by remember { mutableStateOf(false) }
    val ciclo = LocalLifecycleOwner.current
    DisposableEffect(ciclo, contexto) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) permitido = Lembretes.permitido(contexto)
        }
        ciclo.lifecycle.addObserver(observador)
        onDispose { ciclo.lifecycle.removeObserver(observador) }
    }
    val permissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { aceita ->
        permitido = Lembretes.permitido(contexto)
        negado = !aceita
        if (aceita) { Lembretes.definirAtivo(contexto, true); ativo = true }
    }
    SecaoFormulario(stringResource(R.string.lembretes_prazos)) {
        Text(stringResource(R.string.lembretes_explicacao))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.ativar_lembretes), Modifier.weight(1f).padding(top = 12.dp))
            Switch(modifier = Modifier.semantics { contentDescription = rotulo }, checked = ativo, onCheckedChange = { novo ->
                if (novo && Build.VERSION.SDK_INT >= 33 && !permitido) permissao.launch(Manifest.permission.POST_NOTIFICATIONS)
                else { Lembretes.definirAtivo(contexto, novo); ativo = novo }
            })
        }
        if ((!permitido && ativo) || negado) Text(stringResource(R.string.lembretes_bloqueados))
        if (!permitido || negado) TextButton(onClick = {
            contexto.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName))
        }) { Text(stringResource(R.string.abrir_permissoes)) }
    }
}
