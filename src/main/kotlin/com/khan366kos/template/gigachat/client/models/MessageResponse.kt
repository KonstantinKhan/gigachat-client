package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MessageResponse(
    val role: String,
    val content: String,
    val name: String? = null,
    @SerialName("function_call")
    val functionCall: FunctionCall? = null
)
