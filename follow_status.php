<?php
include 'config.php';

$sender = $_GET['sender_id'];
$receiver = $_GET['receiver_id'];

$sql = "SELECT status FROM follow_requests 
        WHERE sender_id='$sender' AND receiver_id='$receiver'
        ORDER BY id DESC LIMIT 1";

$res = mysqli_query($conn, $sql);

if($row = mysqli_fetch_assoc($res)){
    echo json_encode(["status"=>$row['status']]);
} 
else {
    echo json_encode(["status"=>"none"]);
}
?>
