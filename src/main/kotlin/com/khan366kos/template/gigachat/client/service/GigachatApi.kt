package com.khan366kos.template.gigachat.client.service

import com.khan366kos.template.gigachat.client.config.serializationModule
import com.khan366kos.template.gigachat.client.models.AuthResponse
import com.khan366kos.template.gigachat.client.models.CompletionRequest
import com.khan366kos.template.gigachat.client.models.CompletionResponse
import com.khan366kos.template.gigachat.client.models.enums.Scope
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import javax.net.ssl.X509TrustManager
import java.security.cert.X509Certificate

class GigaChatApi {

    val auth: String? = System.getenv("GIGA_CHAT_AUTH")

    @OptIn(ExperimentalUuidApi::class)
    private val client: HttpClient = HttpClient(CIO) {
        engine {
            https {
                trustManager = object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
                }
            }
        }
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
                serializersModule = serializationModule
            })
        }
        install(Logging) {
            level = LogLevel.BODY

        }
    }

    suspend fun auth(): AuthResponse = client.post("https://ngw.devices.sberbank.ru:9443/api/v2/oauth") {
        contentType(ContentType.Application.FormUrlEncoded)
        accept(ContentType.Application.Json)
        @OptIn(ExperimentalUuidApi::class)
        header("RqUID", Uuid.random().toString())
        header(HttpHeaders.Authorization, "Basic $auth")
        setBody(
            FormDataContent(
                Parameters.build {
                    append("scope", Scope.GIGACHAT_API_PERS.name)
                })
        )
    }.body<AuthResponse>()

    suspend fun completions(token: String, request: CompletionRequest): CompletionResponse {
        // Логирование запроса для отладки
        println("\n${"=".repeat(50)}")
        println("=== GigaChat API Request ===")
        println("Model: ${request.model}")
        println("Messages count: ${request.messages.size}")
        println("Functions count: ${request.functions.size}")

        if (request.functions.isNotEmpty()) {
            println("\nFunctions sent to LLM:")
            request.functions.forEach { func ->
                println("  - ${func.name}: ${func.description.take(80)}...")
                println("    Few-shot examples: ${func.fewShotExamples?.size ?: 0}")
            }
        }

        println("\nLast user message: ${request.messages.lastOrNull()?.content?.take(100)}")
        println("=".repeat(50))

        return client.post("https://gigachat.devices.sberbank.ru/api/v1/chat/completions") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(request)
        }.body<CompletionResponse>()
    }
}