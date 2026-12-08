package com.exemplo.agendaalarm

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

class MainActivity : AppCompatActivity() {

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

        // Carregar configuração salva
        val sharedPref = getSharedPreferences("agendaalarm_config", Context.MODE_PRIVATE)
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

        atualizarStatusNotificacoes(tvStatusNotificacoes)
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.tvStatusNotificacoes)?.let {
            atualizarStatusNotificacoes(it)
        }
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
        val sharedPref = getSharedPreferences("agendaalarm_config", Context.MODE_PRIVATE)
        val minutos = sharedPref.getInt("minutos_alarme", 9)

        // Simular notificação da agenda
        val titulo = "Reunião de Teste"
        val horarioAtual = System.currentTimeMillis()
        val horarioAlarme = horarioAtual + (minutos * 60 * 1000)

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
            Settings.Secure.ENABLED_NOTIFICATION_LISTENERS
        ) ?: return false

        return listenersAtivos.split(':').any {
            ComponentName.unflattenFromString(it) == componente
        }
    }
}
