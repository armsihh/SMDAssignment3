<?php
header("Content-Type: application/json");
include "config.php";

$user_id = $_POST['user_id'];

$q = "UPDATE users SET online_status=0 WHERE id='$user_id'";

if(mysqli_query($conn, $q)){
    echo json_encode(["status"=>true, "message"=>"Logged out"]);
} else {
    echo json_encode(["status"=>false, "message"=>"Error"]);
}
?>
