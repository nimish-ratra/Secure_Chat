package com.securechat;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class LoggerUtil {
    private static final String LOG_FILE = "server_logs.txt";
    private static JTextArea logTextArea;

    public static void setLogTextArea(JTextArea textArea) {
        logTextArea = textArea;
    }

    public static synchronized void log(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = "[" + timestamp + "] " + message;
        
        System.out.println(logEntry);
        
        if (logTextArea != null) {
            SwingUtilities.invokeLater(() -> {
                logTextArea.append(logEntry + "\n");
                logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
            });
        }
        
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(logEntry);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void clearLogs() {
        if (logTextArea != null) {
            SwingUtilities.invokeLater(() -> logTextArea.setText(""));
        }
    }
}
