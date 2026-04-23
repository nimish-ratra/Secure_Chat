package com.securechat;

import javax.swing.*;
import java.awt.*;

public class LogsPanel extends JPanel {
    private JTextArea logArea;

    public LogsPanel() {
        setLayout(new BorderLayout());
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(30, 30, 30));
        logArea.setForeground(new Color(0, 255, 0));
        
        LoggerUtil.setLogTextArea(logArea);

        JScrollPane scrollPane = new JScrollPane(logArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clearBtn = new JButton("Clear Logs");
        clearBtn.addActionListener(e -> LoggerUtil.clearLogs());
        bottomPanel.add(clearBtn);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
}
