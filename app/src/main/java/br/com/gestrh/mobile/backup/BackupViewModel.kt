package br.com.gestrh.mobile.backup

import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class BackupViewModel(private val exportador: ExportadorBackup, private val restaurador: RestauradorBackup) : ViewModel() {
    var exportando by mutableStateOf(false)
        private set
    var resultado by mutableStateOf<Boolean?>(null)
        private set

    var ocupado by mutableStateOf(false)
        private set
    var previa by mutableStateOf<ConteudoBackup?>(null)
        private set
    var restaurado by mutableStateOf<Boolean?>(null)
        private set

    fun cancelarRestauracao() { if (!ocupado) previa = null }

    fun selecionar(origem: Uri) {
        if (ocupado || exportando) return
        ocupado = true
        previa = null
        restaurado = null
        resultado = null
        viewModelScope.launch {
            try { previa = restaurador.ler(origem) }
            catch (cancelamento: CancellationException) { throw cancelamento }
            catch (_: Exception) { restaurado = false }
            finally { ocupado = false }
        }
    }

    fun restaurar() {
        if (ocupado || exportando) return
        val conteudo = previa ?: return
        ocupado = true
        viewModelScope.launch {
            try { restaurador.restaurar(conteudo); restaurado = true }
            catch (cancelamento: CancellationException) { throw cancelamento }
            catch (_: Exception) { restaurado = false }
            finally { ocupado = false; previa = null }
        }
    }

    fun limpar() { if (!exportando && !ocupado) { resultado = null; restaurado = null } }
    fun exportar(destino: Uri) {
        if (exportando || ocupado || previa != null) return
        exportando = true
        resultado = null
        viewModelScope.launch {
            try { exportador.exportar(destino); resultado = true }
            catch (cancelamento: CancellationException) { throw cancelamento }
            catch (_: Exception) { resultado = false }
            finally { exportando = false }
        }
    }
}
