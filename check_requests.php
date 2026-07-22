<?php
include_once __DIR__ . '/telemedicine_api/config/database.php';
try {
    $stmt = $conn->prepare("DESCRIBE consultation_requests");
    $stmt->execute();
    $result = $stmt->fetchAll(PDO::FETCH_ASSOC);
    echo "Columns in consultation_requests table:\n";
    foreach ($result as $row) {
        echo "- " . $row['Field'] . " (" . $row['Type'] . ")\n";
    }
} catch (PDOException $e) {
    echo "Error: " . $e->getMessage();
}
?>
