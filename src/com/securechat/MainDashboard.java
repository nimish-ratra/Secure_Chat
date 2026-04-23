package com.securechat;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel for a more native, professional look
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            new MainDashboard().setVisible(true);
        });
    }

    public MainDashboard() {
        setTitle("SecureChat Dashboard - Cybersecurity Demo");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        LogsPanel logsPanel = new LogsPanel();
        SecuritySettings settings = new SecuritySettings();
        
        ServerPanel serverPanel = new ServerPanel(settings);
        ClientPanel clientPanel = new ClientPanel(settings);

        tabbedPane.addTab("Server Control", serverPanel);
        tabbedPane.addTab("Client Chat", clientPanel);
        tabbedPane.addTab("System Logs", logsPanel);
        tabbedPane.addTab("Security Settings", settings);

        add(tabbedPane, BorderLayout.CENTER);
        
        LoggerUtil.log("SecureChat Dashboard Initialized.");
    }
}
