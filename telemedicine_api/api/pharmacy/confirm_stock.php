<?php
// C:\xampp\htdocs\telemedicine_api\api\pharmacy\confirm_stock.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->order_id)) {
    $orderId = htmlspecialchars(strip_tags($data->order_id));

    $query = "UPDATE pharmacy_orders SET status = 'Confirmed' WHERE id = :id";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':id', $orderId);

    if ($stmt->execute()) {
        http_response_code(200);
        echo json_encode(array("message" => "Stock confirmed successfully."));
    }
    else {
        http_response_code(503);
        echo json_encode(array("message" => "Unable to confirm stock."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Order ID is required."));
}
?>
