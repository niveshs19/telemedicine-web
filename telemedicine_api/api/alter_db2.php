<?php
error_reporting(E_ALL);
ini_set('display_errors', 1);
include_once '../config/database.php';
try {
    $conn->exec("ALTER TABLE consultation_requests ADD COLUMN notes TEXT NULL");
    echo "Added notes\n";
} catch (Exception $e) {
    echo "Error adding notes: " . $e->getMessage() . "\n";
}
try {
    $conn->exec("ALTER TABLE consultation_requests ADD COLUMN prescription TEXT NULL");
    echo "Added prescription\n";
} catch (Exception $e) {
    echo "Error adding prescription: " . $e->getMessage() . "\n";
}
?>
