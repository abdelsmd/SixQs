package com.barakah354.sixqs.utils.system

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun String.forceLtr(): String = "\u2066$this\u2069"

fun formatDate(instant: Long): String {
    val date = Instant.fromEpochMilliseconds(instant).toLocalDateTime(TimeZone.currentSystemDefault()).date
    return "${date.day.toString().padStart(2, '0')}/${date.month.number.toString().padStart(2, '0')}/${date.year}"
}