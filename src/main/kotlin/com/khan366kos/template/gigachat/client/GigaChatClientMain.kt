package com.khan366kos.template.gigachat.client

import kotlinx.coroutines.runBlocking

/**
 * Main entry point for GigaChat-MCP client.
 * Supports two modes:
 * - Interactive mode (default): Multi-turn conversation with the agent
 * - Demo mode (--demo flag): Single hardcoded request with detailed logging
 */
fun main(args: Array<String>): Unit = runBlocking {
    println("=== GigaChat-MCP Pipeline ===\n")

    // Validate GigaChat auth
    val gigaChatAuth = System.getenv("GIGA_CHAT_AUTH")
        ?: error("GIGA_CHAT_AUTH environment variable is not set")

    // Validate SSH credentials (warning only)
    val sshLogin = System.getenv("SSH_LOGIN")
    val sshPassword = System.getenv("SSH_PASSWORD")

    if (sshLogin == null || sshPassword == null) {
        println("⚠️  WARNING: SSH_LOGIN and/or SSH_PASSWORD not set. SSH tools will fail if invoked.\n")
    }

    // Determine mode from command line arguments
    val mode = when {
        args.contains("--demo") -> "demo"
        else -> "interactive"
    }

    // Route to appropriate mode
    when (mode) {
        "demo" -> runDemoMode()
        "interactive" -> runInteractiveMode()
    }
}