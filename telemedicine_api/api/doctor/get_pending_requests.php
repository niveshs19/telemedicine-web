<?php
// C:\xampp\htdocs\telemedicine_api\api\doctor\get_pending_requests.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';

// In a real app we would filter by the logged-in doctor's assigned specialty
// For this API, we can either pass 'specialty' in GET to filter, or return all pending

$specialtyFilter = isset($_GET['specialty']) ? $_GET['specialty'] : null;

if ($specialtyFilter) {
    $query = "SELECT id, patient_id, patient_name, patient_age, specialty, mode FROM consultation_requests WHERE status = 'Pending' AND specialty = :specialty ORDER BY id ASC";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(':specialty', $specialtyFilter);
}
else {
    $query = "SELECT id, patient_id, patient_name, patient_age, specialty, mode FROM consultation_requests WHERE status = 'Pending' ORDER BY id ASC";
    $stmt = $conn->prepare($query);
}

$stmt->execute();

$num = $stmt->rowCount();
if ($num > 0) {
    $requests_arr = array();

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        array_push($requests_arr, $row);
    }

    http_response_code(200);
    echo json_encode($requests_arr);
}
else {
    http_response_code(200); // 200 OK but empty list
    echo json_encode(array());
}
?>
