package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class FunctionCall(
    val name: String,
    val arguments: JsonObject  // JSON object (not string)
)