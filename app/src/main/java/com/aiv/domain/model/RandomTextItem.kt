package com.aiv.domain.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class RandomTextItem(
    val id: Long = System.currentTimeMillis(),
    val value: String,
    val length: Int,
    val created: String,
) {

    fun getFormattedDate(): String {
        return try {
            val dateTime = LocalDateTime.parse(created, DateTimeFormatter.ISO_DATE_TIME)
            dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))
        } catch (e: Exception) {
            created
        }
    }

    fun getPreviewText(): String {
        return if (value.length > 50) {
            "${value.take(50)}..."
        } else {
            value
        }
    }
}
