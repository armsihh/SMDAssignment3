<?php
include 'config.php';

$user = $_GET['user_id'];

// Count how many people FOLLOW *this user*
// i.e., how many accepted follow requests where this user is the receiver
$sql = "SELECT COUNT(*) AS total FROM follow_requests 
        WHERE receiver_id='$user' AND status='accepted'";

$res = mysqli_query($conn, $sql);
$row = mysqli_fetch_assoc($res);

echo json_encode($row);
?>
