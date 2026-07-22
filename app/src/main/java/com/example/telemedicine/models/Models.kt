package com.example.telemedicine.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class User(
    val id: String = "",
    val name: String = "",
    val role: String = "", // patient, doctor, asha, pharmacist
    val phone: String = "",
    val speciality: String? = null,
    val patientsSeen: Int = 0
)

data class Consultation(
    var id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val age: Int = 0,
    val consultationType: String = "", // video, audio
    val speciality: String = "",
    var status: String = "waiting", // waiting, accepted, completed, declined
    @ServerTimestamp val timestamp: Timestamp? = null,
    var doctorId: String? = null,
    var doctorName: String? = null,
    var isReferral: Boolean = false
)

data class Prescription(
    val id: String = "",
    val consultationId: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val medicalNotes: String = "",
    val medicines: String = "",
    val qrCodeData: String = "",
    @ServerTimestamp val timestamp: Timestamp? = null
)

data class PatientReport(
    val patientId: String = "",
    val symptoms: String = "",
    val healthCheckReport: String = "",
    val temperature: String = "",
    val bp: String = "",
    val spo2: String = "",
    @ServerTimestamp val timestamp: Timestamp? = null
)

data class PharmacyOrder(
    val id: String = "",
    val prescriptionId: String = "",
    val patientId: String = "",
    val shopId: String = "",
    val status: String = "pending", // pending, confirmed, out_for_delivery, completed
    val deliveryType: String = "", // home_delivery, pickup
    @ServerTimestamp val timestamp: Timestamp? = null
)
