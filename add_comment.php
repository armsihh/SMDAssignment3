<?php
// MUST be first
header('Content-Type: application/json');

// Prevent HTML errors (no <br>)
ini_set('html_errors', 0);
ini_set('display_errors', 0);
error_reporting(E_ALL);

include "config.php";

// Helper function to always return JSON and exit
function send_error($code, $msg)
{
    echo json_encode([
        "success" => false,
        "error_code" => $code,
        "message" => $msg
    ]);
    exit;
}

// Read POST data safely
$post_id     = $_POST['post_id']     ?? null;
$user_id     = $_POST['user_id']     ?? null;
$username    = $_POST['username']    ?? '';
$profile_pic = $_POST['profile_pic'] ?? '';
$comment_text = $_POST['comment_text'] ?? null;

// Error checks
if ($post_id === null || $post_id === "") {
    send_error(1, "post_id is missing");
}

if ($user_id === null || $user_id === "") {
    send_error(2, "user_id is missing");
}

if ($comment_text === null || $comment_text === "") {
    send_error(3, "comment_text is missing");
}

if ($username === null) {
    send_error(4, "username is null");
}

if ($profile_pic === null) {
    send_error(5, "profile_pic is null");
}

// Prepare insert
$q = $conn->prepare("
    INSERT INTO comments (post_id, user_id, username, profile_pic, comment_text)
    VALUES (?, ?, ?, ?, ?)
");

if (!$q) {
    send_error(6, "Prepare failed: " . $conn->error);
}

// Bind params
if (!$q->bind_param("iisss", $post_id, $user_id, $username, $profile_pic, $comment_text)) {
    send_error(7, "Bind failed: " . $q->error);
}

// Execute
if ($q->execute()) {
    echo json_encode(["success" => true]);
} else {
    send_error(8, "Execute failed: " . $q->error);
}

$q->close();
$conn->close();
?>
