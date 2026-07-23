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

if (!empty($data->email)) {
    $email = htmlspecialchars(strip_tags($data->email));

    $query = "SELECT id, email FROM users WHERE email = :email LIMIT 0,1";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':email', $email);
    $stmt->execute();

    if ($stmt->rowCount() > 0) {
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        
        $userId = $row['id'];
        $otp = rand(100000, 999999);
        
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
            $mail->addAddress($email);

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
            http_response_code(500);
            echo json_encode(array("message" => "Message could not be sent. Mailer Error: {$mail->ErrorInfo}"));
        }
    }
    else {
        http_response_code(404);
        echo json_encode(array("message" => "User Email not found."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "Incomplete data. Email is required."));
}
?>
