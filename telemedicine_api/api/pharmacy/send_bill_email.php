<?php
ignore_user_abort(true);
set_time_limit(120);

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

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->bill_id)) {
    $billId = htmlspecialchars(strip_tags($data->bill_id));

    // Fetch order details
    $query = "SELECT b.items_details, b.total_amount, b.patient_name, o.requester_id, o.email as order_email 
              FROM pharmacy_bills b 
              JOIN pharmacy_orders o ON b.order_id = o.id 
              WHERE b.id = :bid LIMIT 1";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':bid', $billId);
    $stmt->execute();

    if ($stmt->rowCount() == 0) {
        http_response_code(404);
        echo json_encode(array("message" => "Bill not found."));
        exit;
    }

    $row = $stmt->fetch(PDO::FETCH_ASSOC);
    $requesterId = $row['requester_id'];
    $patientName = $row['patient_name'];
    $itemsDetails = $row['items_details'];
    $totalAmount = $row['total_amount'];
    $orderEmail = isset($row['order_email']) ? $row['order_email'] : null;

    $email = null;
    if (!empty($orderEmail)) {
        $email = $orderEmail;
    } else {
        // Fallback Email logic
        $emailQuery = "SELECT email FROM users WHERE id = :rid OR (name = :name AND role = 'PATIENT') LIMIT 1";
        $emailStmt = $conn->prepare($emailQuery);
        $emailStmt->bindParam(':rid', $requesterId);
        $emailStmt->bindParam(':name', $patientName);
        $emailStmt->execute();

        if ($emailStmt->rowCount() > 0) {
            $userRow = $emailStmt->fetch(PDO::FETCH_ASSOC);
            $email = $userRow['email'];
        }
    }
        
        if (!empty($email)) {
            $mail = new PHPMailer(true);
            try {
                $mail->isSMTP();
                $mail->Host       = 'smtp.gmail.com'; 
                $mail->SMTPAuth   = true;
                $mail->Username   = 'kalluruniveshreddy@gmail.com'; 
                $mail->Password   = 'rbkumzhxgkaxgoxj'; 
                $mail->SMTPSecure = PHPMailer::ENCRYPTION_SMTPS;
                $mail->Port       = 465;

                $mail->setFrom('kalluruniveshreddy@gmail.com', 'Telemedicine Pharmacy');
                $mail->addAddress($email);

                $mail->isHTML(true);
                $mail->Subject = 'Pharmacy Bill - ' . $billId;
                
                $mail->Body = "<h2>Telemedicine Pharmacy Digital Bill</h2>
                               <p>Dear <b>$patientName</b>,</p>
                               <p>Your medicine order has been billed. Thank you for choosing us.</p>
                               <p><b>Bill ID:</b> $billId</p>
                               <p><b>Items:</b><br>$itemsDetails</p>
                               <h3>Total Amount: $" . number_format($totalAmount, 2) . "</h3>
                               <br><p>Best regards,<br>City Central Pharmacy</p>";

                $mail->send();
            } catch (\Exception $e) {
                // Ignore email error
            }
        }
    http_response_code(200);
    echo json_encode(array("message" => "Email request processed."));
} else {
    http_response_code(400);
    echo json_encode(array("message" => "Bill ID required."));
}
?>
