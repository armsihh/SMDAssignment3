<?php
include 'config.php';

$request_id = $_POST['request_id'];

$sql = "UPDATE follow_requests SET status='rejected'
        WHERE id='$request_id'";

if(mysqli_query($conn, $sql)){
    echo json_encode(["success"=>true]);
} else {
    echo json_encode(["success"=>false]);
}
?>
