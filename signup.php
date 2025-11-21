<?php
header("Content-Type: application/json");
include "config.php";

$username   = $_POST['username'];
$first_name = $_POST['first_name'];
$last_name  = $_POST['last_name'];
$email      = $_POST['email'];
$password   = password_hash($_POST['password'], PASSWORD_DEFAULT);
$profile_pic= $_POST['profile_pic'];

$q = "INSERT INTO users (username, first_name, last_name, email, password, profile_pic) 
      VALUES ('$username', '$first_name', '$last_name', '$email', '$password', '$profile_pic')";

if(mysqli_query($conn, $q)) {
    echo json_encode(["status"=>true, "message"=>"Account created"]);
} else {
    echo json_encode(["status"=>false, "message"=>"Email already registered"]);
}
?>
