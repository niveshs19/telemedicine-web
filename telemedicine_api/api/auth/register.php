<?php
// C:\xampp\htdocs\telemedicine_api\api\auth\register.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

// Handle CORS preflight OPTIONS request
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

// Always return HTTP 200 so Retrofit can read response.body()
http_response_code(200);

// Read the raw JSON body from the request
$rawInput = file_get_contents("php://input");
$data = json_decode($rawInput);

// Log to file for debugging (remove in production)
file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " RAW: " . $rawInput . "\n", FILE_APPEND);

if (!empty($data->role) && !empty($data->name) && !empty($data->phone)) {
    $role = htmlspecialchars(strip_tags($data->role));
    $name = htmlspecialchars(strip_tags($data->name));
    $phone = htmlspecialchars(strip_tags($data->phone));
    $email = isset($data->email) ? htmlspecialchars(strip_tags($data->email)) : '';
    $aadhar = isset($data->aadhar) ? htmlspecialchars(strip_tags($data->aadhar)) : '';
    $address = isset($data->address) ? htmlspecialchars(strip_tags($data->address)) : '';
    $age = isset($data->age) ? htmlspecialchars(strip_tags($data->age)) : NULL;
    $gender = isset($data->gender) ? htmlspecialchars(strip_tags($data->gender)) : NULL;
    $doctorType = isset($data->doctor_type) ? htmlspecialchars(strip_tags($data->doctor_type)) : NULL;
    $state = isset($data->state) ? htmlspecialchars(strip_tags($data->state)) : NULL;
    $district = isset($data->district) ? htmlspecialchars(strip_tags($data->district)) : NULL;
    $healthHistory = isset($data->health_history) ? htmlspecialchars(strip_tags($data->health_history)) : NULL;

    // Server-generated unique ID based on role
    $isUnique = false;
    $generatedId = "";
    while (!$isUnique) {
        $prefix = "TM";
        if ($role === 'PATIENT') {
            $prefix = 'PID';
        } elseif ($role === 'DOCTOR') {
            $prefix = 'DOC';
        } elseif ($role === 'ASHA_WORKER') {
            $prefix = 'ASHA';
        } elseif ($role === 'PHARMACIST') {
            $prefix = 'PHA';
        }

        $generatedId = $prefix . rand(100000, 999999);

        // Check for duplicate ID
        $checkQuery = "SELECT id FROM users WHERE id = :id";
        $checkStmt = $conn->prepare($checkQuery);
        $checkStmt->bindParam(':id', $generatedId);
        $checkStmt->execute();

        if ($checkStmt->rowCount() == 0) {
            $isUnique = true;
        }
    }

    // Use password provided by the user
    $userPassword = isset($data->user_password) ? $data->user_password : '';
    $hashedPassword = password_hash($userPassword, PASSWORD_BCRYPT);

    $profilePhoto = isset($data->profile_photo) ? htmlspecialchars(strip_tags($data->profile_photo)) : NULL;
    $documentUrl = isset($data->document_url) ? htmlspecialchars(strip_tags($data->document_url)) : NULL;

    $query = "INSERT INTO users (id, role, name, phone, email, aadhar, address, password, age, gender, doctor_type, state, district, health_history, profile_photo, document_url) 
              VALUES (:id, :role, :name, :phone, :email, :aadhar, :address, :password, :age, :gender, :doctor_type, :state, :district, :health_history, :profile_photo, :document_url)";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':id', $generatedId);
    $stmt->bindParam(':role', $role);
    $stmt->bindParam(':name', $name);
    $stmt->bindParam(':phone', $phone);
    $stmt->bindParam(':email', $email);
    $stmt->bindParam(':aadhar', $aadhar);
    $stmt->bindParam(':address', $address);
    $stmt->bindParam(':password', $hashedPassword);
    $stmt->bindParam(':age', $age);
    $stmt->bindParam(':gender', $gender);
    $stmt->bindParam(':doctor_type', $doctorType);
    $stmt->bindParam(':state', $state);
    $stmt->bindParam(':district', $district);
    $stmt->bindParam(':health_history', $healthHistory);
    $stmt->bindParam(':profile_photo', $profilePhoto);
    $stmt->bindParam(':document_url', $documentUrl);

    try {
        if ($stmt->execute()) {
            file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " SUCCESS: Inserted $generatedId\n", FILE_APPEND);
            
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

                    $mail->setFrom('kalluruniveshreddy@gmail.com', 'Telemedicine App');
                    $mail->addAddress($email);

                    $mail->isHTML(true);
                    $mail->Subject = 'Registration Successful - Your Login Details';
                    
                    $mail->Body    = "Hello <b>$name</b>,<br><br>Welcome to the Telemedicine App! Your registration was successful.<br><br>Your Login Details:<br>User ID: <b>$generatedId</b><br>Password: <b>$userPassword</b><br><br>Please keep this information safe. You can now use these credentials to log in.<br><br>Best regards,<br>Telemedicine Team";

                    if ($mail->send()) {
                        file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " EMAIL SUCCESS FOR: $email\n", FILE_APPEND);
                    }
                } catch (\Exception $e) {
                    file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " EMAIL FAILED: " . $e->getMessage() . "\n", FILE_APPEND);
                }
            }

            echo json_encode(["message" => "User registered successfully.", "id" => $generatedId, "password" => "hidden"]);
        }
        else {
            $err = $stmt->errorInfo();
            file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " STMT FAILED: " . json_encode($err) . "\n", FILE_APPEND);
            echo json_encode(["message" => "Unable to register user. Error: " . $err[2]]);
        }
    }
    catch (PDOException $e) {
        file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " EXCEPTION: " . $e->getMessage() . "\n", FILE_APPEND);
        echo json_encode(["message" => "Database error: " . $e->getMessage()]);
    }
}
else {
    file_put_contents(__DIR__ . '/../../debug_log.txt', date('Y-m-d H:i:s') . " MISSING DATA - data: " . json_encode($data) . "\n", FILE_APPEND);
    echo json_encode(["message" => "Incomplete data. Role, name, and phone are required."]);
}
?>
