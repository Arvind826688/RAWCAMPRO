package com.raw.camera.remote

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * A very simple single-threaded HTTP Server for local remote control.
 * Security Warning: Only expose on secured local hotspot.
 */
class RemoteControlServer(
    private val port: Int = 8080,
    private val onRecordStart: () -> Unit,
    private val onRecordStop: () -> Unit
) {
    private var serverSocket: ServerSocket? = null
    private var isRunning = false

    fun start() {
        if (isRunning) return
        isRunning = true
        
        thread {
            try {
                serverSocket = ServerSocket(port)
                while (isRunning) {
                    val client = serverSocket?.accept() ?: break
                    handleClient(client)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun handleClient(socket: Socket) {
        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val line = reader.readLine() // GET /record HTTP/1.1
            
            if (line != null) {
                val parts = line.split(" ")
                if (parts.size >= 2) {
                    val path = parts[1]
                    val response = when (path) {
                        "/record" -> {
                            onRecordStart()
                            "HTTP/1.1 200 OK\r\n\r\nRecording Started"
                        }
                        "/stop" -> {
                            onRecordStop()
                            "HTTP/1.1 200 OK\r\n\r\nRecording Stopped"
                        }
                        "/" -> {
                             "HTTP/1.1 200 OK\r\nContent-Type: text/html\r\n\r\n<html><body><h1>RawCam Remote</h1><button onclick='fetch(\"/record\")'>Record</button><br><br><button onclick='fetch(\"/stop\")'>Stop</button></body></html>"
                        }
                        else -> "HTTP/1.1 404 Not Found\r\n\r\n404"
                    }
                    
                    val writer = PrintWriter(socket.getOutputStream())
                    writer.print(response)
                    writer.flush()
                }
            }
            socket.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop() {
        isRunning = false
        try {
            serverSocket?.close()
        } catch (e: Exception) {}
    }
}
