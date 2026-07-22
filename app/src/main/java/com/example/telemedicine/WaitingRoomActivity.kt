package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.telemedicine.adapters.SpecialityAdapter
import com.example.telemedicine.models.Consultation
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class WaitingRoomActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var consultationListener: ListenerRegistration? = null
    private var currentConsultationId: String? = null

    private lateinit var tvStatus: TextView
    private lateinit var tvQueuePos: TextView
    private lateinit var rvSpecialties: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_waiting_room)

        tvStatus = findViewById(R.id.tvDoctorStatus)
        tvQueuePos = findViewById(R.id.tvQueuePosition)
        rvSpecialties = findViewById(R.id.rvSpecialties)

        val consultationType = intent.getStringExtra("CONSULTATION_TYPE") ?: "video"

        val specialities = listOf(
            "General Medicine", "Pediatrics", "Orthopedics", "Gynecology",
            "ENT", "Psychiatry", "Neurology", "Cardiology", "Pulmonology",
            "Dermatology", "Physiotherapy", "Occupational Therapy",
            "Speech Therapy", "Dental", "Mental Health Support"
        )

        rvSpecialties.adapter = SpecialityAdapter(specialities) { selectedSpeciality ->
            requestConsultation(selectedSpeciality, consultationType)
        }
    }

    private fun requestConsultation(speciality: String, type: String) {
        val consultation = Consultation(
            patientId = "PAT-MOCK-123", // Mock ID
            patientName = "Rahul Kumar",
            age = 30,
            consultationType = type,
            speciality = speciality,
            status = "waiting"
        )

        db.collection("consultations")
            .add(consultation)
            .addOnSuccessListener { docRef ->
                currentConsultationId = docRef.id
                rvSpecialties.visibility = View.GONE
                tvStatus.text = "Searching for a $speciality doctor..."
                listenForStatusChange(docRef.id)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to request consultation", Toast.LENGTH_SHORT).show()
            }
    }

    private fun listenForStatusChange(id: String) {
        consultationListener = db.collection("consultations").document(id)
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener

                if (snapshot != null && snapshot.exists()) {
                    val status = snapshot.getString("status")
                    if (status == "accepted") {
                        val intent = Intent(this, ConsultationActivity::class.java)
                        intent.putExtra("CONSULTATION_ID", id)
                        startActivity(intent)
                        finish()
                    }
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        consultationListener?.remove()
    }
}
