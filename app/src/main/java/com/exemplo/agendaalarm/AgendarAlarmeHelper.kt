package com.exemplo.agendaalarm

import android.content.Context
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.AlarmClock
import android.util.Log
import java.util.Calendar

object AgendarAlarmeHelper {

    private const val TAG = "AgendarAlarmeHelper"
    private const val GOOGLE_CLOCK_PACKAGE = "com.google.android.deskclock"

    fun agendarAlarme(
        context: Context,
        titulo: String,
        horarioAlarme: Long
    ): Boolean {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = horarioAlarme
        }
        val hora = calendar.get(Calendar.HOUR_OF_DAY)
        val minuto = calendar.get(Calendar.MINUTE)

        val alarmIntent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            setPackage(GOOGLE_CLOCK_PACKAGE)
            putExtra(AlarmClock.EXTRA_HOUR, hora)
            putExtra(AlarmClock.EXTRA_MINUTES, minuto)
            putExtra(AlarmClock.EXTRA_MESSAGE, titulo)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (alarmIntent.resolveActivity(context.packageManager) == null) {
            Log.e(TAG, "Google Clock não está instalado ou não aceita criar alarmes")
            return false
        }

        return try {
            context.startActivity(alarmIntent)
            Log.i(TAG, "Solicitação de alarme enviada: $hora:$minuto - $titulo")
            true
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "Google Clock não encontrou uma tela para criar o alarme", e)
            false
        } catch (e: SecurityException) {
            Log.e(TAG, "Permissão para criar alarme negada pelo Google Clock", e)
            false
        }
    }
}
