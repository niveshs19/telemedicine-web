<?php
// Debug test: try_insert.php - tests if DB insert works directly
include_once 'config/database.php';

$id = "TEST001";
$role = "DOCTOR";
$name = "Test User";
$phone = "1234567890";
$aadhar = "123456789012";
$address = "Test Address";
$password = password_hash("Pass123", PASSWORD_BCRYPT);
$age = "30";
$gender = NULL;
$doctorType = "General Physician";
$state = NULL;
$district = NULL;

$query = "INSERT INTO users (id, role, name, phone, aadhar, address, password, age, gender, doctor_type, state, district) 
          VALUES (:id, :role, :name, :phone, :aadhar, :address, :password, :age, :gender, :doctor_type, :state, :district)";
$stmt = $conn->prepare($query);

$stmt->bindParam(':id', $id);
$stmt->bindParam(':role', $role);
$stmt->bindParam(':name', $name);
$stmt->bindParam(':phone', $phone);
$stmt->bindParam(':aadhar', $aadhar);
$stmt->bindParam(':address', $address);
$stmt->bindParam(':password', $password);
$stmt->bindParam(':age', $age);
$stmt->bindParam(':gender', $gender);
$stmt->bindParam(':doctor_type', $doctorType);
$stmt->bindParam(':state', $state);
$stmt->bindParam(':district', $district);

try {
    if ($stmt->execute()) {
        echo json_encode(["status" => "SUCCESS", "message" => "Insert worked! Database is correctly set up."]);
    }
    else {
        echo json_encode(["status" => "FAILED", "error" => $stmt->errorInfo()]);
    }
}
catch (PDOException $e) {
    echo json_encode(["status" => "EXCEPTION", "error" => $e->getMessage()]);
}
?>
