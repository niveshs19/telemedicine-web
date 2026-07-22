package com.example.telemedicine

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.telemedicine.adapters.ConsultationRequestAdapter
import com.example.telemedicine.models.Consultation
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.concurrent.Executor

class DoctorWaitingAreaActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var requestsListener: ListenerRegistration? = null
    private lateinit var adapter: ConsultationRequestAdapter
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_dashboard)

        // Note: activity_doctor_dashboard.xml currently has cvWaitingArea and cvPatientsSeen
        // We will mock the requests area for now since the UI has changed to cards.
    }

    private fun setupBiometric() {
        executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Face ID Verification")
            .setSubtitle("Verify identity to start consultation")
            .setNegativeButtonText("Cancel")
            .build()
    }
}
