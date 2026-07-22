<?php
// test_register.php - simulates what Android sends to register.php
include_once 'config/database.php';

// Simulate the JSON Android sends
$simulatedInput = json_encode([
    "role" => "DOCTOR",
    "name" => "Test Doctor2",
    "phone" => "9111222333",
    "aadhar" => "111222333444",
    "address" => "123 Test Road",
    "age" => "35",
    "doctor_type" => "Cardiologist"
]);

$data = json_decode($simulatedInput);

if (!empty($data->role) && !empty($data->name) && !empty($data->phone)) {
    $role = htmlspecialchars(strip_tags($data->role));
    $name = htmlspecialchars(strip_tags($data->name));
    $phone = htmlspecialchars(strip_tags($data->phone));
    $aadhar = isset($data->aadhar) ? htmlspecialchars(strip_tags($data->aadhar)) : '';
    $address = isset($data->address) ? htmlspecialchars(strip_tags($data->address)) : '';
    $age = isset($data->age) ? htmlspecialchars(strip_tags($data->age)) : NULL;
    $gender = isset($data->gender) ? htmlspecialchars(strip_tags($data->gender)) : NULL;
    $doctorType = isset($data->doctor_type) ? htmlspecialchars($data->doctor_type) : NULL;
    $state = isset($data->state) ? htmlspecialchars(strip_tags($data->state)) : NULL;
    $district = isset($data->district) ? htmlspecialchars(strip_tags($data->district)) : NULL;

    $prefix = ($role === 'PATIENT') ? 'PID' : 'TM';
    $generatedId = $prefix . rand(100000, 999999);
    $defaultPass = password_hash("Pass123", PASSWORD_BCRYPT);

    $query = "INSERT INTO users (id, role, name, phone, aadhar, address, password, age, gender, doctor_type, state, district) 
              VALUES (:id, :role, :name, :phone, :aadhar, :address, :password, :age, :gender, :doctor_type, :state, :district)";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':id', $generatedId);
    $stmt->bindParam(':role', $role);
    $stmt->bindParam(':name', $name);
    $stmt->bindParam(':phone', $phone);
    $stmt->bindParam(':aadhar', $aadhar);
    $stmt->bindParam(':address', $address);
    $stmt->bindParam(':password', $defaultPass);
    $stmt->bindParam(':age', $age);
    $stmt->bindParam(':gender', $gender);
    $stmt->bindParam(':doctor_type', $doctorType);
    $stmt->bindParam(':state', $state);
    $stmt->bindParam(':district', $district);

    try {
        if ($stmt->execute()) {
            echo json_encode(["status" => "SUCCESS", "id" => $generatedId, "message" => "Registered successfully."]);
        }
        else {
            echo json_encode(["status" => "FAILED", "errorInfo" => $stmt->errorInfo()]);
        }
    }
    catch (PDOException $e) {
        echo json_encode(["status" => "EXCEPTION", "error" => $e->getMessage()]);
    }
}
else {
    echo json_encode(["status" => "MISSING_DATA", "message" => "role/name/phone is empty"]);
}
?>
