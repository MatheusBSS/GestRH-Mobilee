package br.com.gestrh.mobile.lembretes

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import br.com.gestrh.mobile.AtividadePrincipal
import br.com.gestrh.mobile.R
import br.com.gestrh.mobile.dados.banco.BancoDeDados
import br.com.gestrh.mobile.dados.modelos.Demanda
import br.com.gestrh.mobile.dados.modelos.SituacaoDemanda
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

fun precisaLembrete(demandas: List<Demanda>, hoje: LocalDate): Boolean = demandas.any {
    it.situacao != SituacaoDemanda.CONCLUIDA && !it.prazo.isAfter(hoje.plusDays(1))
}

object Lembretes {
    private const val TRABALHO = "verificar-prazos"
    private const val CANAL = "prazos"
    private const val NOTIFICACAO = 1001
    private fun preferencias(contexto: Context) = contexto.getSharedPreferences("lembretes", Context.MODE_PRIVATE)
    fun ativo(contexto: Context) = preferencias(contexto).getBoolean("ativo", false)

    fun permitido(contexto: Context): Boolean {
        val gerente = contexto.getSystemService(NotificationManager::class.java)
        return (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            gerente.areNotificationsEnabled() && gerente.getNotificationChannel(CANAL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    @Synchronized fun definirAtivo(contexto: Context, ativo: Boolean) {
        preferencias(contexto).edit().putBoolean("ativo", ativo).apply()
        if (ativo) agendarSeAtivo(contexto) else {
            WorkManager.getInstance(contexto).cancelUniqueWork(TRABALHO)
            limparAviso(contexto)
        }
    }

    fun agendarSeAtivo(contexto: Context) {
        if (!ativo(contexto)) return
        val pedido = PeriodicWorkRequestBuilder<VerificarPrazosWorker>(1, TimeUnit.HOURS).build()
        WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(TRABALHO, ExistingPeriodicWorkPolicy.KEEP, pedido)
    }

    fun limparAviso(contexto: Context) { contexto.getSystemService(NotificationManager::class.java).cancel(NOTIFICACAO) }

    @Synchronized fun avisar(contexto: Context, demandas: List<Demanda>, hoje: LocalDate = LocalDate.now()) {
        if (!ativo(contexto) || !precisaLembrete(demandas, hoje)) { limparAviso(contexto); return }
        val gerente = contexto.getSystemService(NotificationManager::class.java)
        gerente.createNotificationChannel(NotificationChannel(CANAL, contexto.getString(R.string.lembretes_prazos), NotificationManager.IMPORTANCE_DEFAULT))
        if (!permitido(contexto) || preferencias(contexto).getString("ultimoDia", null) == hoje.toString()) return
        val abrir = PendingIntent.getActivity(contexto, 0, Intent(contexto, AtividadePrincipal::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val aviso = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_lembrete)
            .setContentTitle(contexto.getString(R.string.aviso_prazo_titulo))
            .setContentText(contexto.getString(R.string.aviso_prazo_texto))
            .setContentIntent(abrir).setAutoCancel(true).setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE).build()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        try {
            gerente.notify(NOTIFICACAO, aviso)
            preferencias(contexto).edit().putString("ultimoDia", hoje.toString()).apply()
        } catch (_: SecurityException) { }
    }
}

class VerificarPrazosWorker(contexto: Context, parametros: WorkerParameters) : CoroutineWorker(contexto, parametros) {
    override suspend fun doWork(): Result {
        if (!Lembretes.ativo(applicationContext)) return Result.success()
        return try {
            val demandas = BancoDeDados.obter(applicationContext).demandas().observarTodas().first()
            Lembretes.avisar(applicationContext, demandas)
            Result.success()
        } catch (cancelamento: CancellationException) { throw cancelamento }
        catch (_: Exception) { if (runAttemptCount < 3) Result.retry() else Result.failure() }
    }
}
