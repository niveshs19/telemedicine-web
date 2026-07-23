<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';

try {
    $conn->exec("CREATE TABLE IF NOT EXISTS pharmacy_inventory (
        id VARCHAR(50) PRIMARY KEY,
        name VARCHAR(150),
        quantity INT DEFAULT 0,
        price DECIMAL(10,2) DEFAULT 0.00
    )");
} catch (Exception $e) {}

$query = "SELECT id, name, quantity, price FROM pharmacy_inventory ORDER BY name ASC";
$stmt = $conn->prepare($query);
$stmt->execute();

$num = $stmt->rowCount();

if ($num > 0) {
    $inventory_arr = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        array_push($inventory_arr, $row);
    }
    http_response_code(200);
    echo json_encode($inventory_arr);
} else {
    http_response_code(200);
    echo json_encode(array());
}
?>
