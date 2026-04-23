package com.securechat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ChatServer server;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private boolean authenticated = false;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Expect authentication string
            String authLine = in.readLine();
            if (authLine != null && authLine.startsWith("AUTH:")) {
                String[] parts = authLine.split(":", 3);
                if (parts.length == 3) {
                    String providedUser = parts[1];
                    String providedCode = parts[2];
                    
                    if (server.getAuthCode().equals(providedCode)) {
                        authenticated = true;
                        username = providedUser;
                        out.println("SERVER:AUTH_SUCCESS");
                        LoggerUtil.log("User '" + username + "' authenticated successfully.");
                        server.updateUserList();
                    } else {
                        out.println("SERVER:AUTH_FAILED");
                        LoggerUtil.log("Authentication failed for IP: " + socket.getInetAddress());
                        disconnect();
                        return;
                    }
                }
            } else {
                disconnect();
                return;
            }

            String message;
            while ((message = in.readLine()) != null) {
                LoggerUtil.log("Encrypted payload from " + username + ": " + message);
                // Attempt to decrypt for demonstration in logs
                String decrypted = CryptoUtils.decrypt(message, server.getAesKey());
                if (decrypted != null) {
                    LoggerUtil.log("Decrypted [Server-View]: " + decrypted);
                } else {
                    LoggerUtil.log("Decrypted [Server-View]: (Failed to decrypt)");
                }
                server.broadcast(message, this);
            }
        } catch (IOException e) {
            // Ignored, client disconnected
        } finally {
            if (authenticated && username != null) {
                LoggerUtil.log("User left: " + username);
            }
            server.removeClient(this);
            disconnect();
        }
    }

    public void sendMessage(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }

    public void disconnect() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            // ignore
        }
    }

    public boolean isAuthenticated() { return authenticated; }
    public String getUsername() { return username; }
}
