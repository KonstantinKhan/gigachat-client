package com.khan366kos.template.gigachat.client.models

import com.khan366kos.template.gigachat.client.models.enums.ChatModel
import kotlinx.serialization.Serializable

@Serializable
data class CompletionRequest(
    val model: ChatModel,
    val messages: List<MessageRequest>,
    val functions: List<Mcp>
)