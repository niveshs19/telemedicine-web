<?php
// C:\xampp\htdocs\telemedicine_api\api\doctor\update_request_status.php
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

if (!empty($data->request_id) && !empty($data->status)) {
    $requestId = htmlspecialchars(strip_tags($data->request_id));
    $status = htmlspecialchars(strip_tags($data->status));
    $notes = isset($data->notes) ? htmlspecialchars(strip_tags($data->notes)) : "";
    $prescription = isset($data->prescription) ? htmlspecialchars(strip_tags($data->prescription)) : "";

    // 0. Fetch Previous Status before updating
    $prevStatus = "";
    $statusCheckQuery = "SELECT status FROM consultation_requests WHERE id = :id LIMIT 1";
    $statusCheckStmt = $conn->prepare($statusCheckQuery);
    $statusCheckStmt->bindParam(':id', $requestId);
    $statusCheckStmt->execute();
    if ($statusCheckStmt->rowCount() > 0) {
        $prevStatus = $statusCheckStmt->fetchColumn();
    }

    // 1. Update Consultation Request
    $query = "UPDATE consultation_requests SET status = :status, notes = :notes, prescription = :prescription WHERE id = :id";
    $stmt = $conn->prepare($query);

    $stmt->bindParam(':status', $status);
    $stmt->bindParam(':notes', $notes);
    $stmt->bindParam(':prescription', $prescription);
    $stmt->bindParam(':id', $requestId);

    try {
        if ($stmt->execute()) {
            // 2. Fetch Patient Details (Name, Patient ID, Email)
            $reqQuery = "SELECT r.patient_id, r.patient_name, u.email FROM consultation_requests r LEFT JOIN users u ON r.patient_id = u.id WHERE r.id = :id LIMIT 1";
            $reqStmt = $conn->prepare($reqQuery);
            $reqStmt->bindParam(':id', $requestId);
            $reqStmt->execute();
            
            $patientId = "Unknown";
            $patientName = "Patient";
            $patientEmail = "";

            if ($reqStmt->rowCount() > 0) {
                $row = $reqStmt->fetch(PDO::FETCH_ASSOC);
                $patientId = !empty($row['patient_id']) ? $row['patient_id'] : "Unknown";
                $patientName = !empty($row['patient_name']) ? $row['patient_name'] : "Patient";
                $patientEmail = !empty($row['email']) ? $row['email'] : "";
            }

            // If email is directly supplied in payload
            if (!empty($data->email)) {
                $patientEmail = htmlspecialchars(strip_tags($data->email));
            }

            // 3. Auto-Submit Order to Pharmacist if Prescription is provided (Only if Completed & not already submitted)
            if ($status === 'Completed' && !empty($prescription)) {
                try {
                    $conn->exec("ALTER TABLE pharmacy_orders ADD COLUMN email VARCHAR(255) DEFAULT NULL");
                } catch (\Exception $e) {}

                // Deduplication check: Check if pending order already exists for this patient & prescription
                $checkPharm = "SELECT id FROM pharmacy_orders WHERE requester_id = :req AND medicines = :meds AND status = 'Pending' LIMIT 1";
                $checkPharmStmt = $conn->prepare($checkPharm);
                $checkPharmStmt->bindParam(':req', $patientId);
                $checkPharmStmt->bindParam(':meds', $prescription);
                $checkPharmStmt->execute();

                if ($checkPharmStmt->rowCount() == 0) {
                    $orderId = "ORD" . time() . rand(10, 99);
                    $pharmQuery = "INSERT INTO pharmacy_orders (id, patient_name, medicines, requester_id, email, status) VALUES (:id, :name, :meds, :req, :email, 'Pending')";
                    $pharmStmt = $conn->prepare($pharmQuery);
                    $pharmStmt->bindParam(':id', $orderId);
                    $pharmStmt->bindParam(':name', $patientName);
                    $pharmStmt->bindParam(':meds', $prescription);
                    $pharmStmt->bindParam(':req', $patientId);
                    $pharmStmt->bindParam(':email', $patientEmail);
                    $pharmStmt->execute();
                }
            }

            // 4. Return instant HTTP 200 response to client first (sub-millisecond speed)
            ob_start();
            http_response_code(200);
            echo json_encode(array("message" => "Request $status successfully.", "patient_id" => $patientId, "patient_name" => $patientName));
            $size = ob_get_length();
            header("Content-Length: $size");
            header("Connection: close");
            ob_end_flush();
            @ob_flush();
            flush();
            if (function_exists('fastcgi_finish_request')) {
                fastcgi_finish_request();
            }

            // 5. Send Email Notification asynchronously ONLY ONCE when status transitions to Completed
            if ($status === 'Completed' && strtolower($prevStatus) !== 'completed' && !empty($patientEmail)) {
                try {
                    $mail = new PHPMailer(true);
                    $mail->isSMTP();
                    $mail->Host       = 'smtp.gmail.com'; 
                    $mail->SMTPAuth   = true;
                    $mail->Username   = 'kalluruniveshreddy@gmail.com'; 
                    $mail->Password   = 'rbkumzhxgkaxgoxj'; 
                    $mail->SMTPSecure = PHPMailer::ENCRYPTION_SMTPS;
                    $mail->Port       = 465;

                    $mail->setFrom('kalluruniveshreddy@gmail.com', 'Telemedicine Portal');
                    $mail->addAddress($patientEmail);

                    $mail->isHTML(true);
                    $mail->Subject = 'Your Consultation Health Record & Prescription (ID: ' . $patientId . ')';
                    
                    $mail->Body = "<h2>Telemedicine Consultation Medical Record</h2>
                                   <p>Dear <b>$patientName</b> (Patient ID: <b>$patientId</b>),</p>
                                   <p>Your doctor has updated your consultation record with the following details:</p>
                                   <div style='background-color:#f4f7f9; padding:15px; border-radius:8px; margin:15px 0;'>
                                       <p><b>Clinical Notes / Diagnosis:</b><br>" . nl2br($notes) . "</p>
                                       <p><b>Prescribed Medicines:</b><br>" . nl2br($prescription) . "</p>
                                   </div>
                                   <p>Your prescription has also been forwarded directly to the Pharmacist for billing and medicine dispatch.</p>
                                   <br><p>Best regards,<br>Telemedicine Portal Healthcare Team</p>";

                    $mail->send();
                } catch (\Exception $e) {
                    // Ignore mail error in background
                }
            }
        }
        else {
            http_response_code(503);
            echo json_encode(array("message" => "Unable to update request."));
        }
    }
    catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(array("message" => "Error: " . $e->getMessage()));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Request ID and new status are required."));
}
?>
