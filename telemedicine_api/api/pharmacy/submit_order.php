<?php
// C:\xampp\htdocs\telemedicine_api\api\pharmacy\submit_order.php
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

if (!empty($data->medicines)) {
    $requesterId = isset($data->requester_id) && !empty($data->requester_id) ? htmlspecialchars(strip_tags($data->requester_id)) : 'Unknown PID';
    $patientName = isset($data->patient_name) && !empty($data->patient_name) ? htmlspecialchars(strip_tags($data->patient_name)) : "Patient (" . $requesterId . ")";
    $medicines = htmlspecialchars(strip_tags($data->medicines));
    $rawEmail = isset($data->email) ? trim(strip_tags($data->email)) : '';
    $email = ($rawEmail === 'unknown@patient.com') ? '' : htmlspecialchars($rawEmail);

    try {
        $conn->exec("ALTER TABLE pharmacy_orders ADD COLUMN email VARCHAR(255) DEFAULT NULL");
    } catch (\Exception $e) {}

    // Deduplication check: Do not insert duplicate pending order for the same patient and medicines
    $checkQuery = "SELECT id FROM pharmacy_orders WHERE requester_id = :req AND medicines = :meds AND status = 'Pending' LIMIT 1";
    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(':req', $requesterId);
    $checkStmt->bindParam(':meds', $medicines);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        $existing = $checkStmt->fetch(PDO::FETCH_ASSOC);
        http_response_code(200);
        echo json_encode(array("message" => "Pharmacy order already exists.", "order_id" => $existing['id']));
        exit();
    }

    $orderId = "ORD" . time() . rand(10, 99);

    $query = "INSERT INTO pharmacy_orders (id, patient_name, medicines, requester_id, email, status) VALUES (:id, :name, :meds, :req, :email, 'Pending')";
    $stmt = $conn->prepare($query);

    $stmt->bindParam(':id', $orderId);
    $stmt->bindParam(':name', $patientName);
    $stmt->bindParam(':meds', $medicines);
    $stmt->bindParam(':req', $requesterId);
    $stmt->bindParam(':email', $email);

    if ($stmt->execute()) {
        http_response_code(201);
        echo json_encode(array("message" => "Pharmacy order submitted successfully.", "order_id" => $orderId));
    }
    else {
        http_response_code(503);
        echo json_encode(array("message" => "Unable to submit pharmacy order."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Medicines are required."));
}
?>
