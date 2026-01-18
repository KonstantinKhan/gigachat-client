package com.khan366kos.template.gigachat.client.config

import com.khan366kos.template.gigachat.client.interfaces.FunctionArguments
import com.khan366kos.template.gigachat.client.interfaces.FunctionResult
import com.khan366kos.template.gigachat.client.models.Ip
import com.khan366kos.template.gigachat.client.models.IpResult
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

val serializationModule = SerializersModule {
    polymorphic(FunctionArguments::class) {
        subclass(Ip::class, Ip.serializer())
    }
    polymorphic(FunctionResult::class) {
        subclass(IpResult::class, IpResult.serializer())
    }
}