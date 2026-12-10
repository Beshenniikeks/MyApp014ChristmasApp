package com.example.myapp014achristmasapp.data

// Jedno přání / dárek na vánočním seznamu
data class Wish(
    val id: Long = 0,
    val title: String = "",
    val forWhom: String = "",
    val price: Int = 0,
    val bought: Boolean = false
)
