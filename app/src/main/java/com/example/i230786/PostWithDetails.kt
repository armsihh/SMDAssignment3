package com.example.i230786

data class PostWithDetails(
    val id: String,
    val username: String,
    val profilePic: String,
    val caption: String,
    val image: String,
    var likeCount: Int,
    var userLiked: Boolean,
    val timestamp: String
)

