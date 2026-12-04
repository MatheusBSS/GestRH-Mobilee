package br.com.gestrh.mobile.apresentacao

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gestrh.mobile.dados.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ExclusaoViewModel(private val demandas: RepositorioDemandas, private val funcionarios: RepositorioFuncionarios) : ViewModel() {
    var executando by mutableStateOf(false)
        private set
    var erro by mutableStateOf(false)
        private set
    var concluida by mutableStateOf<String?>(null)
        private set

    fun limpar() { if (!executando) { erro = false; concluida = null } }

    fun excluir(id: Long, funcionario: Boolean) {
        if (executando || concluida != null) return
        executando = true
        erro = false
        viewModelScope.launch {
            try {
                if (funcionario) funcionarios.excluir(id) else demandas.excluir(id)
                concluida = if (funcionario) "funcionario" else "demanda"
            } catch (cancelamento: CancellationException) { throw cancelamento }
            catch (falha: Exception) { erro = true }
            finally { executando = false }
        }
    }
}
