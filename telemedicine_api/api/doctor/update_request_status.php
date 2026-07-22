<?php
// C:\xampp\htdocs\telemedicine_api\api\doctor\update_request_status.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->request_id) && !empty($data->status)) {
    $requestId = htmlspecialchars(strip_tags($data->request_id));
    $status = htmlspecialchars(strip_tags($data->status)); // "Accepted" or "Declined"
    $notes = isset($data->notes) ? htmlspecialchars(strip_tags($data->notes)) : "";
    $prescription = isset($data->prescription) ? htmlspecialchars(strip_tags($data->prescription)) : "";

    $query = "UPDATE consultation_requests SET status = :status, notes = :notes, prescription = :prescription WHERE id = :id";
    $stmt = $conn->prepare($query);

    $stmt->bindParam(':status', $status);
    $stmt->bindParam(':notes', $notes);
    $stmt->bindParam(':prescription', $prescription);
    $stmt->bindParam(':id', $requestId);

    try {
        if ($stmt->execute()) {
            http_response_code(200);
            echo json_encode(array("message" => "Request $status successfully."));
        }
        else {
            http_response_code(503);
            echo json_encode(array("message" => "Unable to update request."));
        }
    }
    catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(array("message" => "Error: " . $e->getMessage()));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Request ID and new status are required."));
}
?>
