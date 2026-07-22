<?php
// C:\xampp\htdocs\telemedicine_api\api\admin\users.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';
require_once 'jwt_helper.php';

// Verify JWT
$token = get_bearer_token();
$payload = $token ? verify_jwt($token) : false;

if (!$payload || $payload['role'] !== 'ADMIN') {
    http_response_code(401);
    echo json_encode(array("message" => "Unauthorized access."));
    exit();
}

$query = "SELECT id, name, email, phone, role, status FROM users WHERE role != 'ADMIN' ORDER BY created_at DESC";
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
