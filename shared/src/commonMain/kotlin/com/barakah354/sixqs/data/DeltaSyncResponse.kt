package com.barakah354.sixqs.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class DeltaSyncResponse(
    val items: Map<String, List<JsonElement>>,
    val deletedIds: Map<String, List<String>> = emptyMap(),
    val serverTime: Long,
    val hasMore: Boolean
)