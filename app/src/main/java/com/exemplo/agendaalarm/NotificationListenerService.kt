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
        // Verificar se a notificação é do Google Agenda
        if (packageName == GOOGLE_CALENDAR_PACKAGE) {
            val notification = sbn.notification
            val extras = notification.extras

            // Extrair o título da notificação
            val titulo = extras.getString("android.title")
                ?: extras.getString("android.text")
                ?: "Reunião"

            Log.d(TAG, "Notificação interceptada - Título: $titulo")

            // Pegar configuração de minutos do SharedPreferences
            val preferencias =
                getSharedPreferences(AlarmPolicy.PREFERENCES_NAME, Context.MODE_PRIVATE)
            val minutos = preferencias.getInt("minutos_alarme", 9)

            // Calcular horário do alarme (minutos minutos depois agora)
            val horarioAtual = System.currentTimeMillis()
            val horarioAlarme = horarioAtual + (minutos * 60 * 1000)
            val bloqueio = AlarmPolicy.blockReason(this, horarioAlarme)

            if (bloqueio != null) {
                Log.i(TAG, "Alarme ignorado por regra $bloqueio: $titulo")
                return
            }

            val enviado = agendarNoGoogleClock(titulo, horarioAlarme)
            if (enviado) {
                Log.i(TAG, "Solicitação enviada para daqui a $minutos minutos: $titulo")
            } else {
                Log.e(TAG, "Falha ao enviar solicitação de alarme: $titulo")
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn != null) {
            Log.d(TAG, "Notificação removida: ${sbn.packageName}")
        }
    }

    private fun agendarNoGoogleClock(titulo: String, horarioAlarme: Long): Boolean {
        return AgendarAlarmeHelper.agendarAlarme(this, titulo, horarioAlarme)
    }
}
