<?php
include "config.php";

$post_id = $_GET['post_id'];

$q = $conn->prepare("SELECT * FROM comments WHERE post_id = ? ORDER BY created_at DESC");
$q->bind_param("i", $post_id);
$q->execute();
$res = $q->get_result();

$data = [];
while($row = $res->fetch_assoc()){
    $data[] = $row;
}

echo json_encode($data);
?>
