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
use PHPMailer\PHPMailer\PHPMailer;
use PHPMailer\PHPMailer\Exception;

require_once '../Exception.php';
require_once '../PHPMailer.php';
require_once '../SMTP.php';

try {
    $conn->exec("CREATE TABLE IF NOT EXISTS pharmacy_bills (
        id VARCHAR(50) PRIMARY KEY,
        order_id VARCHAR(50),
        patient_name VARCHAR(150),
        items_details TEXT,
        total_amount DECIMAL(10,2) DEFAULT 0.00,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    )");
} catch (\Exception $e) {}

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->order_id) && !empty($data->items)) {
    $orderId = htmlspecialchars(strip_tags($data->order_id));
    $items = $data->items; // array of {id, name, quantity, price}
    
    // Fetch order details
    $orderQuery = "SELECT patient_name, requester_id FROM pharmacy_orders WHERE id = :oid LIMIT 1";
    $orderStmt = $conn->prepare($orderQuery);
    $orderStmt->bindParam(':oid', $orderId);
    $orderStmt->execute();
    
    if ($orderStmt->rowCount() == 0) {
        http_response_code(404);
        echo json_encode(array("message" => "Order not found."));
        exit;
    }
    $orderRow = $orderStmt->fetch(PDO::FETCH_ASSOC);
    $patientName = $orderRow['patient_name'];
    $requesterId = $orderRow['requester_id'];

    try {
        $conn->beginTransaction();
        
        $totalAmount = 0.0;
        $itemsDetails = "";

        foreach ($items as $item) {
            $itemId = htmlspecialchars(strip_tags($item->id));
            $reqQty = (int)$item->quantity;
            $itemPrice = (float)$item->price;

            // Check stock
            $stockQuery = "SELECT quantity, name FROM pharmacy_inventory WHERE id = :id FOR UPDATE";
            $stockStmt = $conn->prepare($stockQuery);
            $stockStmt->bindParam(':id', $itemId);
            $stockStmt->execute();

            if ($stockStmt->rowCount() == 0) {
                throw new \Exception("Item " . $item->name . " not found in inventory.");
            }

            $stockRow = $stockStmt->fetch(PDO::FETCH_ASSOC);
            $currentStock = (int)$stockRow['quantity'];

            if ($currentStock < $reqQty) {
                throw new \Exception("Insufficient stock for " . $stockRow['name'] . ". Available: " . $currentStock);
            }

            // Deduct stock
            $newStock = $currentStock - $reqQty;
            $upQuery = "UPDATE pharmacy_inventory SET quantity = :qty WHERE id = :id";
            $upStmt = $conn->prepare($upQuery);
            $upStmt->bindParam(':qty', $newStock);
            $upStmt->bindParam(':id', $itemId);
            $upStmt->execute();

            $itemTotal = $reqQty * $itemPrice;
            $totalAmount += $itemTotal;
            $itemsDetails .= $stockRow['name'] . " x" . $reqQty . " ($" . number_format($itemTotal, 2) . ")<br>";
        }

        // Create Bill
        $billId = "BILL_" . time() . rand(10,99);
        $billQuery = "INSERT INTO pharmacy_bills (id, order_id, patient_name, items_details, total_amount) VALUES (:id, :oid, :name, :items, :total)";
        $billStmt = $conn->prepare($billQuery);
        $billStmt->bindParam(':id', $billId);
        $billStmt->bindParam(':oid', $orderId);
        $billStmt->bindParam(':name', $patientName);
        $billStmt->bindParam(':items', $itemsDetails);
        $billStmt->bindParam(':total', $totalAmount);
        $billStmt->execute();

        // Update Order Status
        $completeQuery = "UPDATE pharmacy_orders SET status = 'Completed' WHERE id = :id";
        $compStmt = $conn->prepare($completeQuery);
        $compStmt->bindParam(':id', $orderId);
        $compStmt->execute();

        $conn->commit();

        // Email logic moved to send_bill_email.php asynchronously

        http_response_code(201);
        echo json_encode(array("message" => "Bill generated successfully.", "id" => $billId));

    } catch (\Exception $e) {
        $conn->rollBack();
        http_response_code(400);
        echo json_encode(array("message" => $e->getMessage()));
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "Order ID and Items are required."));
}
?>
