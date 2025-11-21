<?php
include "config.php";

$chat_id    = isset($_POST['chat_id'])    ? intval($_POST['chat_id'])    : 0;
$sender_id  = isset($_POST['sender_id'])  ? intval($_POST['sender_id'])  : 0;
$type       = isset($_POST['type'])       ? $_POST['type']               : 'text';

$text       = isset($_POST['text'])       ? $_POST['text']               : null;
$image      = isset($_POST['image'])      ? $_POST['image']              : null;
$post_id    = isset($_POST['post_id'])    ? intval($_POST['post_id'])    : null;
$postpfp    = isset($_POST['postpfp'])    ? $_POST['postpfp']            : null;
$postuser   = isset($_POST['postusername']) ? $_POST['postusername']     : null;
$postImage  = isset($_POST['postImage'])  ? $_POST['postImage']          : null;
$postCap    = isset($_POST['postCaption'])? $_POST['postCaption']       : null;

if ($chat_id <= 0 || $sender_id <= 0) {
    echo json_encode(["status" => "error", "error" => "invalid_params"]);
    exit;
}

// server timestamp in ms
$timestamp = round(microtime(true) * 1000);

// build insert
$sql = "INSERT INTO messages 
    (chat_id, sender_id, type, text, image, post_id, postpfp, postusername, postImage, postCaption, timestamp, seen)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";

$stmt = $conn->prepare($sql);

if ($post_id === null) {
    $null = null;
    $stmt->bind_param(
        "iisssissssi",
        $chat_id,
        $sender_id,
        $type,
        $text,
        $image,
        $null,
        $postpfp,
        $postuser,
        $postImage,
        $postCap,
        $timestamp
    );
} else {
    $stmt->bind_param(
        "iisssissssi",
        $chat_id,
        $sender_id,
        $type,
        $text,
        $image,
        $post_id,
        $postpfp,
        $postuser,
        $postImage,
        $postCap,
        $timestamp
    );
}

$stmt->execute();
$message_id = $stmt->insert_id;
$stmt->close();

// return inserted row as JSON
$sql = "SELECT * FROM messages WHERE id = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $message_id);
$stmt->execute();
$res = $stmt->get_result();
$row = $res->fetch_assoc();
$stmt->close();
$conn->close();

echo json_encode($row);
?>