<?php
// C:\xampp\htdocs\telemedicine_api\api\patient\request_consultation.php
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

if (!empty($data->patientId) && !empty($data->specialty) && !empty($data->mode)) {
    $patientId = htmlspecialchars(strip_tags($data->patientId));
    $specialty = htmlspecialchars(strip_tags($data->specialty));
    $mode = htmlspecialchars(strip_tags($data->mode)); // Video or Audio

    // In a real app we'd fetch patient name/age here, using mock fallback for prototype API
    $patientName = isset($data->patientName) ? htmlspecialchars(strip_tags($data->patientName)) : "Unknown Patient";
    $patientAge = isset($data->patientAge) ? (int)$data->patientAge : 0;

    // Check if the patient already has an active pending request to prevent duplicates
    $checkQuery = "SELECT id FROM consultation_requests WHERE patient_id = :pid AND status = 'Pending'";
    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(':pid', $patientId);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        $existing = $checkStmt->fetch(PDO::FETCH_ASSOC);
        http_response_code(200);
        echo json_encode(array("message" => "Consultation request already active.", "request_id" => $existing['id']));
        exit;
    }

    // Ensure absolutely unique ID
    $reqId = uniqid("REQ_");

    // Store request in DB
    $query = "INSERT INTO consultation_requests (id, patient_id, patient_name, patient_age, specialty, mode, status) VALUES (:id, :pid, :name, :age, :specialty, :mode, 'Pending')";
    $stmt = $conn->prepare($query);

    $stmt->bindParam(':id', $reqId);
    $stmt->bindParam(':pid', $patientId);
    $stmt->bindParam(':name', $patientName);
    $stmt->bindParam(':age', $patientAge);
    $stmt->bindParam(':specialty', $specialty);
    $stmt->bindParam(':mode', $mode);

    try {
        if ($stmt->execute()) {
            http_response_code(201);
            echo json_encode(array("message" => "Consultation request sent.", "request_id" => $reqId));
        }
        else {
            http_response_code(503);
            echo json_encode(array("message" => "Unable to send request."));
        }
    }
    catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(array("message" => "Error: " . $e->getMessage()));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete request. Patient ID, Speciality, and Mode are required."));
}
?>
