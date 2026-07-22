package com.example.telemedicine.network

/**
 * Centralized API & Networking Configuration
 * 
 * Change [SERVER_IP] to your laptop's current local Wi-Fi IP address (e.g., "192.168.1.100").
 * This single change updates all REST API endpoints, image upload/download URLs, and network calls
 * across the entire application without needing a USB cable connection or ADB port forwarding.
 */
object ApiConfig {
    
    /**
     * Primary Wi-Fi IP address of your host machine running XAMPP / Apache server.
     * Replace with the output of `ipconfig` (IPv4 Address) on your Windows laptop.
     */
    var SERVER_IP: String = "192.168.1.100" // Set your Wi-Fi IPv4 address here
    
    /**
     * Apache web server HTTP port (Default XAMPP port is 80).
     */
    var SERVER_PORT: Int = 80

    /**
     * Base path for the PHP backend REST API endpoints.
     */
    private const val API_SUBPATH = "telemedicine_api/api/"

    /**
     * Dynamic Base URL for Retrofit REST API calls.
     */
    val BASE_URL: String
        get() = if (SERVER_PORT == 80) {
            "http://$SERVER_IP/$API_SUBPATH"
        } else {
            "http://$SERVER_IP:$SERVER_PORT/$API_SUBPATH"
        }

    /**
     * Dynamic Base URL for uploading & downloading image assets, prescriptions, and certificates.
     */
    val IMAGE_BASE_URL: String
        get() = if (SERVER_PORT == 80) {
            "http://$SERVER_IP"
        } else {
            "http://$SERVER_IP:$SERVER_PORT"
        }

    /**
     * Network request connection timeout in seconds.
     */
    const val CONNECT_TIMEOUT_SECONDS: Long = 30L

    /**
     * Network request read timeout in seconds.
     */
    const val READ_TIMEOUT_SECONDS: Long = 30L
    
    /**
     * Helper method to update host server IP at runtime if needed.
     */
    fun updateServerIp(newIp: String) {
        SERVER_IP = newIp.trim()
        ApiClient.resetClient()
    }
}
