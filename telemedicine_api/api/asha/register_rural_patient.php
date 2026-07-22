<?php
// C:\xampp\htdocs\telemedicine_api\api\asha\register_rural_patient.php
// This might share logic with auth/register.php but allows ASHA to do it on behalf of the patient
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->asha_worker_id) && !empty($data->name) && !empty($data->phone)) {
    $ashaId = htmlspecialchars(strip_tags($data->asha_worker_id));
    $name = htmlspecialchars(strip_tags($data->name));
    $phone = htmlspecialchars(strip_tags($data->phone));
    $aadhar = isset($data->aadhar) ? htmlspecialchars(strip_tags($data->aadhar)) : '';
    $address = isset($data->address) ? htmlspecialchars(strip_tags($data->address)) : '';
    $gender = isset($data->gender) ? htmlspecialchars(strip_tags($data->gender)) : '';
    $state = isset($data->state) ? htmlspecialchars(strip_tags($data->state)) : '';
    $district = isset($data->district) ? htmlspecialchars(strip_tags($data->district)) : '';
    $healthHistory = isset($data->healthHistory) ? htmlspecialchars(strip_tags($data->healthHistory)) : '';

    // Generate unique PID
    $isUnique = false;
    $generatedId = "";
    while (!$isUnique) {
        $generatedId = "PID" . rand(100000, 999999);
        $checkQuery = "SELECT id FROM users WHERE id = :id";
        $checkStmt = $conn->prepare($checkQuery);
        $checkStmt->bindParam(':id', $generatedId);
        $checkStmt->execute();
        if ($checkStmt->rowCount() == 0) {
            $isUnique = true;
        }
    }
    $defaultPassword = password_hash("Pass123", PASSWORD_BCRYPT); // Or a simple 4 digit pin for rural

    $query = "INSERT INTO users (id, role, name, phone, aadhar, address, password) VALUES (:id, 'PATIENT', :name, :phone, :aadhar, :address, :password)";
    $stmt = $conn->prepare($query);

    $stmt->bindParam(':id', $generatedId);
    $stmt->bindParam(':name', $name);
    $stmt->bindParam(':phone', $phone);
    $stmt->bindParam(':aadhar', $aadhar);
    $stmt->bindParam(':address', $address);
    $stmt->bindParam(':password', $defaultPassword);

    try {
        if ($stmt->execute()) {
            // Can optionally store extra patient fields (gender, state, asha_id relation) in a patient_profiles table

            http_response_code(201);
            echo json_encode(array(
                "message" => "Rural patient registered successfully.",
                "pid" => $generatedId,
                "password" => "Pass123"
            ));
        }
        else {
            http_response_code(503);
            echo json_encode(array("message" => "Unable to register patient."));
        }
    }
    catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(array("message" => "Error: " . $e->getMessage()));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. ASHA ID, Patient Name, and Phone are required."));
}
?>
