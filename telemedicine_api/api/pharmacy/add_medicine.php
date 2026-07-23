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

// Ensure table exists
try {
    $conn->exec("CREATE TABLE IF NOT EXISTS pharmacy_inventory (
        id VARCHAR(50) PRIMARY KEY,
        name VARCHAR(150),
        quantity INT DEFAULT 0,
        price DECIMAL(10,2) DEFAULT 0.00
    )");
} catch (Exception $e) {}

$rawInput = file_get_contents("php://input");
file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " ADD MEDICINE RAW: " . $rawInput . "\n", FILE_APPEND);
$data = json_decode($rawInput);

if (!empty($data->name) && isset($data->quantity) && isset($data->price)) {
    $name = htmlspecialchars(strip_tags($data->name));
    $quantity = (int)$data->quantity;
    $price = (float)$data->price;
    file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " ADD MEDICINE PARSED: name=$name qty=$quantity price=$price\n", FILE_APPEND);

    // Check if medicine already exists
    $checkQuery = "SELECT id, quantity FROM pharmacy_inventory WHERE name = :name LIMIT 1";
    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(':name', $name);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        // Update existing stock
        $row = $checkStmt->fetch(PDO::FETCH_ASSOC);
        $newQuantity = $row['quantity'] + $quantity;
        
        $updateQuery = "UPDATE pharmacy_inventory SET quantity = :qty, price = :price WHERE id = :id";
        $upStmt = $conn->prepare($updateQuery);
        $upStmt->bindParam(':qty', $newQuantity);
        $upStmt->bindParam(':price', $price);
        $upStmt->bindParam(':id', $row['id']);
        
        if ($upStmt->execute()) {
            http_response_code(200);
            echo json_encode(array("message" => "Stock updated successfully."));
        } else {
            http_response_code(503);
            echo json_encode(array("message" => "Unable to update stock."));
        }
    } else {
        // Insert new medicine
        $medId = "MED_" . time() . rand(100, 999);
        $insertQuery = "INSERT INTO pharmacy_inventory (id, name, quantity, price) VALUES (:id, :name, :qty, :price)";
        $inStmt = $conn->prepare($insertQuery);
        $inStmt->bindParam(':id', $medId);
        $inStmt->bindParam(':name', $name);
        $inStmt->bindParam(':qty', $quantity);
        $inStmt->bindParam(':price', $price);
        
        if ($inStmt->execute()) {
            http_response_code(201);
            echo json_encode(array("message" => "Medicine added to inventory successfully."));
        } else {
            http_response_code(503);
            echo json_encode(array("message" => "Unable to add medicine."));
        }
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Name, quantity, and price are required."));
}
?>
