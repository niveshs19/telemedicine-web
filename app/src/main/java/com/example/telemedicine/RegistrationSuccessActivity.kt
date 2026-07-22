package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class RegistrationSuccessActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration_success)

        val idType = intent.getStringExtra("ID_TYPE") ?: "User ID"
        val tvGeneratedId = findViewById<TextView>(R.id.tvGeneratedId)
        val btnProceed = findViewById<MaterialButton>(R.id.btnProceedToLogin)
        
        // Find or add a view for Password if needed, for now we can append to the ID display
        // or just show it in the success message.
        
        // Auto-generate PID / ID
        val prefix = when(idType) {
            "Patient ID" -> "PAT"
            "Doctor ID" -> "DOC"
            "ASHA ID" -> "ASH"
            "Pharmacist ID" -> "PHM"
            else -> "USR"
        }
        val randomNum = Random.nextInt(1000, 9999)
        val generatedId = "$prefix$randomNum"
        
        // Generate a simple random password
        val charset = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val password = (1..6).map { charset[Random.nextInt(charset.length)] }.joinToString("")

        tvGeneratedId.text = "ID: $generatedId\nPassword: $password"

        btnProceed.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
