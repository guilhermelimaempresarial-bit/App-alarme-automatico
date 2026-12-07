package com.exemplo.agendaalarm

import android.content.Context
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
        horarioAlarme: Long,
        minutos: Int
    ) {
        try {
            // Converter timestamp para hora e minuto
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = horarioAlarme

            val hora = calendar.get(Calendar.HOUR_OF_DAY)
            val minuto = calendar.get(Calendar.MINUTE)

            // Criar Intent para disparar alarme no Google Clock
            val alarmIntent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                // Direcionar para o pacote do Google Clock especificamente
                setPackage(GOOGLE_CLOCK_PACKAGE)

                // Passar hora e minuto do alarme
                putExtra(AlarmClock.EXTRA_HOUR, hora)
                putExtra(AlarmClock.EXTRA_MINUTES, minuto)

                // Passar mensagem (título da reunião)
                putExtra(AlarmClock.EXTRA_MESSAGE, titulo)

                // SKIP_UI = true: Cria o alarme sem abrir a UI do relógio
                // Essencial para que o alarme seja criado em silêncio e seja removido automaticamente ao dispensar
                putExtra(AlarmClock.EXTRA_SKIP_UI, true)

                // Flags para funcionar em background
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
            }

            Log.d(
                TAG,
                "Enviando Intent para Google Clock: $hora:$minuto - Mensagem: $titulo"
            )

            // Disparar a Intent
            context.startActivity(alarmIntent)

            Log.d(TAG, "Alarme agendado com sucesso para $hora:$minuto")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao agendar alarme: ${e.message}", e)
        }
    }
}
