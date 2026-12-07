package com.exemplo.agendaalarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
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

        // Verificar se permissões estão ativas
        verificarPermissoes()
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

    private fun verificarPermissoes() {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val temAcesso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationManager.areNotificationsEnabled()
        } else {
            true
        }

        if (temAcesso) {
            Toast.makeText(this, "Permissões ativas! App pronto para usar.", Toast.LENGTH_SHORT)
                .show()
        } else {
            Toast.makeText(this, "Clique em 'Abrir Acesso a Notificações' para ativar",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun testarAlarme() {
        val sharedPref = getSharedPreferences("agendaalarm_config", Context.MODE_PRIVATE)
        val minutos = sharedPref.getInt("minutos_alarme", 9)

        // Simular notificação da agenda
        val titulo = "Reunião de Teste"
        val horarioAtual = System.currentTimeMillis()
        val horarioAlarme = horarioAtual + (minutos * 60 * 1000)

        AgendarAlarmeHelper.agendarAlarme(
            this,
            titulo,
            horarioAlarme,
            minutos
        )

        Toast.makeText(
            this,
            "Teste iniciado! Alarme em $minutos minutos",
            Toast.LENGTH_SHORT
        ).show()
    }
}
