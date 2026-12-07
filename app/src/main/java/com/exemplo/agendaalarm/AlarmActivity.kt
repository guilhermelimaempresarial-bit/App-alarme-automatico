package com.exemplo.agendaalarm

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AlarmActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm)

        val btnDismiss = findViewById<Button>(R.id.btnDismiss)
        btnDismiss.setOnClickListener {
            // Fechar a activity de alarme
            finish()
        }
    }
}
