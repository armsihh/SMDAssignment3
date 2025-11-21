<?php
include "config.php";

$user_id = $_POST['user_id'] ?? null;
$first_name = $_POST['first_name'] ?? null;
$last_name = $_POST['last_name'] ?? null;
$username = $_POST['username'] ?? null;
$email = $_POST['email'] ?? null;
$profile_pic = $_POST['profile_pic'] ?? null;

$fields = [];
if ($first_name !== null) $fields[] = "first_name='$first_name'";
if ($last_name !== null)  $fields[] = "last_name='$last_name'";
if ($username !== null)   $fields[] = "username='$username'";
if ($email !== null)      $fields[] = "email='$email'";
if ($profile_pic !== null) $fields[] = "profile_pic='$profile_pic'";

if (count($fields) > 0) {
    $sql = "UPDATE users SET " . implode(", ", $fields) . " WHERE id='$user_id'";
    if ($conn->query($sql)) {
        echo json_encode(['success' => true]);
    } else {
        echo json_encode(['success' => false, 'msg' => $conn->error]);
    }
} else {
    echo json_encode(['success' => false, 'msg' => 'No fields to update']);
}
$conn->close();
?>
