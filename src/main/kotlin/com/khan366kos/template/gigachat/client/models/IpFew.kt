package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class IpFew(
    val request: String,
    val params: JsonObject = buildJsonObject {
        put("ip", "95.214.62.67")
    }
)
