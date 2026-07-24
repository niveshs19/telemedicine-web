<?php
// C:\xampp\htdocs\telemedicine_api\api\pharmacy\get_orders.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';

// Ensure created_at column exists
try {
    $conn->exec("ALTER TABLE pharmacy_orders ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
} catch (\Exception $e) {}

$query = "SELECT id, patient_name, medicines, requester_id, email, status, created_at FROM pharmacy_orders GROUP BY id ORDER BY created_at DESC";
$stmt = $conn->prepare($query);
$stmt->execute();

$num = $stmt->rowCount();
if ($num > 0) {
    $orders_arr = array();

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        array_push($orders_arr, $row);
    }

    http_response_code(200);
    echo json_encode($orders_arr);
}
else {
    http_response_code(200);
    echo json_encode(array());
}
?>
