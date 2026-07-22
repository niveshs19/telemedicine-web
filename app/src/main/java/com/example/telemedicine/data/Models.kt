package com.example.telemedicine.data

enum class UserRole {
    PATIENT, DOCTOR, ASHA_WORKER, PHARMACIST, ADMIN
}

data class AdminUserDto(
    val id: String,
    val name: String,
    val email: String?,
    val phone: String,
    val role: String,
    val status: String,
    val age: String?,
    val gender: String?,
    val aadhar: String?,
    val address: String?,
    @com.google.gson.annotations.SerializedName("document_url") val documentUrl: String?,
    @com.google.gson.annotations.SerializedName("profile_photo") val profilePhoto: String?
)

data class AdminActionRequest(
    @com.google.gson.annotations.SerializedName("userId") val id: String
)

data class AdminActionResponse(
    val message: String
)

data class Patient(
    val pid: String,
    val name: String = "",
    val phoneNumber: String = "",
    val gender: String = "",
    val adharNumber: String = "",
    val address: String = "",
    val state: String = "",
    val district: String = "",
    val photoUrl: String = "",
    val healthHistory: String = "",
    val password: String = ""
)

data class Doctor(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val address: String,
    val age: Int,
    val adharNumber: String,
    val photoUrl: String,
    val certUrl: String,
    val specialty: String = "General Medicine"
)

data class AshaWorker(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val address: String,
    val age: Int,
    val adharNumber: String,
    val photoUrl: String,
    val callLetterUrl: String
)

data class Pharmacist(
    val id: String,
    val shopName: String,
    val phoneNumber: String,
    val address: String,
    val age: Int,
    val adharNumber: String,
    val photoUrl: String,
    val certUrl: String
)

data class ConsultationRequest(
    val id: String,
    // Database returns snake_case or mapping needed? PHP returns patient_id etc.
    // Retrofit Gson uses exact field names by default.
    @com.google.gson.annotations.SerializedName("patient_id") val patientId: String,
    @com.google.gson.annotations.SerializedName("patient_name") val patientName: String,
    @com.google.gson.annotations.SerializedName("patient_age") val patientAge: Int,
    val specialty: String,
    val mode: String, // "Video" or "Audio"
    val status: String? = null,
    val notes: String? = null
)

data class ConsultationRequestPayload(
    val patientId: String,
    val patientName: String,
    val patientAge: Int,
    val specialty: String,
    val mode: String
)

data class AshaAppointmentPayload(
    val patientId: String,
    val symptoms: String,
    val temp: String,
    val bp: String,
    val sugar: String,
    val callType: String = "Video"
)

data class AshaPatientValidationRequest(
    val patientId: String
)

data class AshaPatientValidationResponse(
    val message: String,
    val name: String? = null,
    val age: Int? = null
)

data class ConsultationResponse(
    val message: String,
    @com.google.gson.annotations.SerializedName("request_id") val requestId: String
)

data class StatusUpdateRequest(
    @com.google.gson.annotations.SerializedName("request_id") val requestId: String,
    val status: String,
    val notes: String? = null,
    val prescription: String? = null
)

data class StatusCheckResponse(
    val status: String?,
    val message: String?,
    val notes: String? = null,
    val prescription: String? = null
)

data class PharmacyOrderPayload(
    @com.google.gson.annotations.SerializedName("patient_name") val patientName: String,
    val medicines: String,
    val email: String,
    @com.google.gson.annotations.SerializedName("requester_id") val requesterId: String = "Unknown"
)

data class PharmacyOrderResponse(
    val message: String,
    @com.google.gson.annotations.SerializedName("order_id") val orderId: String?
)

data class MedicineItem(
    val id: String = "",
    val name: String,
    val quantity: Int,
    val price: Double
)

data class BillItem(
    val id: String,
    val name: String,
    val quantity: Int,
    val price: Double
)

data class GenerateBillRequest(
    @com.google.gson.annotations.SerializedName("order_id") val orderId: String,
    val items: List<BillItem>
)

data class ConfirmStockRequest(
    @com.google.gson.annotations.SerializedName("order_id") val orderId: String
)

