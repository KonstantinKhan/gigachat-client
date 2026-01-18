package com.khan366kos.template.gigachat.client

import com.khan366kos.template.gigachat.client.models.FunctionDefinitions
import com.khan366kos.template.gigachat.client.service.GigaChatApi
import com.khan366kos.template.gigachat.client.service.MCPClient

/**
 * Demo mode that runs a single hardcoded request with detailed step-by-step logging.
 * Preserves the original behavior for demonstration and testing purposes.
 */
suspend fun runDemoMode() {
    println("=== GigaChat-MCP Pipeline Demo ===\n")

    // 1. Authenticate with GigaChat
    println("Step 1: Authenticating with GigaChat...")
    val gigachatClient = GigaChatApi()
    val token = gigachatClient.auth().accessToken
    println("✓ Authentication successful\n")

    // 2. Create MCP client and connect
    println("Step 2: Connecting to MCP server...")
    val mcpClient = MCPClient()
    mcpClient.connect()
    println("✓ MCP connection established\n")

    // 3. User request (hardcoded for demo)
    val userMessage = "Подключиться к серверу 95.214.62.67"
    println("Step 3: User request")
    println("User: $userMessage\n")

    // 4. Initialize conversation history with system prompt
    val conversationHistory = mutableListOf<com.khan366kos.template.gigachat.client.models.MessageRequest>(
        com.khan366kos.template.gigachat.client.models.MessageRequest(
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

    // 5. Execute turn with detailed logging
    println("Step 4: Processing request through GigaChat-MCP pipeline...")

    try {
        val response = executeTurn(
            userMessage = userMessage,
            conversationHistory = conversationHistory,
            token = token,
            gigachatClient = gigachatClient,
            mcpClient = mcpClient,
            functions = FunctionDefinitions.SSH_TOOLS
        )

        // 6. Display final result
        println("\nStep 5: Final Result")
        println("=".repeat(50))
        println("Assistant: $response")
        println("=".repeat(50))

        println("\nConversation history (${conversationHistory.size} messages):")
        conversationHistory.forEachIndexed { index, msg ->
            val preview = msg.content?.take(50) ?: msg.functionCall?.name ?: ""
            println("  ${index + 1}. [${msg.role}] $preview...")
        }

    } catch (e: Exception) {
        println("\n❌ ERROR: ${e.message}")
        e.printStackTrace()
    }

    mcpClient.close()
    println("\n=== Demo completed ===")
}
