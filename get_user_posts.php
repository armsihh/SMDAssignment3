<?php
include "config.php";

header("Content-Type: application/json; charset=UTF-8");

$response = array();

if ($_SERVER['REQUEST_METHOD'] == "GET") {

    $user_id = $_GET['user_id'] ?? '';

    if (empty($user_id)) {
        echo json_encode(["status"=>"error","message"=>"User ID missing"]);
        exit;
    }

    // Select created_at instead of timestamp
    $sql = "SELECT id, caption, image, created_at FROM posts WHERE user_id = ? ORDER BY created_at DESC";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
    $result = $stmt->get_result();

    $posts = array();

    while ($row = $result->fetch_assoc()) {
        // Convert MySQL timestamp to Unix integer
        $row['timestamp'] = strtotime($row['created_at']);  

        // Ensure image is not null
        if ($row['image'] === null) $row['image'] = "";

        $posts[] = $row;
    }

    $response["status"] = "success";
    $response["posts"] = $posts;

} else {
    $response = ["status"=>"failed","message"=>"Invalid request method"];
}

// Output JSON safely
echo json_encode($response, JSON_UNESCAPED_UNICODE);
?>
