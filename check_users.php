<?php
$data = json_decode(json_encode([
    'id' => 'ADMIN-002',
    'password' => 'admin123',
    'role' => 'ADMIN'
]));
include_once __DIR__ . '/telemedicine_api/config/database.php';
$id = htmlspecialchars(strip_tags($data->id));
$role = htmlspecialchars(strip_tags($data->role));
$password = $data->password;

$query = "SELECT id, name, password, role, status FROM users WHERE (id = :id OR email = :id) AND role = :role LIMIT 0,1";
$stmt = $conn->prepare($query);
$stmt->bindParam(':id', $id);
$stmt->bindParam(':role', $role);
$stmt->execute();
if ($stmt->rowCount() > 0) {
    $row = $stmt->fetch(PDO::FETCH_ASSOC);
    if (password_verify($password, $row['password'])) {
        echo "LOGIN SUCCESSFUL! Welcome Admin " . $row['name'] . " (ID: " . $row['id'] . ")\n";
    } else {
        echo "Password mismatch!\n";
    }
} else {
    echo "User not found!\n";
}
?>
