<?php
// C:\xampp\htdocs\telemedicine_api\api\doctor\get_dashboard_stats.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

$doctorId = isset($_GET['doctor_id']) ? htmlspecialchars(strip_tags($_GET['doctor_id'])) : die();

if (!empty($doctorId)) {
    // In a real application, you'd aggregate real numbers from a history table/logs
    // We simulate fetching patients seen today for this doctor

    // Simulate query for now
    http_response_code(200);
    echo json_encode(array(
        "doctor_id" => $doctorId,
        "patients_seen_today" => rand(0, 5), // Mock data
        "login_time" => "09:00 AM" // Mock data
    ));
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Doctor ID is required."));
}
?>
