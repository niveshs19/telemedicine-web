package com.example.telemedicine.network

import com.example.telemedicine.network.models.ApiResponse
import com.example.telemedicine.network.models.LoginRequest
import com.example.telemedicine.network.models.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Multipart
import retrofit2.http.Part
import okhttp3.MultipartBody
import com.example.telemedicine.data.ConsultationRequest
import com.example.telemedicine.data.ConsultationRequestPayload
import com.example.telemedicine.data.ConsultationResponse
import com.example.telemedicine.data.StatusUpdateRequest
import com.example.telemedicine.data.StatusCheckResponse

interface ApiService {
    
    @POST("auth/register.php")
    suspend fun registerUser(
        @Body request: RegisterRequest
    ): Response<ApiResponse>

    @Multipart
    @POST("upload_document.php")
    suspend fun uploadDocument(
        @Part file: MultipartBody.Part
    ): Response<com.example.telemedicine.network.models.UploadResponse>

    @POST("auth/login.php")
    suspend fun loginUser(
        @Body request: LoginRequest
    ): Response<ApiResponse>

    @POST("patient/request_consultation.php")
    suspend fun requestConsultation(
        @Body request: ConsultationRequestPayload
    ): Response<ConsultationResponse>

    @POST("asha/validate_patient.php")
    suspend fun validateAshaPatient(
        @Body request: com.example.telemedicine.data.AshaPatientValidationRequest
    ): Response<com.example.telemedicine.data.AshaPatientValidationResponse>

    @POST("asha/request_appointment.php")
    suspend fun bookAshaAppointment(
        @Body request: com.example.telemedicine.data.AshaAppointmentPayload
    ): Response<ConsultationResponse>

    @GET("doctor/get_pending_requests.php")
    suspend fun getPendingRequests(): Response<List<ConsultationRequest>>

    @POST("doctor/update_request_status.php")
    suspend fun updateRequestStatus(
        @Body request: StatusUpdateRequest
    ): Response<ApiResponse>

    @GET("patient/check_request_status.php")
    suspend fun checkRequestStatus(
        @Query("request_id") requestId: String
    ): Response<StatusCheckResponse>

    @POST("pharmacy/submit_order.php")
    suspend fun submitPharmacyOrder(
        @Body request: com.example.telemedicine.data.PharmacyOrderPayload
    ): Response<com.example.telemedicine.data.PharmacyOrderResponse>

    @GET("pharmacy/get_orders.php")
    suspend fun getPharmacyOrders(): Response<List<com.example.telemedicine.data.PharmacyOrder>>

    @POST("pharmacy/confirm_stock.php")
    suspend fun confirmPharmacyOrder(
        @Body request: com.example.telemedicine.data.ConfirmStockRequest
    ): Response<ApiResponse>

    @POST("pharmacy/reject_order.php")
    suspend fun rejectPharmacyOrder(
        @Body request: com.example.telemedicine.data.ConfirmStockRequest
    ): Response<ApiResponse>
    
    @GET("pharmacy/get_inventory.php")
    suspend fun getInventory(): Response<List<com.example.telemedicine.data.MedicineItem>>

    @POST("pharmacy/add_medicine.php")
    suspend fun addMedicine(
        @Body request: com.example.telemedicine.data.MedicineItem
    ): Response<ApiResponse>

    @POST("pharmacy/generate_bill.php")
    suspend fun generateBill(
        @Body request: com.example.telemedicine.data.GenerateBillRequest
    ): Response<ApiResponse>

    @POST("pharmacy/send_bill_email.php")
    suspend fun sendBillEmail(
        @Body request: Map<String, String>
    ): Response<ApiResponse>
    
    @POST("auth/forgot_password.php")
    suspend fun forgotPassword(
        @Body request: com.example.telemedicine.network.models.ForgotPasswordRequest
    ): Response<com.example.telemedicine.network.models.ForgotPasswordResponse>

    @POST("auth/reset_password.php")
    suspend fun resetPassword(
        @Body request: com.example.telemedicine.network.models.ResetPasswordRequest
    ): Response<ApiResponse>

    @GET("admin/users.php")
    suspend fun getAdminUsers(
        @retrofit2.http.Header("Authorization") token: String
    ): Response<List<com.example.telemedicine.data.AdminUserDto>>

    @retrofit2.http.POST("admin/approve.php")
    suspend fun approveUser(
        @retrofit2.http.Header("Authorization") token: String,
        @Body request: com.example.telemedicine.data.AdminActionRequest
    ): Response<com.example.telemedicine.data.AdminActionResponse>

    @retrofit2.http.POST("admin/reject.php")
    suspend fun rejectUser(
        @retrofit2.http.Header("Authorization") token: String,
        @Body request: com.example.telemedicine.data.AdminActionRequest
    ): Response<com.example.telemedicine.data.AdminActionResponse>
}
