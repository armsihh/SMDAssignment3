<?php
include 'config.php';
header("Content-Type: application/json; charset=UTF-8");

$current_time_ms = round(microtime(true) * 1000); // current time in milliseconds
$expiry_ms = 24 * 60 * 60 * 1000; // 24 hours in milliseconds

// Delete expired stories
$delete_sql = "DELETE FROM stories WHERE created_at <= ($current_time_ms - $expiry_ms)";
mysqli_query($conn, $delete_sql);

// Fetch remaining stories
$sql = "SELECT * FROM stories ORDER BY created_at DESC";
$res = mysqli_query($conn, $sql);

$stories = [];

while ($row = mysqli_fetch_assoc($res)) {
    $stories[] = [
        "story_id" => $row["story_id"],
        "user_id" => $row["user_id"],
        "username" => $row["username"],
        "profile_pic_base64" => $row["profile_pic_base64"],
        "story_base64" => $row["image_base64"],
        "timestamp" => (int)$row["created_at"] // already in milliseconds
    ];
}

echo json_encode([
    "success" => true,
    "stories" => $stories
], JSON_UNESCAPED_SLASHES);
?>
