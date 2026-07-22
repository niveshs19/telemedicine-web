package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class AshaDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_asha_dashboard)

        findViewById<MaterialCardView>(R.id.cvAddPatient).setOnClickListener {
            startActivity(Intent(this, PatientRegistrationActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cvOldPatient).setOnClickListener {
            startActivity(Intent(this, HealthReportActivity::class.java))
        }
    }
}
