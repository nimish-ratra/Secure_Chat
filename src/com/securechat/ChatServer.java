package com.securechat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class ChatServer {
    private int port;
    private String authCode;
    private String aesKey;
    private ServerSocket serverSocket;
    private boolean isRunning;
    private CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private ExecutorService threadPool;
    private ServerUIUpdater uiUpdater;

    public interface ServerUIUpdater {
        void onServerStarted();
        void onServerStopped();
        void onUserListChanged(String[] users);
    }

    public ChatServer(int port, String authCode, String aesKey, ServerUIUpdater uiUpdater) {
        this.port = port;
        this.authCode = authCode;
        this.aesKey = aesKey;
        this.uiUpdater = uiUpdater;
        this.threadPool = Executors.newCachedThreadPool();
    }

    public void startServer() {
        try {
            serverSocket = new ServerSocket(port);
            isRunning = true;
            LoggerUtil.log("Server started on port " + port);
            if(uiUpdater != null) uiUpdater.onServerStarted();

            threadPool.execute(() -> {
                while (isRunning) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        LoggerUtil.log("New incoming connection: " + clientSocket.getInetAddress().getHostAddress());
                        ClientHandler handler = new ClientHandler(clientSocket, this);
                        clients.add(handler);
                        updateUserList();
                        threadPool.execute(handler);
                    } catch (IOException e) {
                        if (isRunning) {
                            LoggerUtil.log("Error accepting client: " + e.getMessage());
                        }
                    }
                }
            });
        } catch (IOException e) {
            LoggerUtil.log("Could not start server on port " + port + ": " + e.getMessage());
        }
    }

    public void stopServer() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            for (ClientHandler client : clients) {
                client.disconnect();
            }
            clients.clear();
            updateUserList();
            threadPool.shutdownNow();
            LoggerUtil.log("Server stopped.");
            if(uiUpdater != null) uiUpdater.onServerStopped();
        } catch (IOException e) {
            LoggerUtil.log("Error stopping server: " + e.getMessage());
        }
    }

    public void broadcast(String encryptedMessage, ClientHandler excludeClient) {
        for (ClientHandler client : clients) {
            if (client != excludeClient && client.isAuthenticated()) {
                client.sendMessage(encryptedMessage);
            }
        }
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
        updateUserList();
    }

    public void updateUserList() {
        if (uiUpdater != null) {
            List<String> names = clients.stream()
                .filter(ClientHandler::isAuthenticated)
                .map(ClientHandler::getUsername)
                .collect(Collectors.toList());
            uiUpdater.onUserListChanged(names.toArray(new String[0]));
        }
    }
    
    public String getAuthCode() { return authCode; }
    public String getAesKey() { return aesKey; }
    public boolean isRunning() { return isRunning; }
}
