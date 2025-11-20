package com.example.i230786

data class Message(
    val id: Int = 0,
    val chat_id: Int = 0,
    val sender_id: Int = 0,
    val type: String? = "text",
    var text: String? = null,
    val image: String? = null,
    val post_id: Int? = null,
    val postpfp: String? = null,
    val postusername: String? = null,
    val postImage: String? = null,
    val postCaption: String? = null,
    val timestamp: Long = 0,
    var seen: Int = 0
)