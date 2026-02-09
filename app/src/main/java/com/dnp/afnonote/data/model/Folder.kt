package com.dnp.afnonote.data.model

data class Folder(
    val id: Long = 0,
    val name: String,
    val createdDate: Long = System.currentTimeMillis()
)
