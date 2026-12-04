package br.com.gestrh.mobile.lembretes

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import br.com.gestrh.mobile.dados.modelos.Demanda
import java.time.LocalDate
import org.junit.*
import org.junit.Assert.*

class LembretesTest {
    private val contexto = ApplicationProvider.getApplicationContext<Context>()
    private val gerente = contexto.getSystemService(NotificationManager::class.java)
    @Before fun preparar() {
        if (Build.VERSION.SDK_INT >= 33) InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(contexto.packageName, Manifest.permission.POST_NOTIFICATIONS)
        contexto.getSharedPreferences("lembretes", Context.MODE_PRIVATE).edit().clear().commit()
        gerente.cancelAll()
    }
    @After fun limpar() { Lembretes.definirAtivo(contexto, false) }
    private fun aguardarAvisos(quantidade: Int) {
        val limite = System.currentTimeMillis() + 3000
        while (gerente.activeNotifications.size != quantidade && System.currentTimeMillis() < limite) Thread.sleep(50)
        assertEquals(quantidade, gerente.activeNotifications.size)
    }
    @Test fun avisaSomenteComAdesaoEPermissaoSemExporDados() {
        val hoje = LocalDate.now()
        val demandas = listOf(Demanda(titulo = "Nome confidencial", prazo = hoje, observacao = "Observação confidencial"))
        Lembretes.avisar(contexto, demandas, hoje)
        aguardarAvisos(0)
        contexto.getSharedPreferences("lembretes", Context.MODE_PRIVATE).edit().putBoolean("ativo", true).commit()
        Lembretes.avisar(contexto, demandas, hoje)
        aguardarAvisos(1)
        val aviso = gerente.activeNotifications.single()
        assertFalse(aviso.notification.extras.toString().contains("confidencial"))
        assertEquals(hoje.toString(), contexto.getSharedPreferences("lembretes", Context.MODE_PRIVATE).getString("ultimoDia", null))
        gerente.cancelAll()
        aguardarAvisos(0)
        Lembretes.definirAtivo(contexto, false)
        contexto.getSharedPreferences("lembretes", Context.MODE_PRIVATE).edit().putBoolean("ativo", true).commit()
        Lembretes.avisar(contexto, demandas, hoje)
        aguardarAvisos(0)
        Lembretes.avisar(contexto, demandas, hoje.plusDays(1))
        aguardarAvisos(1)
        Lembretes.avisar(contexto, emptyList(), hoje.plusDays(1))
        aguardarAvisos(0)
    }
}
