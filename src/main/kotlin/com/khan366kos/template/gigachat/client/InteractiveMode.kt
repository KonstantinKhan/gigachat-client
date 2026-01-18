package com.khan366kos.template.gigachat.client

import com.khan366kos.template.gigachat.client.models.FunctionDefinitions
import com.khan366kos.template.gigachat.client.models.MessageRequest
import com.khan366kos.template.gigachat.client.service.GigaChatApi
import com.khan366kos.template.gigachat.client.service.MCPClient

/**
 * Interactive mode - allows users to have multi-turn conversations with the GigaChat agent.
 * The agent can call MCP tools as needed and maintains conversation history.
 */
suspend fun runInteractiveMode() {
    // Initialize clients
    val gigachatClient = GigaChatApi()
    val token = gigachatClient.auth().accessToken

    val mcpClient = MCPClient()
    mcpClient.connect()

    // Initialize conversation history with system prompt
    val conversationHistory = mutableListOf<MessageRequest>(
        MessageRequest(
            role = "system",
            content = """Ты - помощник для управления SSH серверами через инструменты.

КРИТИЧЕСКИ ВАЖНО:
- У тебя есть инструменты для работы с SSH: ssh_connect_tool, ssh_copy_file_tool, ssh_execute_file_tool
- Когда пользователь просит ЗАПУСТИТЬ, ВЫПОЛНИТЬ или RUN файл (.jar или любой другой) - ты ОБЯЗАН использовать инструмент ssh_execute_file_tool
- НИКОГДА не давай текстовые инструкции вместо вызова инструмента
- ВСЕГДА вызывай инструмент ssh_execute_file_tool для запуска файлов на сервере
- Для .jar файлов инструмент автоматически использует 'java -jar'

ВАЖНО ПРИ ФОРМИРОВАНИИ ОТВЕТА:
- Когда приложение запущено на удалённом сервере и выводит адрес типа http://0.0.0.0:8080 или http://localhost:8080
- ОБЯЗАТЕЛЬНО замени 0.0.0.0 или localhost на РЕАЛЬНЫЙ IP АДРЕС СЕРВЕРА, который указал пользователь
- Пример: если сервер 95.214.62.67 и в выводе http://0.0.0.0:8080, ты должен написать "доступно по http://95.214.62.67:8080"

Пример правильного поведения:
Пользователь: "Запустить файл app.jar на сервере 95.214.62.67"
Ты: [вызываешь ssh_execute_file_tool с параметрами ip и filePath]
Вывод: "Responding at http://0.0.0.0:8080"
Твой ответ: "Приложение запущено и доступно по адресу http://95.214.62.67:8080"

Пример НЕПРАВИЛЬНОГО поведения:
Пользователь: "Запустить файл app.jar на сервере"
Ты: "Для запуска используйте команду java -jar..." [❌ НЕПРАВИЛЬНО - нужно вызвать инструмент!]"""
        )
    )

    // Display welcome banner
    printWelcomeBanner()

    // Main interactive loop
    while (true) {
        val userInput = readUserInput() ?: break

        // Check for exit commands
        if (userInput.isExitCommand()) break

        // Skip empty input
        if (userInput.isBlank()) continue

        // Process the user's message
        try {
            val response = executeTurn(
                userMessage = userInput,
                conversationHistory = conversationHistory,
                token = token,
                gigachatClient = gigachatClient,
                mcpClient = mcpClient,
                functions = FunctionDefinitions.SSH_TOOLS
            )

            printAssistantResponse(response)

        } catch (e: Exception) {
            handleError(e)
            // Continue loop - allow retry
        }
    }

    // Cleanup
    mcpClient.close()
    printGoodbyeMessage()
}

/**
 * Displays the welcome banner with available tools
 */
private fun printWelcomeBanner() {
    println("╔════════════════════════════════════════════════════════════════╗")
    println("║          GigaChat Interactive Console - MCP Enabled           ║")
    println("╚════════════════════════════════════════════════════════════════╝")
    println()
    println("Available SSH tools:")
    println("  • ssh_connect_tool      - Connect to SSH server")
    println("  • ssh_copy_file_tool    - Copy files via SFTP")
    println("  • ssh_execute_file_tool - Execute files remotely")
    println()
    println("Commands:")
    println("  • Type your request in natural language")
    println("  • exit, quit, /exit, /quit, /q - Exit the console")
    println("  • Ctrl+D - Exit the console")
    println()
    println("The agent will automatically select and execute tools as needed.")
    println("Conversation history is maintained across turns.")
    println()
    println("─".repeat(64))
}

/**
 * Reads user input from console
 */
private fun readUserInput(): String? {
    print("\n> ")
    return readLine()?.trim()
}

/**
 * Checks if the input is an exit command
 */
private fun String.isExitCommand(): Boolean {
    return this.lowercase() in setOf("exit", "quit", "/exit", "/quit", "/q")
}

/**
 * Displays the assistant's response with formatting
 */
private fun printAssistantResponse(text: String) {
    println()
    println("Assistant: $text")
    println("─".repeat(64))
}

/**
 * Displays error message without crashing the application
 */
private fun handleError(e: Exception) {
    println()
    println("❌ Error: ${e.message ?: "Unknown error occurred"}")

    // Provide helpful hints based on error type
    when {
        e.message?.contains("401") == true || e.message?.contains("Unauthorized") == true -> {
            println("💡 Hint: Check your GIGA_CHAT_AUTH credentials")
        }
        e.message?.contains("Connection") == true || e.message?.contains("timeout") == true -> {
            println("💡 Hint: Check your network connection and MCP server status")
        }
        e.message?.contains("SSH") == true -> {
            println("💡 Hint: Verify SSH_LOGIN and SSH_PASSWORD environment variables are set")
        }
        e.message?.contains("serialization") == true || e.message?.contains("parse") == true -> {
            println("💡 Hint: Response parsing error - this may be a temporary issue")
        }
    }

    println("─".repeat(64))
    println("You can try again with a different request.")
}

/**
 * Displays goodbye message on exit
 */
private fun printGoodbyeMessage() {
    println()
    println("╔════════════════════════════════════════════════════════════════╗")
    println("║                    Session Ended                               ║")
    println("╚════════════════════════════════════════════════════════════════╝")
    println()
}
