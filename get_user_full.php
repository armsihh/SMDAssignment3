<?php
include 'config.php';

$user_id = $_GET['id'] ?? null;
if (!$user_id) {
    echo json_encode(["error" => "No user id provided"]);
    exit;
}

// fetch core user info
$sql_user = "SELECT id, first_name, last_name, username, email, profile_pic FROM users WHERE id='$user_id'";
$result_user = $conn->query($sql_user);

if (!$row_user = $result_user->fetch_assoc()) {
    echo json_encode(["error" => "User not found"]);
    exit;
}

// fetch additional info
$sql_info = "SELECT phone, gender, website, bio FROM users_info WHERE user_id='$user_id'";
$result_info = $conn->query($sql_info);
$row_info = $result_info->fetch_assoc() ?? [
    "phone" => "",
    "gender" => "",
    "website" => "",
    "bio" => ""
];

// merge data
$data = array_merge($row_user, $row_info);

// return as json
echo json_encode($data);

$conn->close();
?>
