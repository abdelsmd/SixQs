package com.barakah354.sixqs.features.analysis.data.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SyncStatus(val value: String) {
    @SerialName("synced")
    SYNCED("synced"),

    @SerialName("pending_upload")
    PENDING_UPLOAD("pending_upload"),

    @SerialName("pending_delete")
    PENDING_DELETE("pending_delete");

    companion object {
        fun fromValue(value: String): SyncStatus =
            entries.find { it.value == value } ?: PENDING_UPLOAD
    }
}
