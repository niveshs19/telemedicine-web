<?php
include 'C:\Users\lenovo\AndroidStudioProjects\TELEMEDICINE4\telemedicine_api\config\database.php';
try {
    $stmt = $conn->query('DESCRIBE consultation_requests');
    print_r($stmt->fetchAll(PDO::FETCH_ASSOC));
} catch(PDOException $e) {
    echo $e->getMessage();
}
?>
