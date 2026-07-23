<?php
// C:\xampp\htdocs\telemedicine_api\api\patient\check_request_status.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';

if (isset($_GET['request_id'])) {
    $requestId = htmlspecialchars(strip_tags($_GET['request_id']));

    $query = "SELECT status, notes, prescription FROM consultation_requests WHERE id = ? LIMIT 0,1";
    $stmt = $conn->prepare($query);
    $stmt->execute([$requestId]);

    if ($stmt->rowCount() > 0) {
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        http_response_code(200);
        echo json_encode($row);
    } else {
        http_response_code(404);
        echo json_encode(array("message" => "Order not found."));
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "Missing request_id parameter."));
}
?>
