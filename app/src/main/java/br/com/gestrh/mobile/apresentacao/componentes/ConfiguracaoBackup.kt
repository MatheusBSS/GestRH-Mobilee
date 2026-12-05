package br.com.gestrh.mobile.apresentacao.componentes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.backup.*
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ConfiguracaoBackup() {
    val contexto = LocalContext.current.applicationContext
    val backup: BackupViewModel = viewModel { BackupViewModel(ExportadorBackup(BancoDeDados.obter(contexto), contexto.contentResolver)) }
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val destino = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) backup.exportar(uri)
    }
    SecaoFormulario(stringResource(R.string.backup_titulo)) {
        Text(stringResource(R.string.backup_descricao))
        Button(onClick = { backup.limpar(); confirmar = true }, enabled = !backup.exportando) {
            Text(stringResource(if (backup.exportando) R.string.backup_exportando else R.string.backup_exportar))
        }
        backup.resultado?.let { sucesso ->
            MensagemFormulario(stringResource(if (sucesso) R.string.backup_sucesso else R.string.backup_erro), erro = !sucesso)
        }
    }
    if (confirmar) AlertDialog(onDismissRequest = { confirmar = false },
        title = { Text(stringResource(R.string.backup_titulo)) },
        text = { Text(stringResource(R.string.backup_cuidado)) },
        confirmButton = { TextButton(onClick = {
            confirmar = false
            destino.launch("GestRH-backup-${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"))}.json")
        }) { Text(stringResource(R.string.backup_local)) } },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text(stringResource(R.string.cancelar_cadastro)) } })
}
