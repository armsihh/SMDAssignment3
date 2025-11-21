<?php
$servername = "localhost";
$username = "root";
$password = "";
$dbname = "smdassign";

$conn = new mysqli($servername, $username, $password, $dbname);

$user_id = $_GET['id'];

$sql = "SELECT * FROM users WHERE id = '$user_id'";
$result = $conn->query($sql);

if($row = $result->fetch_assoc()){
    echo json_encode($row);
} else {
    echo json_encode(["error" => "User not found"]);
}
?>
