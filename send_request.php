<?php
include 'config.php';

$sender = $_POST['sender_id'];
$receiver = $_POST['receiver_id'];

// Prevent sending request to yourself
if ($sender == $receiver) {
    echo json_encode(["success" => false, "message" => "Self follow not allowed"]);
    exit;
}

// Check if a request already exists
$check = "SELECT * FROM follow_requests 
          WHERE sender_id='$sender' AND receiver_id='$receiver'";

$res = mysqli_query($conn, $check);

if (mysqli_num_rows($res) > 0) {
    // Already exists → return the status
    $row = mysqli_fetch_assoc($res);
    echo json_encode(["success" => true, "status" => $row['status']]);
    exit;
}

// Insert new request
$sql = "INSERT INTO follow_requests(sender_id, receiver_id, status)
        VALUES('$sender', '$receiver', 'requested')";

if(mysqli_query($conn, $sql)){
    echo json_encode(["success" => true, "status" => "requested"]);
} else {
    echo json_encode(["success" => false]);
}
?>
