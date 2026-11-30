package br.com.gestrh.mobile.apresentacao.navegacao

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import br.com.gestrh.mobile.R

enum class SecaoPrincipal(val titulo: Int, val icone: ImageVector) {
    INICIO(R.string.nav_inicio, Icons.Default.Home),
    DEMANDAS(R.string.demands_title, Icons.Default.List),
    FUNCIONARIOS(R.string.funcionarios, Icons.Default.Person),
    CONFIGURACOES(R.string.nav_configuracoes, Icons.Default.Settings)
}

@Composable
fun NavegacaoPrincipal(
    secao: SecaoPrincipal,
    aoSelecionar: (SecaoPrincipal) -> Unit,
    conteudo: @Composable () -> Unit
) {
    val foco = LocalFocusManager.current
    val teclado = LocalSoftwareKeyboardController.current
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                SecaoPrincipal.entries.forEach { destino ->
                    NavigationBarItem(
                        selected = secao == destino,
                        onClick = {
                            foco.clearFocus()
                            teclado?.hide()
                            aoSelecionar(destino)
                        },
                        icon = { Icon(destino.icone, contentDescription = null) },
                        label = { Text(stringResource(destino.titulo)) },
                        modifier = Modifier.testTag("navegacao_${destino.name}")
                    )
                }
            }
        }
    ) { espaco ->
        Box(Modifier.padding(espaco).consumeWindowInsets(espaco)) { conteudo() }
    }
}
