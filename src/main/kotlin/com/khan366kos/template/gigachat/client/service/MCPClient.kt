package com.khan366kos.template.gigachat.client.service

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.sse.SSE
import io.ktor.client.plugins.HttpTimeout
import io.ktor.serialization.kotlinx.json.*
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.client.SseClientTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

class MCPClient(private val baseUrl: String = "http://localhost:8080") {

    private val httpClient = HttpClient(CIO) {
        install(SSE)
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
        install(HttpTimeout) {
            // Увеличиваем таймауты для операций копирования файлов и выполнения команд
            requestTimeoutMillis = 300_000  // 5 минут
            connectTimeoutMillis = 60_000   // 1 минута
            socketTimeoutMillis = 300_000   // 5 минут
        }
    }

    private val transport = SseClientTransport(
        client = httpClient,
        urlString = baseUrl
    )

    private val mcpClient = Client(
        clientInfo = Implementation(
            name = "mcp-client",
            version = "0.0.1"
        )
    )

    /**
     * Инициализирует соединение с MCP сервером
     */
    suspend fun connect() {
        try {
            println("=== Connecting to MCP Server ===")
            println("Server URL: $baseUrl")

            mcpClient.connect(transport)

            println("=== Successfully connected to MCP Server ===")

            // Получаем список доступных инструментов
            val toolsList = mcpClient.listTools()
            println("Available tools: ${toolsList.tools.map { it.name }}")

        } catch (e: Exception) {
            println("Error connecting to MCP server: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    /**
     * Вызывает инструмент на MCP сервере
     */
    suspend fun callTool(
        toolName: String,
        arguments: JsonObject
    ): String {
        try {
            println("=== MCP Tool Call ===")
            println("Tool: $toolName")
            println("Arguments: $arguments")

            // Конвертация JsonObject в Map<String, Any?>
            val argsMap: Map<String, Any?> = arguments.toMap()

            // Вызов инструмента через SDK
            val result = mcpClient.callTool(
                name = toolName,
                arguments = argsMap
            )

            println("=== MCP Tool Result ===")
            println("Content: ${result.content}")
            println("Is Error: ${result.isError ?: false}")

            // Извлечение текстового результата
            val textContent = result.content.firstOrNull() as? TextContent
            val text = textContent?.text ?: ""

            return text

        } catch (e: Exception) {
            println("Error calling MCP tool: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    /**
     * Получает список доступных инструментов
     */
    suspend fun listTools(): List<String> {
        return try {
            val toolsList = mcpClient.listTools()
            toolsList.tools.map { it.name }
        } catch (e: Exception) {
            println("Error listing tools: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Закрывает соединение с сервером
     */
    suspend fun close() {
        try {
            mcpClient.close()
            httpClient.close()
            println("=== MCP Connection closed ===")
        } catch (e: Exception) {
            println("Error closing MCP connection: ${e.message}")
            e.printStackTrace()
        }
    }
}