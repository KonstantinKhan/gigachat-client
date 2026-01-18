package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CompletionResponse(
    val choices: List<Choice>,
    val created: Long,
    val model: String,
    val usage: Usage,
    @SerialName("object")
    val method: String,
)