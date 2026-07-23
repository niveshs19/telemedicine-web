<?php
// C:\xampp\htdocs\telemedicine_api\api\upload_document.php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$target_dir = "../uploads/";

if (!file_exists($target_dir)) {
    mkdir($target_dir, 0777, true);
}

if (isset($_FILES["file"])) {
    $file_extension = pathinfo($_FILES["file"]["name"], PATHINFO_EXTENSION);
    // Generate unique name to prevent overwriting
    $new_filename = uniqid("DOC_") . '.' . $file_extension;
    $target_file = $target_dir . $new_filename;

    // Check file size (e.g., limit to 5MB)
    if ($_FILES["file"]["size"] > 5000000) {
        http_response_code(400);
        echo json_encode(array("message" => "Sorry, your file is too large. Max size 5MB."));
        exit();
    }

    // Allow certain file formats
    $allowed_extensions = array("jpg", "jpeg", "png", "pdf");
    if (!in_array(strtolower($file_extension), $allowed_extensions)) {
        http_response_code(400);
        echo json_encode(array("message" => "Sorry, only JPG, JPEG, PNG & PDF files are allowed."));
        exit();
    }

    if (move_uploaded_file($_FILES["file"]["tmp_name"], $target_file)) {
        http_response_code(200);
        echo json_encode(array(
            "message" => "File uploaded successfully.",
            "file_url" => "/telemedicine_api/uploads/" . $new_filename
        ));
    }
    else {
        http_response_code(500);
        echo json_encode(array("message" => "Sorry, there was an error uploading your file."));
    }
}
else {
    http_response_code(400);
    echo json_encode(array("message" => "No file uploaded. Please send a 'file' parameter."));
}
?>
