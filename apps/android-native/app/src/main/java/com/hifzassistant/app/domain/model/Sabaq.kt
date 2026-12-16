package com.hifzassistant.app.domain.model

data class Sabaq(
    val id: Long = 0,
    val surahNumber: Int,
    val ayahFrom: Int,
    val ayahTo: Int,
    val sabaqDate: Long,
    val createdAt: Long,
    val updatedAt: Long
)
