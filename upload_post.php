<?php
include "config.php";

header("Content-Type: application/json");
$response = array();

if ($_SERVER['REQUEST_METHOD'] == "POST") {

    $user_id = $_POST['user_id'] ?? '';
    $caption = $_POST['caption'] ?? '';
    $image = $_POST['image'] ?? '';

    $sql = "INSERT INTO posts (user_id, caption, image)
            VALUES ('$user_id', '$caption', '$image')";

    if ($conn->query($sql)) {
        $response["status"] = "success";
        $response["insert_id"] = $conn->insert_id;
    } else {
        $response["status"] = "error";
        $response["message"] = $conn->error;
    }
} else {
    $response["status"] = "failed";
    $response["message"] = "Invalid method";
}

echo json_encode($response);
?>
