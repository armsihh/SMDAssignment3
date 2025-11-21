<?php
include "config.php";

$user_id = $_GET['user_id'];

$q = $conn->prepare("SELECT fcm_token FROM users WHERE id=?");
$q->bind_param("i", $user_id);
$q->execute();

$q->bind_result($token);
$q->fetch();

echo $token ?? "";
?>
