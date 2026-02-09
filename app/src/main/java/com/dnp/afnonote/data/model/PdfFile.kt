package com.dnp.afnonote.data.model

data class PdfFile(
    val id: Long = 0,
    val name: String,
    val folderId: Long,
    val filePath: String,
    val createdDate: Long = System.currentTimeMillis()
)
