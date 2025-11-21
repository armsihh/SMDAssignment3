<?php
include "config.php";

$user_id = $_POST['user_id'];
$fcm_token = $_POST['fcm_token'];

$q = $conn->prepare("UPDATE users SET fcm_token=? WHERE id=?");
$q->bind_param("si", $fcm_token, $user_id);

if ($q->execute()) {
    echo "success";
} else {
    echo "error";
}
?>
