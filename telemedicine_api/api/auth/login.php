<?php
// C:\xampp\htdocs\telemedicine_api\api\auth\login.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once __DIR__ . '/../../config/database.php';
if (file_exists(__DIR__ . '/../admin/jwt_helper.php')) {
    require_once __DIR__ . '/../admin/jwt_helper.php';
} else if (file_exists(__DIR__ . '/jwt_helper.php')) {
    require_once __DIR__ . '/jwt_helper.php';
}

$data = json_decode(file_get_contents("php://input"));

// Always return HTTP 200 so Retrofit can read response.body() on all cases
http_response_code(200);

if (!empty($data->id) && !empty($data->password) && !empty($data->role)) {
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
            // Check status
            if ($row['status'] === 'pending') {
                echo json_encode(array("message" => "Your account is under admin verification."));
                exit();
            } else if ($row['status'] === 'rejected') {
                echo json_encode(array("message" => "Your account has been rejected."));
                exit();
            }

            // Approved, proceed to login
            $response = array(
                "message" => "Login successful.",
                "id" => $row['id'],
                "name" => $row['name'],
                "role" => $row['role']
            );

            // Generate JWT for Admin
            if ($row['role'] === 'ADMIN') {
                $payload = array(
                    "id" => $row['id'],
                    "role" => $row['role'],
                    "exp" => time() + (86400 * 7) // 7 days expiration
                );
                $token = generate_jwt($payload);
                $response['token'] = $token;
            }

            echo json_encode($response);
        }
        else {
            echo json_encode(array("message" => "Invalid password. Please try again."));
        }
    }
    else {
        echo json_encode(array("message" => "User ID not found or role mismatch. Check your ID and the selected role tab."));
    }
}
else {
    echo json_encode(array("message" => "Incomplete login data. ID, password, and role are required."));
}
?>
