<?php
include_once __DIR__ . '/telemedicine_api/config/database.php';
try {
    $stmt = $conn->prepare("ALTER TABLE users Add COLUMN health_history TEXT DEFAULT NULL");
    if($stmt->execute()) {
        echo "Column health_history added successfully.\n";
    }
} catch (PDOException $e) {
    echo "Error: " . $e->getMessage();
}
?>
