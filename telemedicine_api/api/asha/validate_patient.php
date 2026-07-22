<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once '../../config/database.php';

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->patientId)) {
    $patientId = htmlspecialchars(strip_tags($data->patientId));

    $userQuery = "SELECT name, age FROM users WHERE id = :pid AND role = 'PATIENT' LIMIT 1";
    $userStmt = $conn->prepare($userQuery);
    $userStmt->bindParam(':pid', $patientId);
    $userStmt->execute();

    if ($userStmt->rowCount() > 0) {
        $userRow = $userStmt->fetch(PDO::FETCH_ASSOC);
        http_response_code(200);
        echo json_encode(array(
            "message" => "Valid patient",
            "name" => $userRow['name'],
            "age" => $userRow['age']
        ));
    } else {
        http_response_code(404);
        echo json_encode(array("message" => "Patient ID not found in database."));
    }
} else {
    http_response_code(400);
    echo json_encode(array("message" => "Patient ID is required."));
}
?>
