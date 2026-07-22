<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->patientId)) {
    $patientId = htmlspecialchars(strip_tags($data->patientId));
    $symptoms = isset($data->symptoms) ? htmlspecialchars(strip_tags($data->symptoms)) : "N/A";
    $temp = isset($data->temp) ? htmlspecialchars(strip_tags($data->temp)) : "N/A";
    $bp = isset($data->bp) ? htmlspecialchars(strip_tags($data->bp)) : "N/A";
    $sugar = isset($data->sugar) ? htmlspecialchars(strip_tags($data->sugar)) : "N/A";
    
    // Check if the patient already has an active pending request
    $checkQuery = "SELECT id FROM consultation_requests WHERE patient_id = :pid AND status = 'Pending'";
    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(':pid', $patientId);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        $existing = $checkStmt->fetch(PDO::FETCH_ASSOC);
        http_response_code(200);
        echo json_encode(array("message" => "An active appointment request already exists for this patient.", "request_id" => $existing['id']));
        exit;
    }

    // Lookup Patient Details
    $userQuery = "SELECT name, age FROM users WHERE id = :pid LIMIT 1";
    $userStmt = $conn->prepare($userQuery);
    $userStmt->bindParam(':pid', $patientId);
    $userStmt->execute();

    if ($userStmt->rowCount() > 0) {
        $userRow = $userStmt->fetch(PDO::FETCH_ASSOC);
        $patientName = $userRow['name'];
        $patientAge = !empty($userRow['age']) ? (int)$userRow['age'] : 0;

        $reqId = uniqid("REQ_");
        
        $notes = "ASHA Checkup Vitals:\n";
        $notes .= "Symptoms: " . $symptoms . "\n";
        $notes .= "Temp: " . $temp . " °F\n";
        $notes .= "BP: " . $bp . "\n";
        $notes .= "Sugar: " . $sugar;

        $specialty = "General";
        $mode = isset($data->callType) ? htmlspecialchars(strip_tags($data->callType)) : "ASHA Video"; // Use callType from request

        $query = "INSERT INTO consultation_requests (id, patient_id, patient_name, patient_age, specialty, mode, status, notes) 
                  VALUES (:id, :pid, :name, :age, :specialty, :mode, 'Pending', :notes)";
        $stmt = $conn->prepare($query);

        $stmt->bindParam(':id', $reqId);
        $stmt->bindParam(':pid', $patientId);
        $stmt->bindParam(':name', $patientName);
        $stmt->bindParam(':age', $patientAge);
        $stmt->bindParam(':specialty', $specialty);
        $stmt->bindParam(':mode', $mode);
        $stmt->bindParam(':notes', $notes);

        try {
            if ($stmt->execute()) {
                http_response_code(201);
                echo json_encode(array("message" => "Appointment booked successfully.", "request_id" => $reqId));
            } else {
                http_response_code(503);
                echo json_encode(array("message" => "Unable to process appointment routing."));
            }
        } catch (PDOException $e) {
            http_response_code(500);
            echo json_encode(array("message" => "Error: " . $e->getMessage()));
        }

    } else {
        http_response_code(404);
        echo json_encode(array("message" => "Patient ID not found in database."));
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete details. Patient ID is required."));
}
?>
