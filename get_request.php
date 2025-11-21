<?php
include 'config.php';

$uid = $_GET['user_id'];

$sql = "SELECT fr.id, fr.sender_id, u.username, u.profile_pic
        FROM follow_requests fr
        JOIN users u ON fr.sender_id = u.id
        WHERE fr.receiver_id = '$uid' AND fr.status='requested'";

$res = mysqli_query($conn, $sql);

if(!$res){
    echo json_encode(["error" => mysqli_error($conn)]);
    exit;
}

$data = [];

while($row = mysqli_fetch_assoc($res)){
    $data[] = $row;
}

echo json_encode($data);
?>
