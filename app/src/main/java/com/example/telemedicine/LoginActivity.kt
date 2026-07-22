package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tabRole = findViewById<TabLayout>(R.id.tab_role)
        val tvLoginTitle = findViewById<TextView>(R.id.tvLoginTitle)
        val tvPidLabel = findViewById<TextView>(R.id.tvPidLabel)
        val etPid = findViewById<android.widget.EditText>(R.id.etPid)
        val tvRegisterNow = findViewById<TextView>(R.id.tvRegisterNow)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)

        tabRole.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        tvLoginTitle.text = "Patient Login"
                        tvPidLabel.text = "Patient ID"
                        etPid.hint = "Enter your Patient ID"
                    }
                    1 -> {
                        tvLoginTitle.text = "Doctor Login"
                        tvPidLabel.text = "Doctor ID"
                        etPid.hint = "Enter your Doctor ID"
                    }
                    2 -> {
                        tvLoginTitle.text = "ASHA Login"
                        tvPidLabel.text = "ASHA ID"
                        etPid.hint = "Enter your ASHA ID"
                    }
                    3 -> {
                        tvLoginTitle.text = "Pharmacist Login"
                        tvPidLabel.text = "Pharmacist ID"
                        etPid.hint = "Enter your Pharmacist ID"
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        btnLogin.setOnClickListener {
            val intent = when (tabRole.selectedTabPosition) {
                0 -> Intent(this, PatientSupportAccessActivity::class.java)
                1 -> Intent(this, DoctorDashboardActivity::class.java)
                2 -> Intent(this, AshaDashboardActivity::class.java)
                3 -> Intent(this, PharmacistDashboardActivity::class.java)
                else -> Intent(this, PatientSupportAccessActivity::class.java)
            }
            startActivity(intent)
        }

        tvRegisterNow.setOnClickListener {
            val intent = when (tabRole.selectedTabPosition) {
                0 -> Intent(this, PatientRegistrationActivity::class.java)
                1 -> Intent(this, DoctorRegistrationActivity::class.java)
                2 -> Intent(this, AshaRegistrationActivity::class.java)
                3 -> Intent(this, PharmacistRegistrationActivity::class.java)
                else -> Intent(this, PatientRegistrationActivity::class.java)
            }
            startActivity(intent)
        }
    }
}
