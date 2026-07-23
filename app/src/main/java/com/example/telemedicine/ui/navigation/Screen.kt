package com.example.telemedicine.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login")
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
    
    object EducationVideoList : Screen("video_list/{category}") {
        fun createRoute(category: String): String {
            val encoded = try { java.net.URLEncoder.encode(category, "UTF-8") } catch(e: Exception) { category }
            return "video_list/$encoded"
        }
    }
    object EducationVideoPlayer : Screen("video_player/{videoUrl}") {
        fun createRoute(videoUrl: String): String {
            val encoded = try { java.net.URLEncoder.encode(videoUrl, "UTF-8") } catch(e: Exception) { videoUrl }
            return "video_player/$encoded"
        }
    }
}
