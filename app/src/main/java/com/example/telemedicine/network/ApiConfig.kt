package com.example.telemedicine.network

/**
 * Centralized API & Networking Configuration
 * 
 * Updated to latest Wi-Fi IPv4 address: 10.63.49.163
 */
object ApiConfig {
    
    /**
     * Primary Wi-Fi IP address of your host machine running XAMPP / Apache server.
     * Replace with the output of `ipconfig` (IPv4 Address) on your Windows laptop.
     */
    var SERVER_IP: String = "10.220.216.163" 
    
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
     * Dynamic Base URL for assets.
     */
    val IMAGE_BASE_URL: String
        get() = if (SERVER_PORT == 80) {
            "http://$SERVER_IP/telemedicine_api"
        } else {
            "http://$SERVER_IP:$SERVER_PORT/telemedicine_api"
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
