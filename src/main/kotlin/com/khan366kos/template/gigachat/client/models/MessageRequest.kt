package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MessageRequest(
    @SerialName("role")
    val role: String,
    @SerialName("content")
    val content: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("function_call")
    val functionCall: FunctionCall? = null
)
