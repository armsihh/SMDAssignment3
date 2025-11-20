package com.example.i230786

data class Comment(
    val id: Int,
    val postId: Int,
    val userId: Int,
    val username: String,
    val profilePic: String,
    val commentText: String,
    val createdAt: String
)
