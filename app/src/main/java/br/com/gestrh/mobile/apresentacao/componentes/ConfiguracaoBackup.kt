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
fun ConfiguracaoBackup(modelo: BackupViewModel? = null) {
    val contexto = LocalContext.current.applicationContext
    val backup: BackupViewModel = modelo ?: viewModel { BackupViewModel(ExportadorBackup(BancoDeDados.obter(contexto), contexto.contentResolver), RestauradorBackup(BancoDeDados.obter(contexto), contexto.contentResolver)) }
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val destino = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) backup.exportar(uri)
    }
    val origem = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) backup.selecionar(uri)
    }
    LaunchedEffect(backup.restaurado) {
        if (backup.restaurado == true) br.com.gestrh.mobile.lembretes.Lembretes.limparAviso(contexto)
    }
    SecaoFormulario(stringResource(R.string.backup_titulo)) {
        Text(stringResource(R.string.backup_descricao))
        Button(onClick = { backup.limpar(); confirmar = true }, enabled = !backup.exportando && !backup.ocupado && backup.previa == null) {
            Text(stringResource(if (backup.exportando) R.string.backup_exportando else R.string.backup_exportar))
        }
        OutlinedButton(onClick = { backup.limpar(); origem.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
            enabled = !backup.exportando && !backup.ocupado && backup.previa == null) {
            Text(stringResource(if (backup.ocupado) R.string.backup_processando else R.string.backup_restaurar))
        }
        backup.restaurado?.let { sucesso ->
            MensagemFormulario(stringResource(if (sucesso) R.string.restauracao_sucesso else R.string.restauracao_erro), erro = !sucesso)
        }
        backup.resultado?.let { sucesso ->
            MensagemFormulario(stringResource(if (sucesso) R.string.backup_sucesso else R.string.backup_erro), erro = !sucesso)
        }
    }
    backup.previa?.let { previa ->
        AlertDialog(onDismissRequest = backup::cancelarRestauracao,
            title = { Text(stringResource(R.string.backup_restaurar)) },
            text = { Text(stringResource(R.string.restauracao_aviso, previa.funcionarios.size, previa.demandas.size,
                previa.criadoEm.atZone(java.time.ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))) },
            confirmButton = { TextButton(onClick = backup::restaurar, enabled = !backup.ocupado) {
                Text(stringResource(if (backup.ocupado) R.string.backup_processando else R.string.restauracao_confirmar))
            } },
            dismissButton = { TextButton(onClick = backup::cancelarRestauracao, enabled = !backup.ocupado) {
                Text(stringResource(R.string.cancelar_cadastro))
            } })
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
