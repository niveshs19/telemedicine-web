package com.example.telemedicine.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login/{role}") {
        fun createRoute(role: String) = "login/$role"
    }
    object ForgotPassword : Screen("forgot_password")
    object RegisterPatient : Screen("register_patient")
    object RegisterDoctor : Screen("register_doctor")
    object RegisterAsha : Screen("register_asha")
    object RegisterPharmacist : Screen("register_pharmacist")
    
    object PatientDashboard : Screen("patient_dashboard")
    object DoctorDashboard : Screen("doctor_dashboard")
    object AshaDashboard : Screen("asha_dashboard")
    object PharmacistDashboard : Screen("pharmacist_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
    
    object WaitingArea : Screen("waiting_area")
    object Consultation : Screen("consultation")
    object SendMedicine : Screen("send_medicine")
    
    // Video Education
    object EducationVideoList : Screen("education_video_list/{category}") {
        fun createRoute(category: String) = "education_video_list/$category"
    }
    object EducationVideoPlayer : Screen("education_video_player/{videoUrl}") {
        fun createRoute(videoUrl: String): String {
            val encodedUrl = java.net.URLEncoder.encode(videoUrl, java.nio.charset.StandardCharsets.UTF_8.toString())
            return "education_video_player/$encodedUrl"
        }
    }
}
