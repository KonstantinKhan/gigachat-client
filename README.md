# GigaChat Client

This is a standalone client application that integrates with the GigaChat API and Model Context Protocol (MCP) to enable AI-powered SSH operations.

## Prerequisites

Before running the application, you need to set up the following environment variables:

- `GIGA_CHAT_AUTH`: Your GigaChat API authentication token
- `SSH_LOGIN`: SSH login username (optional, but SSH operations will fail without it)
- `SSH_PASSWORD`: SSH password (optional, but SSH operations will fail without it)

## How to Run

### Using Gradle

```bash
./gradlew run
```

This will start the interactive mode by default.

### Demo Mode

To run in demo mode with a predefined request:

```bash
./gradlew run --args="--demo"
```

### Building the Application

To build a standalone JAR file:

```bash
./gradlew build
```

The executable JAR will be created in `build/libs/`.

## Features

- Interactive mode: Multi-turn conversation with the GigaChat agent
- Demo mode: Single hardcoded request with detailed logging
- SSH tools integration via MCP server
  - Connect to SSH servers
  - Copy files to/from remote servers
  - Execute files on remote servers

## Architecture

The application follows a pipeline approach:
1. Authenticate with GigaChat
2. Connect to MCP server
3. Process user requests through GigaChat LLM
4. Execute MCP tools as needed
5. Return results to the user
