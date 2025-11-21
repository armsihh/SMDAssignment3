<?php
include 'config.php';

$chat_id = isset($_GET['chat_id']) ? intval($_GET['chat_id']) : 0;
$since   = isset($_GET['since'])   ? intval($_GET['since'])   : 0; // timestamp in ms

if ($chat_id <= 0) {
    echo json_encode([]);
    exit;
}

if ($since > 0) {
    $sql = "SELECT * FROM messages WHERE chat_id = ? AND timestamp > ? ORDER BY timestamp ASC";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("ii", $chat_id, $since);
} else {
    $sql = "SELECT * FROM messages WHERE chat_id = ? ORDER BY timestamp ASC";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("i", $chat_id);
}

$stmt->execute();
$res = $stmt->get_result();

$messages = [];
while ($row = $res->fetch_assoc()) {
    $messages[] = $row;
}

echo json_encode($messages);

$stmt->close();
$conn->close();
?>