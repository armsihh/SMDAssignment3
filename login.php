<?php
header("Content-Type: application/json");
error_reporting(0); // disable PHP warnings

include "config.php";

if(!isset($_POST['email']) || !isset($_POST['password'])){
    echo json_encode(["status"=>false, "message"=>"Missing parameters"]);
    exit;
}

$email = $_POST['email'];
$password = $_POST['password'];

$q = "SELECT * FROM users WHERE email='$email'";
$res = mysqli_query($conn, $q);

if(mysqli_num_rows($res) == 1){
    $user = mysqli_fetch_assoc($res);

    if(password_verify($password, $user['password'])){

        mysqli_query($conn, "UPDATE users SET online_status=1 WHERE id=".$user['id']);

        echo json_encode([
            "status" => true,
            "user" => [
                "id" => $user["id"],
                "username" => $user["username"],
                "first_name" => $user["first_name"],
                "last_name" => $user["last_name"],
                "profile_pic" => $user["profile_pic"],
                "first_time" => $user["first_time"]
            ]
        ]);

    } else {
        echo json_encode(["status"=>false, "message"=>"Wrong password"]);
    }

} else {
    echo json_encode(["status"=>false, "message"=>"User not found"]);
}
?>
