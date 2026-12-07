package com.exemplo.agendaalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "AlarmReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d(TAG, "Alarme disparado: ${intent?.action}")

        if (context != null && intent?.action == AlarmClock.ACTION_SNOOZE) {
            // O Google Clock já trata automaticamente o disparo do alarme
            Log.d(TAG, "Alarme do Google Clock disparado")
        }
    }
}

object AlarmClock {
    const val ACTION_SNOOZE = "com.android.deskclock.ALARM_SNOOZE"
}
