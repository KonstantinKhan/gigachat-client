package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.Serializable

@Serializable
data class ToolCallResponse(
    val jsonrpc: String,
    val id: Int,
    val result: ToolCallResult
)

@Serializable
data class ToolCallResult(
    val content: List<ToolContent>,
    val isError: Boolean = false
)

@Serializable
data class ToolContent(
    val type: String,  // "text"
    val text: String
)