package com.example.chatapp

data class Message(
    var message: String? = null,
    var senderId: String? = null,
    var timestamp: Long? = null
)