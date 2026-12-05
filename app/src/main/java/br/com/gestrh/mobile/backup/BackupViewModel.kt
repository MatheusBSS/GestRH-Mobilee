package br.com.gestrh.mobile.backup

import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class BackupViewModel(private val exportador: ExportadorBackup) : ViewModel() {
    var exportando by mutableStateOf(false)
        private set
    var resultado by mutableStateOf<Boolean?>(null)
        private set

    fun limpar() { if (!exportando) resultado = null }
    fun exportar(destino: Uri) {
        if (exportando) return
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
