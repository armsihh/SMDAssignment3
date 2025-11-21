<?php
include "config.php";

$user_id = $_POST["user_id"];
$post_id = $_POST["post_id"];

$check = $conn->query("SELECT * FROM post_likes WHERE user_id=$user_id AND post_id=$post_id");

if ($check->num_rows > 0) {
    $conn->query("DELETE FROM post_likes WHERE user_id=$user_id AND post_id=$post_id");
    echo "unliked";
} else {
    $conn->query("INSERT INTO post_likes (user_id, post_id) VALUES ($user_id, $post_id)");
    echo "liked";
}
?>
