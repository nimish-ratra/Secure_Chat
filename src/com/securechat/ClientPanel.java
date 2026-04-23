package com.securechat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ClientPanel extends JPanel implements ChatClient.ClientUIUpdater {
    private JTextField ipField, portField, userField;
    private JButton connectBtn, disconnectBtn, sendBtn;
    private JTextArea chatArea;
    private JTextField inputField;
    private JLabel statusLabel;
    
    private ChatClient client;
    private SecuritySettings settings;

    public ClientPanel(SecuritySettings settings) {
        this.settings = settings;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Connection Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("IP:"));
        ipField = new JTextField("127.0.0.1", 8);
        topPanel.add(ipField);
        
        topPanel.add(new JLabel("Port:"));
        portField = new JTextField("8080", 4);
        topPanel.add(portField);

        topPanel.add(new JLabel("Username:"));
        userField = new JTextField("User" + (int)(Math.random()*100), 8);
        topPanel.add(userField);

        connectBtn = new JButton("Connect");
        disconnectBtn = new JButton("Disconnect");
        disconnectBtn.setEnabled(false);
        
        statusLabel = new JLabel("DISCONNECTED");
        statusLabel.setForeground(Color.RED);

        topPanel.add(connectBtn);
        topPanel.add(disconnectBtn);
        topPanel.add(statusLabel);

        // Center Chat Area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(chatArea);

        // Bottom Input Panel
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        inputField = new JTextField();
        inputField.setEnabled(false);
        sendBtn = new JButton("Send");
        sendBtn.setEnabled(false);
        
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        connectBtn.addActionListener(this::connect);
        disconnectBtn.addActionListener(e -> disconnect());
        sendBtn.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage()); // Enter key
    }

    private void connect(ActionEvent e) {
        String ip = ipField.getText();
        int port;
        try {
            port = Integer.parseInt(portField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid port");
            return;
        }
        String user = userField.getText();
        String authCode = settings.getAuthCode();
        String aesKey = settings.getAesKey();

        client = new ChatClient(ip, port, user, authCode, aesKey, this);
        new Thread(() -> client.connect()).start();
    }

    private void disconnect() {
        if (client != null) {
            client.disconnect();
        }
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (!text.isEmpty() && client != null && client.isConnected()) {
            client.sendMessage(text);
            inputField.setText("");
            appendMessage("Me: " + text);
        }
    }

    @Override
    public void onConnected() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("CONNECTED");
            statusLabel.setForeground(new Color(0, 150, 0));
            connectBtn.setEnabled(false);
            disconnectBtn.setEnabled(true);
            ipField.setEnabled(false);
            portField.setEnabled(false);
            userField.setEnabled(false);
            inputField.setEnabled(true);
            sendBtn.setEnabled(true);
            inputField.requestFocus();
        });
    }

    @Override
    public void onDisconnected(String reason) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("DISCONNECTED");
            statusLabel.setForeground(Color.RED);
            connectBtn.setEnabled(true);
            disconnectBtn.setEnabled(false);
            ipField.setEnabled(true);
            portField.setEnabled(true);
            userField.setEnabled(true);
            inputField.setEnabled(false);
            sendBtn.setEnabled(false);
            if(reason != null) {
                appendMessage("System: " + reason);
            }
        });
    }

    @Override
    public void onMessageReceived(String message) {
        SwingUtilities.invokeLater(() -> appendMessage(message));
    }

    private void appendMessage(String msg) {
        chatArea.append(msg + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
