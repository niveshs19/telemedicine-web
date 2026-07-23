package com.example.telemedicine.network.models

import com.google.gson.annotations.SerializedName

// General Response Structure
data class ApiResponse(
    @SerializedName("message") val message: String,
    @SerializedName("id") val id: String? = null,
    @SerializedName("password") val defaultPassword: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("token") val token: String? = null
)

// Registration Request object matching what PHP expects
data class RegisterRequest(
    @SerializedName("role") val role: String,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String,
    @SerializedName("aadhar") val aadhar: String,
    @SerializedName("address") val address: String,
    
    // Role Specific
    @SerializedName("age") val age: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("doctor_type") val doctorType: String? = null,
    @SerializedName("state") val state: String? = null,
    @SerializedName("district") val district: String? = null,
    @SerializedName("health_history") val healthHistory: String? = null,
    
    // User Chosen Password
    @SerializedName("user_password") val userPassword: String,
    
    // File paths returned from upload
    @SerializedName("profile_photo") val profilePhoto: String? = null,
    @SerializedName("document_url") val documentUrl: String? = null
)

// Login Request object matching what PHP expects
data class LoginRequest(
    @SerializedName("id") val id: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String
)

data class ForgotPasswordRequest(
    val role: String,
    val id: String // This serves as email or user ID
)

data class ForgotPasswordResponse(
    val message: String,
    val success: Boolean,
    val otp: String? = null,
    val id: String? = null
)

data class ResetPasswordRequest(
    val id: String,
    val role: String,
    @SerializedName("new_password") val newPassword: String
)

data class UploadResponse(
    val message: String,
    @SerializedName("file_path") val filePath: String?
)
