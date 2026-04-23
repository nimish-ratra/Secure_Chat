package com.securechat;

import javax.swing.*;
import java.awt.*;

public class SecuritySettings extends JPanel {
    private JTextField aesKeyField;
    private JTextField authCodeField;

    public SecuritySettings() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Security Configurations");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(new JLabel("AES Encryption Key (Secret String):"), gbc);
        
        aesKeyField = new JTextField("MySuperSecretKey123");
        gbc.gridx = 1;
        add(aesKeyField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Server Authentication Code:"), gbc);
        
        authCodeField = new JTextField("SECURE123");
        gbc.gridx = 1;
        add(authCodeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JTextArea infoArea = new JTextArea(
            "Instructions:\n" +
            "1. Both Server and Client must use the same Authentication Code.\n" +
            "2. Both must use the same AES Encryption Key for messages to be readable.\n" +
            "3. The key is used via AES/ECB/PKCS5Padding.\n" +
            "4. Authentication uses plaintext initially, but message payloads are encrypted."
        );
        infoArea.setEditable(false);
        infoArea.setBackground(getBackground());
        infoArea.setBorder(BorderFactory.createTitledBorder("Info"));
        add(infoArea, gbc);
    }

    public String getAesKey() {
        return aesKeyField.getText();
    }

    public String getAuthCode() {
        return authCodeField.getText();
    }
}
