<?php
include 'config.php';

$request_id = $_POST['request_id'];

$q = "SELECT sender_id, receiver_id FROM follow_requests WHERE id='$request_id'";
$res = mysqli_query($conn, $q);
$row = mysqli_fetch_assoc($res);

$sender = $row['sender_id'];
$receiver = $row['receiver_id'];

mysqli_query($conn, "UPDATE follow_requests SET status='accepted' WHERE id='$request_id'");

// also add follower record
mysqli_query($conn, "INSERT INTO followers(user_id, follower_id) VALUES('$receiver', '$sender')");

echo json_encode(["success" => true]);
?>
