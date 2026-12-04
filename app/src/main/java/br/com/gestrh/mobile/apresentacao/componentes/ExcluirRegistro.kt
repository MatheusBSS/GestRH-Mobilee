package br.com.gestrh.mobile.apresentacao.componentes

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import br.com.gestrh.mobile.R

@Composable
fun ExcluirRegistro(nome: String, funcionario: Boolean, executando: Boolean, erro: Boolean,
    aoConfirmar: () -> Unit, aoLimpar: () -> Unit) {
    var aberto by rememberSaveable(nome) { mutableStateOf(false) }
    BackHandler(enabled = executando) { }
    TextButton(onClick = { aoLimpar(); aberto = true }, enabled = !executando,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
        Text(stringResource(if (funcionario) R.string.excluir_funcionario else R.string.excluir_demanda))
    }
    if (aberto) AlertDialog(
        onDismissRequest = { if (!executando) aberto = false },
        title = { Text(stringResource(R.string.confirmar_exclusao)) },
        text = {
            androidx.compose.foundation.layout.Column {
                Text(stringResource(if (funcionario) R.string.aviso_excluir_funcionario else R.string.aviso_excluir_demanda, nome))
                if (erro) Text(stringResource(R.string.erro_exclusao), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = { TextButton(onClick = aoConfirmar, enabled = !executando) {
            Text(stringResource(if (executando) R.string.excluindo else R.string.excluir_confirmar))
        } },
        dismissButton = { TextButton(onClick = { aberto = false }, enabled = !executando) {
            Text(stringResource(R.string.cancelar_cadastro))
        } }
    )
}
