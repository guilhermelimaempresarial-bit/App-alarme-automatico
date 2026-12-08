package com.exemplo.agendaalarm

import android.app.DatePickerDialog
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etMinutos = findViewById<EditText>(R.id.etMinutos)
        val btnAbrarNotificacoes = findViewById<Button>(R.id.btnAbrirNotificacoes)
        val btnAbrirBateria = findViewById<Button>(R.id.btnAbrirBateria)
        val btnAbrirSobrePosicao = findViewById<Button>(R.id.btnAbrirSobrePosicao)
        val btnSalvarConfig = findViewById<Button>(R.id.btnSalvarConfig)
        val btnTestalar = findViewById<Button>(R.id.btnTestar)
        val tvStatusNotificacoes = findViewById<TextView>(R.id.tvStatusNotificacoes)
        val btnProgramarFerias = findViewById<Button>(R.id.btnProgramarFerias)
        val btnCancelarFerias = findViewById<Button>(R.id.btnCancelarFerias)

        // Carregar configuração salva
        val sharedPref =
            getSharedPreferences(AlarmPolicy.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val minutosGravados = sharedPref.getInt("minutos_alarme", 9)
        etMinutos.setText(minutosGravados.toString())

        // Abrir Acesso a Notificações
        btnAbrarNotificacoes.setOnClickListener {
            abrirAcessoNotificacoes()
        }

        // Abrir Configurações de Bateria
        btnAbrirBateria.setOnClickListener {
            abrirIgnorarOtimizacaoBateria()
        }

        // Abrir Permissão de Sobrepor Outros Apps
        btnAbrirSobrePosicao.setOnClickListener {
            abrirPermissaoSobrePosicao()
        }

        // Salvar configuração
        btnSalvarConfig.setOnClickListener {
            val minutos = etMinutos.text.toString().toIntOrNull() ?: 9
            if (minutos < 1 || minutos > 120) {
                Toast.makeText(
                    this,
                    "Digite um valor entre 1 e 120 minutos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            sharedPref.edit().putInt("minutos_alarme", minutos).apply()
            Toast.makeText(
                this,
                "Alarme configurado para $minutos minutos após notificação",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Testar (simula uma notificação)
        btnTestalar.setOnClickListener {
            testarAlarme()
        }

        btnProgramarFerias.setOnClickListener {
            selecionarInicioFerias()
        }

        btnCancelarFerias.setOnClickListener {
            limparPeriodoFerias()
        }

        atualizarStatusNotificacoes(tvStatusNotificacoes)
        atualizarStatusFerias()
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.tvStatusNotificacoes)?.let {
            atualizarStatusNotificacoes(it)
        }
        atualizarStatusFerias()
    }

    private fun abrirAcessoNotificacoes() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        startActivity(intent)
    }

    private fun abrirIgnorarOtimizacaoBateria() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:$packageName")
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Não consegui abrir a tela de bateria", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun abrirPermissaoSobrePosicao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                    data = Uri.parse("package:$packageName")
                }
                try {
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Não consegui abrir a tela de permissões", Toast.LENGTH_SHORT)
                        .show()
                }
            } else {
                Toast.makeText(this, "Permissão já ativa", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun testarAlarme() {
        val sharedPref =
            getSharedPreferences(AlarmPolicy.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val minutos = sharedPref.getInt("minutos_alarme", 9)

        // Simular notificação da agenda
        val titulo = "Reunião de Teste"
        val horarioAtual = System.currentTimeMillis()
        val horarioAlarme = horarioAtual + (minutos * 60 * 1000)
        val bloqueio = AlarmPolicy.blockReason(this, horarioAlarme)

        if (bloqueio != null) {
            Toast.makeText(this, mensagemBloqueio(bloqueio), Toast.LENGTH_LONG).show()
            return
        }

        val enviado = AgendarAlarmeHelper.agendarAlarme(
            this,
            titulo,
            horarioAlarme
        )

        Toast.makeText(
            this,
            if (enviado) {
                "Solicitação enviada ao Google Relógio. Confira se o alarme apareceu."
            } else {
                "Não foi possível enviar o alarme ao Google Relógio. Confira se ele está instalado."
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun selecionarInicioFerias() {
        val hoje = LocalDate.now()
        DatePickerDialog(
            this,
            { _, ano, mes, dia ->
                selecionarFimFerias(LocalDate.of(ano, mes + 1, dia))
            },
            hoje.year,
            hoje.monthValue - 1,
            hoje.dayOfMonth
        ).apply {
            setTitle(getString(R.string.vacation_start_title))
            datePicker.minDate = hoje.atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
            show()
        }
    }

    private fun selecionarFimFerias(inicio: LocalDate) {
        val preferencias =
            getSharedPreferences(AlarmPolicy.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val fimSalvo = if (preferencias.contains(AlarmPolicy.KEY_VACATION_END)) {
            LocalDate.ofEpochDay(
                preferencias.getLong(AlarmPolicy.KEY_VACATION_END, inicio.toEpochDay())
            )
        } else {
            inicio
        }
        val fimInicial = if (fimSalvo.isBefore(inicio)) inicio else fimSalvo

        DatePickerDialog(
            this,
            { _, ano, mes, dia ->
                val fim = LocalDate.of(ano, mes + 1, dia)
                preferencias.edit()
                    .putLong(AlarmPolicy.KEY_VACATION_START, inicio.toEpochDay())
                    .putLong(AlarmPolicy.KEY_VACATION_END, fim.toEpochDay())
                    .apply()
                atualizarStatusFerias()
                Toast.makeText(this, R.string.vacation_saved, Toast.LENGTH_SHORT).show()
            },
            fimInicial.year,
            fimInicial.monthValue - 1,
            fimInicial.dayOfMonth
        ).apply {
            setTitle(getString(R.string.vacation_end_title))
            datePicker.minDate = inicio.atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
            show()
        }
    }

    private fun limparPeriodoFerias() {
        getSharedPreferences(AlarmPolicy.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(AlarmPolicy.KEY_VACATION_START)
            .remove(AlarmPolicy.KEY_VACATION_END)
            .apply()
        atualizarStatusFerias()
        Toast.makeText(this, R.string.vacation_cleared, Toast.LENGTH_SHORT).show()
    }

    private fun atualizarStatusFerias() {
        val status = findViewById<TextView>(R.id.tvStatusFerias) ?: return
        val preferencias =
            getSharedPreferences(AlarmPolicy.PREFERENCES_NAME, Context.MODE_PRIVATE)
        if (!preferencias.contains(AlarmPolicy.KEY_VACATION_START) ||
            !preferencias.contains(AlarmPolicy.KEY_VACATION_END)
        ) {
            status.setText(R.string.vacation_none)
            return
        }

        val inicio = LocalDate.ofEpochDay(
            preferencias.getLong(AlarmPolicy.KEY_VACATION_START, 0L)
        )
        val fim = LocalDate.ofEpochDay(
            preferencias.getLong(AlarmPolicy.KEY_VACATION_END, 0L)
        )
        if (LocalDate.now().isAfter(fim)) {
            preferencias.edit()
                .remove(AlarmPolicy.KEY_VACATION_START)
                .remove(AlarmPolicy.KEY_VACATION_END)
                .apply()
            status.setText(R.string.vacation_none)
            return
        }

        status.text = if (!LocalDate.now().isBefore(inicio)) {
            getString(R.string.vacation_active, fim.format(dateFormatter))
        } else {
            getString(
                R.string.vacation_scheduled,
                inicio.format(dateFormatter),
                fim.format(dateFormatter)
            )
        }
    }

    private fun mensagemBloqueio(reason: AlarmBlockReason): String {
        return when (reason) {
            AlarmBlockReason.VACATION -> getString(R.string.alarm_blocked_vacation)
            AlarmBlockReason.HOLIDAY -> getString(R.string.alarm_blocked_holiday)
        }
    }

    private fun atualizarStatusNotificacoes(status: TextView) {
        status.setText(
            if (temAcessoAsNotificacoes()) {
                R.string.notification_access_enabled
            } else {
                R.string.notification_access_disabled
            }
        )
    }

    private fun temAcessoAsNotificacoes(): Boolean {
        val componente = ComponentName(this, NotificationListenerService::class.java)
        val listenersAtivos = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        ) ?: return false

        return listenersAtivos.split(':').any {
            ComponentName.unflattenFromString(it) == componente
        }
    }
}
