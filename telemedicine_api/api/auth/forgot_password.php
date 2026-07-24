<?php
// C:\xampp\htdocs\telemedicine_api\api\auth\forgot_password.php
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

// Accept both 'email' (web) and 'id' (Android app) fields
$inputValue = '';
if (!empty($data->email)) {
    $inputValue = $data->email;
} elseif (!empty($data->id)) {
    $inputValue = $data->id;
}

if (!empty($inputValue)) {
    $email = htmlspecialchars(strip_tags($inputValue));

    // Search by both email AND user ID so existing users (whose email was not stored) can still recover
    $query = "SELECT id, email FROM users WHERE email = :email OR id = :id LIMIT 0,1";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':email', $email);
    $stmt->bindParam(':id', $email);
    $stmt->execute();

    if ($stmt->rowCount() > 0) {
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        
        $userId = $row['id'];
        $userEmail = $row['email'];
        $otp = rand(100000, 999999);
        
        // If the user has a valid email, send OTP via email
        if (!empty($userEmail) && filter_var($userEmail, FILTER_VALIDATE_EMAIL)) {
            $mail = new PHPMailer(true);

            try {
                // Server settings
                $mail->isSMTP();
                $mail->Host       = 'smtp.gmail.com'; 
                $mail->SMTPAuth   = true;
                $mail->Username   = 'kalluruniveshreddy@gmail.com'; 
                $mail->Password   = 'rbkumzhxgkaxgoxj'; 
                $mail->SMTPSecure = PHPMailer::ENCRYPTION_SMTPS;
                $mail->Port       = 465;

                // Recipients
                $mail->setFrom('kalluruniveshreddy@gmail.com', 'Telemedicine App');
                $mail->addAddress($userEmail);

                // Content
                $mail->isHTML(true);
                $mail->Subject = 'Telemedicine Password Reset OTP';
                $mail->Body    = "Your OTP for password reset is: <b>$otp</b>";

                $mail->send();
                
                http_response_code(200);
                echo json_encode(array(
                    "message" => "OTP sent successfully to email.",
                    "otp" => (string)$otp,
                    "id" => $userId
                ));
            } catch (Exception $e) {
                // Email failed but still return OTP so user can proceed
                http_response_code(200);
                echo json_encode(array(
                    "message" => "OTP generated (email delivery failed, use the OTP shown).",
                    "otp" => (string)$otp,
                    "id" => $userId
                ));
            }
        } else {
            // User found but has no valid email stored — return OTP directly so they can still reset
            http_response_code(200);
            echo json_encode(array(
                "message" => "User found. OTP generated (email not available on file).",
                "otp" => (string)$otp,
                "id" => $userId
            ));
        }
    }
    else {
        http_response_code(200);
        echo json_encode(array("message" => "User Email/ID not found. Please check and try again."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Email or ID is required."));
}
?>
