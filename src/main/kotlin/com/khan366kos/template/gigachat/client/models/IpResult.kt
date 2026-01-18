package com.khan366kos.template.gigachat.client.models

import com.khan366kos.template.gigachat.client.interfaces.FunctionResult
import kotlinx.serialization.Serializable

@Serializable
data class IpResult(val result: String): FunctionResult
