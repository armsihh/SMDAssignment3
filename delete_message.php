<?php
include "config.php";

$message_id = isset($_POST['message_id']) ? intval($_POST['message_id']) : 0;
$sender_id  = isset($_POST['sender_id'])  ? intval($_POST['sender_id'])  : 0;

if ($message_id <= 0 || $sender_id <= 0) {
    echo json_encode(["status" => "error", "error" => "invalid_params"]);
    exit;
}

// delete only own text messages within 5 minutes
$sql = "DELETE FROM messages 
        WHERE id = ? 
          AND sender_id = ? 
          AND type = 'text' 
          AND (UNIX_TIMESTAMP()*1000 - timestamp <= 300000)";

$stmt = $conn->prepare($sql);
$stmt->bind_param("ii", $message_id, $sender_id);
$stmt->execute();

if ($stmt->affected_rows > 0) {
    echo json_encode(["status" => "success"]);
} else {
    echo json_encode(["status" => "error"]);
}
$stmt->close();
$conn->close();
?>