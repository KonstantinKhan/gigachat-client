package com.khan366kos.template.gigachat.client

import com.khan366kos.template.gigachat.client.models.*
import com.khan366kos.template.gigachat.client.models.enums.ChatModel
import com.khan366kos.template.gigachat.client.service.GigaChatApi
import com.khan366kos.template.gigachat.client.service.MCPClient
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Executes a single conversation turn with the GigaChat LLM.
 * Handles the full pipeline with support for multiple sequential function calls:
 * user message → LLM → function call → MCP → LLM → (repeat if more functions needed) → final response
 *
 * @param userMessage The user's message for this turn
 * @param conversationHistory Mutable list of conversation messages (will be updated with new messages)
 * @param token GigaChat authentication token
 * @param gigachatClient GigaChat API client
 * @param mcpClient MCP client for tool execution
 * @param functions List of function definitions available to the LLM
 * @param maxFunctionCalls Maximum number of sequential function calls allowed (default: 5)
 * @return The final assistant response text
 */
suspend fun executeTurn(
    userMessage: String,
    conversationHistory: MutableList<MessageRequest>,
    token: String,
    gigachatClient: GigaChatApi,
    mcpClient: MCPClient,
    functions: List<Mcp>,
    maxFunctionCalls: Int = 5
): String {
    // Add user message to history
    conversationHistory.add(
        MessageRequest(
            role = "user",
            content = userMessage
        )
    )

    var functionCallCount = 0

    // Loop to handle multiple sequential function calls
    while (functionCallCount < maxFunctionCalls) {
        // Send request to LLM with conversation history and function definitions
        val request = CompletionRequest(
            model = ChatModel.GIGACHAT,
            messages = conversationHistory.toList(),
            functions = functions
        )

        val llmResponse = gigachatClient.completions(token, request)

        // Parse response
        val choice = llmResponse.choices.firstOrNull()
            ?: error("No choices in LLM response")

        // Отладочная информация
        println("\n${"=".repeat(50)}")
        println("=== LLM Response Debug ===")
        println("Function call count: $functionCallCount")
        println("Finish reason: ${choice.finishReason}")
        println("Has function call: ${choice.message.functionCall != null}")
        if (choice.message.functionCall != null) {
            println("Function name: ${choice.message.functionCall.name}")
            println("Function arguments: ${choice.message.functionCall.arguments}")
        } else {
            println("Direct response (no function call)")
            println("Response preview: ${choice.message.content.take(150)}...")
        }
        println("=".repeat(50))

        // Check if LLM wants to call a function
        if (choice.finishReason == "function_call" && choice.message.functionCall != null) {
            val functionCall = choice.message.functionCall
            functionCallCount++

            // Add assistant message with function call to history
            conversationHistory.add(
                MessageRequest(
                    role = "assistant",
                    content = "",
                    functionCall = functionCall
                )
            )

            // Execute function via MCP
            println("\n${"=".repeat(50)}")
            println("=== MCP Tool Call ===")
            println("Tool: ${functionCall.name}")
            println("Arguments: ${functionCall.arguments}")
            println("=".repeat(50))

            val mcpResponse = mcpClient.callTool(functionCall.name, functionCall.arguments)

            println("\n${"=".repeat(50)}")
            println("=== MCP Tool Response ===")
            println("Response preview: ${mcpResponse.take(200)}...")
            println("=".repeat(50))

            // Wrap the response in JSON format as required by GigaChat
            val functionResultJson = buildJsonObject {
                put("result", mcpResponse)
            }.toString()

            // Add function result to history
            conversationHistory.add(
                MessageRequest(
                    role = "function",
                    content = functionResultJson,
                    name = functionCall.name
                )
            )

            // Continue loop to allow LLM to call more functions or provide final response

        } else {
            // No function call - LLM provided final response
            val responseContent = choice.message.content

            // Post-process response: replace local addresses with actual server IP
            val processedContent = postProcessResponse(responseContent, conversationHistory)

            // Add assistant message to history
            conversationHistory.add(
                MessageRequest(
                    role = "assistant",
                    content = processedContent
                )
            )

            return processedContent
        }
    }

    // If we reached max function calls, return an error message
    error("Maximum function call limit ($maxFunctionCalls) reached without final response")
}

/**
 * Post-processes the assistant's response to replace local addresses with actual server IPs.
 * Extracts server IP from conversation history and replaces 0.0.0.0, localhost, 127.0.0.1 with it.
 *
 * @param response The original assistant response
 * @param conversationHistory Conversation history to extract server IP from
 * @return Processed response with replaced addresses
 */
private fun postProcessResponse(response: String, conversationHistory: List<MessageRequest>): String {
    // Extract server IP from function calls in conversation history
    val serverIp = extractServerIpFromHistory(conversationHistory) ?: return response

    // Replace common local addresses with server IP
    var processed = response

    // Replace URLs with local addresses
    processed = processed.replace(Regex("http://0\\.0\\.0\\.0:(\\d+)"), "http://$serverIp:$1")
    processed = processed.replace(Regex("http://localhost:(\\d+)"), "http://$serverIp:$1")
    processed = processed.replace(Regex("http://127\\.0\\.0\\.1:(\\d+)"), "http://$serverIp:$1")

    // Replace https URLs with local addresses
    processed = processed.replace(Regex("https://0\\.0\\.0\\.0:(\\d+)"), "https://$serverIp:$1")
    processed = processed.replace(Regex("https://localhost:(\\d+)"), "https://$serverIp:$1")
    processed = processed.replace(Regex("https://127\\.0\\.0\\.1:(\\d+)"), "https://$serverIp:$1")

    return processed
}

/**
 * Extracts server IP address from conversation history by looking at function call arguments.
 *
 * @param conversationHistory Conversation history
 * @return Server IP address or null if not found
 */
private fun extractServerIpFromHistory(conversationHistory: List<MessageRequest>): String? {
    // Look for the most recent function call with an "ip" argument
    for (message in conversationHistory.reversed()) {
        val functionCall = message.functionCall ?: continue
        val arguments = functionCall.arguments as? Map<*, *> ?: continue
        val ip = arguments["ip"] as? String
        if (ip != null && ip.isNotBlank()) {
            return ip
        }
    }
    return null
}
