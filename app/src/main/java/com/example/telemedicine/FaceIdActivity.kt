package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class FaceIdActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_face_id)

        // Simulate Face ID scanning for 3 seconds, then go to Consultation
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, ConsultationActivity::class.java)
            startActivity(intent)
            finish()
        }, 3000)
    }
}
