package com.securechat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    private String ip;
    private int port;
    private String username;
    private String authCode;
    private String aesKey;
    private ClientUIUpdater uiUpdater;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean connected;

    public interface ClientUIUpdater {
        void onConnected();
        void onDisconnected(String reason);
        void onMessageReceived(String message);
    }

    public ChatClient(String ip, int port, String username, String authCode, String aesKey, ClientUIUpdater uiUpdater) {
        this.ip = ip;
        this.port = port;
        this.username = username;
        this.authCode = authCode;
        this.aesKey = aesKey;
        this.uiUpdater = uiUpdater;
    }

    public void connect() {
        try {
            socket = new Socket(ip, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Send authentication
            out.println("AUTH:" + username + ":" + authCode);

            String authResponse = in.readLine();
            if ("SERVER:AUTH_SUCCESS".equals(authResponse)) {
                connected = true;
                if(uiUpdater != null) uiUpdater.onConnected();
                
                // Send join broadcast
                sendMessage("has joined the chat!");

                // Start listening for incoming messages
                new Thread(this::listenForMessages).start();
            } else {
                if(uiUpdater != null) uiUpdater.onDisconnected("Authentication failed.");
                disconnect();
            }
        } catch (IOException e) {
            if(uiUpdater != null) uiUpdater.onDisconnected("Could not connect to server: " + e.getMessage());
        }
    }

    private void listenForMessages() {
        try {
            String encryptedMsg;
            while ((encryptedMsg = in.readLine()) != null) {
                String decrypted = CryptoUtils.decrypt(encryptedMsg, aesKey);
                if (decrypted != null) {
                    if(uiUpdater != null) uiUpdater.onMessageReceived(decrypted);
                } else {
                    if(uiUpdater != null) uiUpdater.onMessageReceived("[Encrypted Message - Could not decrypt]");
                }
            }
        } catch (IOException e) {
            if (connected) {
                if(uiUpdater != null) uiUpdater.onDisconnected("Connection to server lost.");
            }
        } finally {
            disconnect();
        }
    }

    public void sendMessage(String msg) {
        if (out != null && connected) {
            String fullMessage = username + ": " + msg;
            String encrypted = CryptoUtils.encrypt(fullMessage, aesKey);
            out.println(encrypted);
        }
    }

    public void disconnect() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
            if(uiUpdater != null) uiUpdater.onDisconnected(null);
        } catch (IOException e) {
            // Ignore
        }
    }

    public boolean isConnected() {
        return connected;
    }
}
