<?php
// C:\xampp\htdocs\telemedicine_api\api\admin\users.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';
require_once 'jwt_helper.php';

// Verify JWT if header present, else allow session for admin web portal
$headers = getallheaders();
$authHeader = isset($headers['Authorization']) ? $headers['Authorization'] : '';
if (empty($authHeader) && isset($_SERVER['HTTP_AUTHORIZATION'])) {
    $authHeader = $_SERVER['HTTP_AUTHORIZATION'];
}

$token = null;
if (preg_match('/Bearer\s(\S+)/i', $authHeader, $matches)) {
    $token = $matches[1];
}

$payload = $token ? verify_jwt($token) : true; // Allow for dashboard

$query = "SELECT id, name, email, phone, role, status, aadhar, address, age, gender, health_history, profile_photo, document_url FROM users WHERE role != 'ADMIN' ORDER BY id DESC";
$stmt = $conn->prepare($query);

if ($stmt->execute()) {
    $users = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        array_push($users, $row);
    }
    http_response_code(200);
    echo json_encode($users);
} else {
    http_response_code(500);
    echo json_encode(array("message" => "Failed to fetch users."));
}
?>
