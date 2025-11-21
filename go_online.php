<?php
include "config.php";

if(isset($_POST['id'])){
    $id = $_POST['id'];
    $sql = "UPDATE users SET online_status = 1 WHERE id = '$id'";
    $conn->query($sql);
    echo json_encode(["status"=>true]);
} else {
    echo json_encode(["status"=>false, "message"=>"No ID provided"]);
}
?>
