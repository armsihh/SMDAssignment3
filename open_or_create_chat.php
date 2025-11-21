<?php
include "config.php";

$user1_id = isset($_POST['user1_id']) ? intval($_POST['user1_id']) : 0;
$user2_id = isset($_POST['user2_id']) ? intval($_POST['user2_id']) : 0;

if ($user1_id <= 0 || $user2_id <= 0 || $user1_id == $user2_id) {
    echo "0";
    exit;
}

// keep order consistent
if ($user1_id > $user2_id) {
    $tmp = $user1_id;
    $user1_id = $user2_id;
    $user2_id = $tmp;
}

// check existing
$sql = "SELECT id FROM chats WHERE user1_id = ? AND user2_id = ? LIMIT 1";
$stmt = $conn->prepare($sql);
$stmt->bind_param("ii", $user1_id, $user2_id);
$stmt->execute();
$stmt->bind_result($chat_id);
if ($stmt->fetch()) {
    echo $chat_id;
    $stmt->close();
    $conn->close();
    exit;
}
$stmt->close();

// create new chat
$sql = "INSERT INTO chats (user1_id, user2_id) VALUES (?, ?)";
$stmt = $conn->prepare($sql);
$stmt->bind_param("ii", $user1_id, $user2_id);
$stmt->execute();
$chat_id = $stmt->insert_id;
$stmt->close();
$conn->close();

echo $chat_id;
?>