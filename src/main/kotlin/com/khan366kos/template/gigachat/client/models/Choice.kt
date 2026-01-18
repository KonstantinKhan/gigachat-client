package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Choice(
    val message: MessageResponse,
    val index: Int,
    @SerialName("finish_reason")
    val finishReason: String,
)
