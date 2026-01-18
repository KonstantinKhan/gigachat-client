package com.khan366kos.template.gigachat.client.models

import com.khan366kos.template.gigachat.client.interfaces.FunctionArguments
import kotlinx.serialization.Serializable

@Serializable
data class Ip(val ip: String): FunctionArguments
