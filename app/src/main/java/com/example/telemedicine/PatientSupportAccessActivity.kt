package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class PatientSupportAccessActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_dashboard)

        findViewById<MaterialCardView>(R.id.cvVideoCall).setOnClickListener {
            navigateToWaitingRoom("Video")
        }

        findViewById<MaterialCardView>(R.id.cvAudioCall).setOnClickListener {
            navigateToWaitingRoom("Audio")
        }

        findViewById<MaterialButton>(R.id.btnDigitalCard).setOnClickListener {
            startActivity(Intent(this, DigitalCardActivity::class.java))
        }
    }

    private fun navigateToWaitingRoom(mode: String) {
        val intent = Intent(this, WaitingRoomActivity::class.java)
        intent.putExtra("CONSULTATION_TYPE", mode)
        startActivity(intent)
    }
}
