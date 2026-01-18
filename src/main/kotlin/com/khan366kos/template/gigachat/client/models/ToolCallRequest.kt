package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class ToolCallRequest(
    @OptIn(ExperimentalSerializationApi::class)
    @EncodeDefault
    val jsonrpc: String = "2.0",
    val id: Int,
    @OptIn(ExperimentalSerializationApi::class)
    @EncodeDefault
    val method: String = "tools/call",
    val params: ToolCallParams
)

@Serializable
data class ToolCallParams(
    val name: String,
    val arguments: JsonObject
)