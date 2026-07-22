package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.telemedicine.adapters.ConsultationRequestAdapter
import com.example.telemedicine.models.Consultation

class DoctorDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_dashboard)

        val rvRequests = findViewById<RecyclerView>(R.id.rvConsultationRequests)
        rvRequests.layoutManager = LinearLayoutManager(this)

        // Mock data to match your photo exactly
        val mockRequests = listOf(
            Consultation(id="1", patientName = "John Doe", age = 30, consultationType = "Video Call", speciality = "Pediatrics"),
            Consultation(id="2", patientName = "John Doe", age = 30, consultationType = "Video Call", speciality = "Gynecology")
        )

        val adapter = ConsultationRequestAdapter(mockRequests, { consultation ->
            // On Accept -> Face ID Verification
            val intent = Intent(this, FaceIdActivity::class.java)
            startActivity(intent)
        }, { consultation ->
            // On Decline
        })
        rvRequests.adapter = adapter
    }
}
