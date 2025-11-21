<?php
include 'config.php';

$user = $_GET['user_id'];

$sql = "SELECT COUNT(*) AS total FROM follow_requests 
        WHERE sender_id='$user' AND status='accepted'";

$res = mysqli_query($conn, $sql);
$row = mysqli_fetch_assoc($res);

echo json_encode($row);
?>
