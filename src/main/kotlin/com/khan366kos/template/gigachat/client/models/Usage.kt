package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Usage(
    @SerialName("prompt_tokens")
    val promptTokens: Int,
    @SerialName("completion_tokens")
    val completionTokens: Int,
    @SerialName("precached_prompt_tokens")
    val precachedPromptTokens: Int,
    @SerialName("total_tokens")
    val totalTokens: Int,
)
