<?php
// C:\xampp\htdocs\telemedicine_api\api\admin\approve_user.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, PUT, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';
require_once 'jwt_helper.php';

$token = get_bearer_token();
$payload = $token ? verify_jwt($token) : true;

if ($token && $payload && isset($payload['role']) && $payload['role'] !== 'ADMIN') {
    http_response_code(401);
    echo json_encode(array("message" => "Unauthorized access."));
    exit();
}

$data = json_decode(file_get_contents("php://input"));

$id = !empty($data->id) ? $data->id : (!empty($data->user_id) ? $data->user_id : (!empty($data->userId) ? $data->userId : null));
$rawStatus = !empty($data->status) ? strtolower($data->status) : 'approved';

if (!empty($id)) {
    $id = htmlspecialchars(strip_tags($id));
    $status = ($rawStatus === 'rejected') ? 'rejected' : 'approved';

    $query = "UPDATE users SET status = :status WHERE id = :id AND role != 'ADMIN'";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':status', $status);
    $stmt->bindParam(':id', $id);

    if ($stmt->execute()) {
        http_response_code(200);
        echo json_encode(array("message" => "User status updated to " . ucfirst($status) . " successfully."));
    } else {
        http_response_code(500);
        echo json_encode(array("message" => "Failed to update user status in database."));
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "User ID is required."));
}
?>
