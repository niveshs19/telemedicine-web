<?php
// C:\xampp\htdocs\telemedicine_api\api\asha\submit_health_report.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->patient_id) && !empty($data->asha_worker_id) && isset($data->symptoms)) {
    $patientId = htmlspecialchars(strip_tags($data->patient_id));
    $ashaId = htmlspecialchars(strip_tags($data->asha_worker_id));
    $symptoms = htmlspecialchars(strip_tags($data->symptoms));
    $temp = isset($data->temperature) ? htmlspecialchars(strip_tags($data->temperature)) : null;
    $bp = isset($data->bp) ? htmlspecialchars(strip_tags($data->bp)) : null;
    $sugar = isset($data->sugar) ? htmlspecialchars(strip_tags($data->sugar)) : null;

    $query = "INSERT INTO health_reports (patient_id, asha_id, symptoms, temperature, bp, sugar) VALUES (:pid, :aid, :symptoms, :temp, :bp, :sugar)";
    $stmt = $conn->prepare($query);

    $stmt->bindParam(':pid', $patientId);
    $stmt->bindParam(':aid', $ashaId);
    $stmt->bindParam(':symptoms', $symptoms);
    $stmt->bindParam(':temp', $temp);
    $stmt->bindParam(':bp', $bp);
    $stmt->bindParam(':sugar', $sugar);

    if ($stmt->execute()) {
        http_response_code(201);
        echo json_encode(array("message" => "Health report submitted successfully."));
    }
    else {
        http_response_code(503);
        echo json_encode(array("message" => "Unable to submit health report."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Patient ID, ASHA Worker ID, and Symptoms are required."));
}
?>
