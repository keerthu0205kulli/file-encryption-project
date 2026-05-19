package com.example.encryptor;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class GuiApp {
    public static void showGui() {
        JFrame frame = new JFrame("File Encryptor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(480, 220);
        frame.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel fileLabel = new JLabel("File:");
        c.gridx = 0; c.gridy = 0; c.weightx = 0.0;
        frame.add(fileLabel, c);

        JTextField fileField = new JTextField();
        c.gridx = 1; c.gridy = 0; c.weightx = 1.0; c.gridwidth = 2;
        frame.add(fileField, c);

        JButton browseBtn = new JButton("Browse");
        c.gridx = 3; c.gridy = 0; c.weightx = 0.0; c.gridwidth = 1;
        frame.add(browseBtn, c);

        browseBtn.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                fileField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        JLabel pwdLabel = new JLabel("Password:");
        c.gridx = 0; c.gridy = 1;
        frame.add(pwdLabel, c);

        JPasswordField pwdField = new JPasswordField();
        c.gridx = 1; c.gridy = 1; c.gridwidth = 3;
        frame.add(pwdField, c);

        JButton encBtn = new JButton("Encrypt");
        c.gridx = 1; c.gridy = 2; c.gridwidth = 1;
        frame.add(encBtn, c);

        JButton decBtn = new JButton("Decrypt");
        c.gridx = 2; c.gridy = 2;
        frame.add(decBtn, c);

        encBtn.addActionListener(e -> {
            String path = fileField.getText().trim();
            char[] pwd = pwdField.getPassword();
            if (path.isEmpty() || pwd.length==0) {
                JOptionPane.showMessageDialog(frame, "Select file and enter password.");
                return;
            }
            Path in = Paths.get(path);
            Path out = Paths.get(path + ".enc");
            try {
                CryptoUtils.encryptFile(in, out, pwd);
                JOptionPane.showMessageDialog(frame, "Encrypted -> " + out.toString());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        decBtn.addActionListener(e -> {
            String path = fileField.getText().trim();
            char[] pwd = pwdField.getPassword();
            if (path.isEmpty() || pwd.length==0) {
                JOptionPane.showMessageDialog(frame, "Select file and enter password.");
                return;
            }
            Path in = Paths.get(path);
            Path out;
            if (path.endsWith(".enc")) out = Paths.get(path.substring(0, path.length()-4) + ".dec");
            else out = Paths.get(path + ".dec");
            try {
                CryptoUtils.decryptFile(in, out, pwd);
                JOptionPane.showMessageDialog(frame, "Decrypted -> " + out.toString());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
