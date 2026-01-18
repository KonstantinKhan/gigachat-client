package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class Mcp(
    val name: String,
    val description: String,
    val parameters: JsonObject? = null,
    val fewShotExamples: List<JsonObject>? = null,
    val returnParameters: JsonObject? = null,
    )
