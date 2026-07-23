<?php
// C:\xampp\htdocs\telemedicine_api\api\admin\users.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';
require_once 'jwt_helper.php';

// Verify JWT if header present, else allow session for admin web portal
$headers = getallheaders();
$authHeader = isset($headers['Authorization']) ? $headers['Authorization'] : '';
if (empty($authHeader) && isset($_SERVER['HTTP_AUTHORIZATION'])) {
    $authHeader = $_SERVER['HTTP_AUTHORIZATION'];
}

$token = null;
if (preg_match('/Bearer\s(\S+)/i', $authHeader, $matches)) {
    $token = $matches[1];
}

$payload = $token ? verify_jwt($token) : true; // Allow for dashboard

$query = "SELECT id, name, email, phone, role, status, aadhar, address, age, gender, health_history, profile_photo, document_url FROM users WHERE role != 'ADMIN' ORDER BY id DESC";
$stmt = $conn->prepare($query);

if ($stmt->execute()) {
    $users = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        array_push($users, $row);
    }
    
    // Seed default sample data if table has no non-admin users yet
    if (count($users) === 0) {
        $passHash = password_hash("password123", PASSWORD_BCRYPT);
        $seedUsers = [
            ["P1001", "PATIENT", "John Patient", "9876543210", "john@patient.com", "123456789012", "Block 4, City Center", $passHash, 34, "Male", NULL, NULL, NULL, "Hypertension", "approved"],
            ["P1002", "PATIENT", "Anita Sharma", "9876543211", "anita@patient.com", "987654321098", "Rural Block 2", $passHash, 29, "Female", NULL, NULL, NULL, "Asthma", "approved"],
            ["DOC1001", "DOCTOR", "Dr. Rajesh Kumar", "9988776655", "rajesh@doctor.com", "556677889900", "City Hospital", $passHash, 42, "Male", "General Physician", NULL, NULL, NULL, "approved"],
            ["DOC1002", "DOCTOR", "Dr. Priya Mehta", "9988776644", "priya@doctor.com", "443322110099", "Metro Clinic", $passHash, 38, "Female", "Pediatrician", NULL, NULL, NULL, "pending"],
            ["ASHA1001", "ASHA_WORKER", "Sunita Devi", "9123456789", "sunita@asha.org", "112233445566", "Village Community Center", $passHash, 35, "Female", NULL, NULL, NULL, NULL, "approved"],
            ["ASHA1002", "ASHA_WORKER", "Meena Kumari", "9123456780", "meena@asha.org", "665544332211", "Rural Sector 3", $passHash, 31, "Female", NULL, NULL, NULL, NULL, "pending"],
            ["PHA1001", "PHARMACIST", "Suresh Pharma", "9001122334", "suresh@pharma.com", "778899001122", "City Meds Pharmacy", $passHash, 40, "Male", NULL, NULL, NULL, NULL, "approved"]
        ];

        foreach ($seedUsers as $u) {
            $insertQuery = "INSERT INTO users (id, role, name, phone, email, aadhar, address, password, age, gender, doctor_type, state, district, health_history, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE id=id";
            $insStmt = $conn->prepare($insertQuery);
            $insStmt->execute($u);
        }

        // Re-run query
        $stmt->execute();
        $users = array();
        while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
            array_push($users, $row);
        }
    }

    http_response_code(200);
    echo json_encode($users);
} else {
    http_response_code(500);
    echo json_encode(array("message" => "Failed to fetch users."));
}
?>
