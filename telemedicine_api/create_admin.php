<?php
include_once 'config/database.php';

$id = "ADMIN001";
$role = "ADMIN";
$name = "System Admin";
$phone = "1234567890";
$password = password_hash("admin123", PASSWORD_BCRYPT);
$status = "approved"; // Admin must be approved
$email = "admin@telemedicine.com";

$query = "INSERT INTO users (id, role, name, phone, password, status, email) VALUES (:id, :role, :name, :phone, :password, :status, :email)";
$stmt = $conn->prepare($query);
$stmt->bindParam(':id', $id);
$stmt->bindParam(':role', $role);
$stmt->bindParam(':name', $name);
$stmt->bindParam(':phone', $phone);
$stmt->bindParam(':password', $password);
$stmt->bindParam(':status', $status);
$stmt->bindParam(':email', $email);

if($stmt->execute()) {
    echo "Admin user created successfully.";
} else {
    echo "Failed to create admin user.";
}
?>
