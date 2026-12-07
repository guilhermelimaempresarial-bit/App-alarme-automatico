package com.exemplo.agendaalarm

import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class NotificationListenerService : NotificationListenerService() {

    companion object {
        private const val TAG = "NotificationListener"
        private const val GOOGLE_CALENDAR_PACKAGE = "com.google.android.calendar"
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)

        if (sbn == null) return

        val packageName = sbn.packageName
        val notificationKey = sbn.key

        // Verificar se a notificação é do Google Agenda
        if (packageName == GOOGLE_CALENDAR_PACKAGE) {
            val notification = sbn.notification
            val extras = notification.extras

            // Extrair título e texto da notificação
            val titulo =
                extras.getString("android.title") ?: extras.getString("android.text") ?: "Reunião"
            val texto = extras.getString("android.text") ?: ""

            Log.d(TAG, "Notificação interceptada - Título: $titulo, Texto: $texto")

            // Pegar configuração de minutos do SharedPreferences
            val sharedPref = getSharedPreferences("agendaalarm_config", Context.MODE_PRIVATE)
            val minutos = sharedPref.getInt("minutos_alarme", 9)

            // Calcular horário do alarme (minutos minutos depois agora)
            val horarioAtual = System.currentTimeMillis()
            val horarioAlarme = horarioAtual + (minutos * 60 * 1000)

            // Agendar alarme no Google Clock
            agendarNoGoogleClock(titulo, horarioAlarme, minutos)

            Log.d(TAG, "Alarme agendado para $minutos minutos: $titulo")
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn != null) {
            Log.d(TAG, "Notificação removida: ${sbn.packageName}")
        }
    }

    private fun agendarNoGoogleClock(titulo: String, horarioAlarme: Long, minutos: Int) {
        AgendarAlarmeHelper.agendarAlarme(
            this,
            titulo,
            horarioAlarme,
            minutos
        )
    }
}
