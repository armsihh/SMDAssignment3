<?php
include 'config.php';

$user_id      = $_POST['user_id'];
$username     = $_POST['username'];
$profile_pic  = $_POST['profile_pic_base64'];
$image_base64 = $_POST['story_base64'];
$timestamp    = time() * 1000;

if (!$user_id || !$image_base64) {
    echo json_encode(["success" => false, "message" => "Missing required fields"]);
    exit;
}

$sql = "INSERT INTO stories (user_id, username, profile_pic_base64, image_base64, created_at)
        VALUES ('$user_id', '$username', '$profile_pic', '$image_base64', '$timestamp')";

if (mysqli_query($conn, $sql)) {

    $id = mysqli_insert_id($conn);

    echo json_encode([
        "success" => true,
        "story_id" => $id,
        "timestamp" => $timestamp
    ]);

} else {
    echo json_encode(["success" => false, "message" => "Database insert failed"]);
}
?>
