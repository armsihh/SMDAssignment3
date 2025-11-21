<?php
include "config.php";

$user_id = $_POST['user_id']; // logged in user

$sql = "SELECT p.*, u.username, u.profile_pic,
        (SELECT COUNT(*) FROM post_likes WHERE post_id = p.id) AS likeCount,
        (SELECT COUNT(*) FROM post_likes WHERE post_id = p.id AND user_id = '$user_id') AS userLiked
        FROM posts p 
        JOIN users u ON p.user_id = u.id
        ORDER BY p.id DESC";

$result = $conn->query($sql);

$posts = [];

while($row = $result->fetch_assoc()) {
    $posts[] = $row;
}

echo json_encode($posts);
?>
