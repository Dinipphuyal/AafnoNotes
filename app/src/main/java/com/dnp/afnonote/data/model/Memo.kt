package com.dnp.afnonote.data.model

data class Memo(
    val id: Long = 0,
    val title: String,
    val content: String,
    val highlightColor: String? = null,
    val createdDate: Long = System.currentTimeMillis(),
    val modifiedDate: Long = System.currentTimeMillis()
)
