package com.securechat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ServerPanel extends JPanel implements ChatServer.ServerUIUpdater {
    private JTextField portField;
    private JButton startBtn;
    private JButton stopBtn;
    private JLabel statusLabel;
    
    private DefaultListModel<String> userListModel;
    private JList<String> userList;
    
    private ChatServer server;
    private SecuritySettings settings;

    public ServerPanel(SecuritySettings settings) {
        this.settings = settings;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel controlPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Server Controls"));

        controlPanel.add(new JLabel("Listen Port:"));
        portField = new JTextField("8080");
        controlPanel.add(portField);

        controlPanel.add(new JLabel("Server Status:"));
        statusLabel = new JLabel("STOPPED");
        statusLabel.setForeground(Color.RED);
        controlPanel.add(statusLabel);
        
        startBtn = new JButton("Start Server");
        stopBtn = new JButton("Stop Server");
        stopBtn.setEnabled(false);

        startBtn.addActionListener(this::startServer);
        stopBtn.addActionListener(this::stopServer);

        controlPanel.add(startBtn);
        controlPanel.add(stopBtn);

        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Connected Users"));

        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void startServer(ActionEvent e) {
        try {
            int port = Integer.parseInt(portField.getText());
            String authCode = settings.getAuthCode();
            String aesKey = settings.getAesKey();
            server = new ChatServer(port, authCode, aesKey, this);
            server.startServer();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid port number");
        }
    }

    private void stopServer(ActionEvent e) {
        if (server != null) {
            server.stopServer();
        }
    }

    @Override
    public void onServerStarted() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("RUNNING");
            statusLabel.setForeground(new Color(0, 150, 0));
            startBtn.setEnabled(false);
            stopBtn.setEnabled(true);
            portField.setEnabled(false);
        });
    }

    @Override
    public void onServerStopped() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("STOPPED");
            statusLabel.setForeground(Color.RED);
            startBtn.setEnabled(true);
            stopBtn.setEnabled(false);
            portField.setEnabled(true);
            userListModel.clear();
        });
    }

    @Override
    public void onUserListChanged(String[] users) {
        SwingUtilities.invokeLater(() -> {
            userListModel.clear();
            for (String u : users) {
                userListModel.addElement(u);
            }
        });
    }
}
