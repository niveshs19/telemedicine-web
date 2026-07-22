package com.example.telemedicine

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.telemedicine.models.Prescription
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class ConsultationActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var currentConsultationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consultation)

        currentConsultationId = intent.getStringExtra("CONSULTATION_ID")

        val etNotes = findViewById<EditText>(R.id.etMedicalNotes)
        val etMedicines = findViewById<EditText>(R.id.etMedicines)
        val btnEndCall = findViewById<Button>(R.id.btnEndCall)

        btnEndCall.setOnClickListener {
            completeConsultation(etNotes.text.toString(), etMedicines.text.toString())
        }
    }

    private fun completeConsultation(notes: String, medicines: String) {
        val consultationId = currentConsultationId ?: return
        
        // 1. Update Consultation Status
        db.collection("consultations").document(consultationId)
            .update("status", "completed")

        // 2. Save Prescription
        val prescription = Prescription(
            consultationId = consultationId,
            patientId = "PAT-MOCK-123",
            doctorId = "DOC-MOCK-456",
            medicalNotes = notes,
            medicines = medicines,
            qrCodeData = "PAT-MOCK-123" // Simplified QR data
        )

        db.collection("prescriptions").add(prescription)
            .addOnSuccessListener {
                // 3. Simulate SMS
                Toast.makeText(this, "Consultation Ended. SMS sent to patient.", Toast.LENGTH_LONG).show()
                
                // 4. Generate Medical Card (Simulated)
                generateQRCode("PAT-MOCK-123")
                
                finish()
            }
    }

    private fun generateQRCode(content: String): Bitmap? {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        return bitmap
    }
}
