<?php
// C:\xampp\htdocs\telemedicine_api\api\admin\approve.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: PUT");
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

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->id)) {
    $id = htmlspecialchars(strip_tags($data->id));

    $query = "UPDATE users SET status = 'approved' WHERE id = :id AND role != 'ADMIN'";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':id', $id);

    if ($stmt->execute()) {
        http_response_code(200);
        echo json_encode(array("message" => "User approved successfully."));
    } else {
        http_response_code(500);
        echo json_encode(array("message" => "Failed to approve user."));
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "User ID is required."));
}
?>
