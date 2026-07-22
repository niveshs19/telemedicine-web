<?php
// C:\xampp\htdocs\telemedicine_api\api\patient\get_digital_card.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

// Check if patient ID is provided in query string
$patientId = isset($_GET['id']) ? htmlspecialchars(strip_tags($_GET['id'])) : die();

if (!empty($patientId)) {
    $query = "SELECT id, name, aadhar, phone FROM users WHERE id = :id AND role = 'PATIENT' LIMIT 0,1";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':id', $patientId);
    $stmt->execute();

    if ($stmt->rowCount() > 0) {
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        http_response_code(200);
        // Returns the digital card data
        echo json_encode(array(
            "pid" => $row['id'],
            "name" => $row['name'],
            "aadhar" => substr($row['aadhar'], -4), // Only send last 4 digits for privacy
            "phone" => $row['phone'],
            "qrcode_data" => "PATIENT|" . $row['id'] . "|" . $row['name']
        ));
    }
    else {
        http_response_code(404);
        echo json_encode(array("message" => "Patient not found."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Patient ID is required."));
}
?>
