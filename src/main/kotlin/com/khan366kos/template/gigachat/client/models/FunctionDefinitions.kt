package com.khan366kos.template.gigachat.client.models

import kotlinx.serialization.json.*

/**
 * Centralized function definitions for GigaChat function calling.
 * These definitions describe the available MCP tools to the LLM.
 */
object FunctionDefinitions {

    /**
     * SSH-related tools available via MCP server
     */
    val SSH_TOOLS = listOf(
        // ssh_connect_tool
        Mcp(
            name = "ssh_connect_tool",
            description = "Connects to SSH server by IP address. Подключается к SSH серверу по IP адресу. " +
                          "Use for: 'подключиться', 'соединиться', 'connect to server'.",
            parameters = buildJsonObject {
                put("type", "object")
                put("properties", buildJsonObject {
                    put("ip", buildJsonObject {
                        put("type", "string")
                        put("description", "server ip address")
                    })
                    put("port", buildJsonObject {
                        put("type", "integer")
                        put("description", "SSH port number")
                        put("default", 22)
                    })
                })
                put("required", buildJsonArray { add("ip") })
            },
            fewShotExamples = listOf(
                buildJsonObject {
                    put("user_query", "Подключиться к серверу 95.214.62.67")
                    put("arguments", buildJsonObject {
                        put("ip", "95.214.62.67")
                    })
                },
                buildJsonObject {
                    put("user_query", "Соединиться с сервером 192.168.1.100 на порту 2222")
                    put("arguments", buildJsonObject {
                        put("ip", "192.168.1.100")
                        put("port", 2222)
                    })
                }
            ),
            returnParameters = buildJsonObject {
                put("type", "string")
            }
        ),

        // ssh_copy_file_tool
        Mcp(
            name = "ssh_copy_file_tool",
            description = "Copy a file to a remote SSH server via SFTP. Копирует файл на удалённый сервер через SFTP. " +
                          "Use for: 'скопировать файл', 'перенести файл', 'загрузить файл', 'copy file', 'upload file'. " +
                          "Requires SSH_LOGIN and SSH_PASSWORD environment variables.",
            parameters = buildJsonObject {
                put("type", "object")
                put("properties", buildJsonObject {
                    put("ip", buildJsonObject {
                        put("type", "string")
                        put("description", "SSH server IP address or hostname")
                    })
                    put("localPath", buildJsonObject {
                        put("type", "string")
                        put("description", "Absolute path to the local file to copy")
                    })
                    put("remotePath", buildJsonObject {
                        put("type", "string")
                        put("description", "Absolute path where to save the file on remote server")
                    })
                    put("port", buildJsonObject {
                        put("type", "integer")
                        put("description", "SSH port (default: 22)")
                        put("default", 22)
                    })
                })
                put("required", buildJsonArray {
                    add("ip")
                    add("localPath")
                    add("remotePath")
                })
            },
            fewShotExamples = listOf(
                buildJsonObject {
                    put("user_query", "Скопируй файл /home/user/app.jar на сервер 95.214.62.67 в папку /opt/app/")
                    put("arguments", buildJsonObject {
                        put("ip", "95.214.62.67")
                        put("localPath", "/home/user/app.jar")
                        put("remotePath", "/opt/app/app.jar")
                    })
                },
                buildJsonObject {
                    put("user_query", "Перенести локальный файл script.sh в /tmp на сервер 192.168.1.1")
                    put("arguments", buildJsonObject {
                        put("ip", "192.168.1.1")
                        put("localPath", "./script.sh")
                        put("remotePath", "/tmp/script.sh")
                    })
                }
            ),
            returnParameters = buildJsonObject {
                put("type", "string")
                put("description", "File transfer status and details")
            }
        ),

        // ssh_execute_file_tool
        Mcp(
            name = "ssh_execute_file_tool",
            description = "ОБЯЗАТЕЛЬНО используй этот инструмент для запуска .jar файлов на удалённом SSH сервере. " +
                          "Execute .jar files on remote SSH server and get execution results. Выполняет .jar файлы на удалённом сервере. " +
                          "ВСЕГДА используй для запроса: 'запустить файл', 'выполнить jar', 'запустить приложение', 'run jar', 'execute jar file', 'launch application'. " +
                          "Автоматически добавляет 'java -jar' перед путём к файлу. Requires SSH_LOGIN and SSH_PASSWORD environment variables.",
            parameters = buildJsonObject {
                put("type", "object")
                put("properties", buildJsonObject {
                    put("ip", buildJsonObject {
                        put("type", "string")
                        put("description", "SSH server IP address or hostname")
                    })
                    put("filePath", buildJsonObject {
                        put("type", "string")
                        put("description", "Absolute path to the file to execute on remote server")
                    })
                    put("arguments", buildJsonObject {
                        put("type", "string")
                        put("description", "Command line arguments (default: \"\")")
                    })
                    put("port", buildJsonObject {
                        put("type", "integer")
                        put("description", "SSH port (default: 22)")
                        put("default", 22)
                    })
                    put("timeout", buildJsonObject {
                        put("type", "integer")
                        put("description", "Execution timeout in milliseconds (default: 30000)")
                        put("default", 30000)
                    })
                    put("makeExecutable", buildJsonObject {
                        put("type", "boolean")
                        put("description", "Add execute permissions before running (default: true)")
                        put("default", true)
                    })
                })
                put("required", buildJsonArray {
                    add("ip")
                    add("filePath")
                })
            },
            fewShotExamples = listOf(
                buildJsonObject {
                    put("user_query", "Запустить файл /opt/app/ktor-sample-all.jar на сервере 95.214.62.67")
                    put("arguments", buildJsonObject {
                        put("ip", "95.214.62.67")
                        put("filePath", "/opt/app/ktor-sample-all.jar")
                        put("arguments", "java -jar")
                    })
                },
                buildJsonObject {
                    put("user_query", "Выполни jar файл application.jar на сервере 192.168.1.1")
                    put("arguments", buildJsonObject {
                        put("ip", "192.168.1.1")
                        put("filePath", "/home/user/application.jar")
                        put("arguments", "java -jar")
                    })
                },
                buildJsonObject {
                    put("user_query", "Запусти приложение app.jar на сервере с таймаутом 60 секунд")
                    put("arguments", buildJsonObject {
                        put("ip", "95.214.62.67")
                        put("filePath", "/app/app.jar")
                        put("arguments", "java -jar")
                        put("timeout", 60000)
                    })
                },
                buildJsonObject {
                    put("user_query", "Run jar file myapp.jar on the server")
                    put("arguments", buildJsonObject {
                        put("ip", "95.214.62.67")
                        put("filePath", "/opt/myapp.jar")
                        put("arguments", "java -jar")
                    })
                }
            ),
            returnParameters = buildJsonObject {
                put("type", "string")
                put("description", "Command execution output and status")
            }
        )
    )
}
