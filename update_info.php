<?php
include "config.php";

$user_id = $_POST['user_id'] ?? null;
$phone = $_POST['phone'] ?? null;
$gender = $_POST['gender'] ?? null;
$website = $_POST['website'] ?? null;
$bio = $_POST['bio'] ?? null;

// Make sure a record exists for this user
$sql_check = "SELECT user_id FROM users_info WHERE user_id='$user_id'";
$result = $conn->query($sql_check);

if ($result->num_rows == 0) {
    $sql_insert = "INSERT INTO users_info(user_id) VALUES('$user_id')";
    $conn->query($sql_insert);
}

$fields = [];
if ($phone !== null) $fields[] = "phone='$phone'";
if ($gender !== null) $fields[] = "gender='$gender'";
if ($website !== null) $fields[] = "website='$website'";
if ($bio !== null) $fields[] = "bio='$bio'";

if (count($fields) > 0) {
    $sql = "UPDATE users_info SET " . implode(", ", $fields) . " WHERE user_id='$user_id'";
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
