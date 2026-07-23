<?php
// C:\xampp\htdocs\telemedicine_api\api\admin\get_work_summary.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once '../../config/database.php';

try {
    // 1. Doctor Work Done (Consultations, Notes, Prescriptions)
    $doctorQuery = "SELECT id, patient_id, patient_name, patient_age, specialty, mode, status, notes, prescription 
                    FROM consultation_requests 
                    WHERE status IN ('Accepted', 'Completed') 
                    ORDER BY id DESC";
    $doctorStmt = $conn->prepare($doctorQuery);
    $doctorStmt->execute();
    $doctorWork = $doctorStmt->fetchAll(PDO::FETCH_ASSOC);

    // 2. ASHA Worker Work Done (Health Checks, Appointments Submitted)
    $ashaQuery = "SELECT id, patient_id, patient_name, patient_age, specialty, mode, status, notes as health_report 
                  FROM consultation_requests 
                  WHERE mode LIKE '%ASHA%' OR notes LIKE '%BP%' OR notes LIKE '%Temp%' OR notes LIKE '%Sugar%'
                  ORDER BY id DESC";
    $ashaStmt = $conn->prepare($ashaQuery);
    $ashaStmt->execute();
    $ashaWork = $ashaStmt->fetchAll(PDO::FETCH_ASSOC);

    // 3. Pharmacist Work Done (Orders Processed & Bills Generated)
    $pharmQuery = "SELECT o.id, o.patient_name, o.requester_id, o.medicines, o.status, b.total_amount, b.items_details, b.created_at as billed_at
                   FROM pharmacy_orders o 
                   LEFT JOIN pharmacy_bills b ON o.id = b.order_id 
                   ORDER BY o.id DESC";
    $pharmStmt = $conn->prepare($pharmQuery);
    $pharmStmt->execute();
    $pharmacistWork = $pharmStmt->fetchAll(PDO::FETCH_ASSOC);

    // 4. Registered Patients
    $patientQuery = "SELECT id, name, email, phone, role, status, aadhar, address, age, gender, health_history 
                     FROM users 
                     WHERE role = 'PATIENT' OR role = 'patient' 
                     ORDER BY id DESC";
    $patientStmt = $conn->prepare($patientQuery);
    $patientStmt->execute();
    $registeredPatients = $patientStmt->fetchAll(PDO::FETCH_ASSOC);

    http_response_code(200);
    echo json_encode(array(
        "doctor_work" => $doctorWork,
        "asha_work" => $ashaWork,
        "pharmacist_work" => $pharmacistWork,
        "registered_patients" => $registeredPatients
    ));
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(array("message" => "Error: " . $e->getMessage()));
}
?>
