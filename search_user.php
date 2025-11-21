<?php
$servername = "localhost";
$username = "root";
$password = "";
$dbname = "smdassign"; // your database

$conn = new mysqli($servername, $username, $password, $dbname);

if ($conn->connect_error) {
    die("Connection failed");
}

$search = $_GET['q'];

$sql = "SELECT id, username, first_name, last_name, email FROM users 
        WHERE username LIKE '%$search%'";

$result = $conn->query($sql);

$data = array();
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

echo json_encode($data);
$conn->close();
?>
