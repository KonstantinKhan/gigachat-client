package com.khan366kos.template.gigachat.client.models

import com.khan366kos.template.gigachat.client.models.enums.Scope
import kotlinx.serialization.Serializable

@Serializable
data class AuthRequest(
    val scope: Scope,
)
