package com.example.encryptor;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.Console;

public class Main {
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                // no args -> launch GUI
                javax.swing.SwingUtilities.invokeLater(() -> {
                    GuiApp.showGui();
                });
                return;
            }

            // CLI mode: usage:
            // java -jar file-encryptor.jar encrypt input output
            // java -jar file-encryptor.jar decrypt input output
            if (args.length != 3) {
                System.err.println("Usage:");
                System.err.println("  encrypt <input-file> <output-file>");
                System.err.println("  decrypt <input-file> <output-file>");
                System.exit(2);
            }
            String cmd = args[0];
            Path in = Paths.get(args[1]);
            Path out = Paths.get(args[2]);

            Console console = System.console();
            char[] pwd;
            if (console != null) {
                if (cmd.equalsIgnoreCase("encrypt")) {
                    pwd = console.readPassword("Enter password: ");
                    char[] confirm = console.readPassword("Confirm password: ");
                    if (!java.util.Arrays.equals(pwd, confirm)) {
                        System.err.println("Passwords do not match. Aborting.");
                        System.exit(3);
                    }
                } else {
                    pwd = console.readPassword("Enter password: ");
                }
            } else {
                // fallback (not secure) — read from stdin
                System.out.print("Enter password: ");
                pwd = System.console()==null?System.console().readPassword() : new java.io.BufferedReader(new java.io.InputStreamReader(System.in)).readLine().toCharArray();
            }

            if ("encrypt".equalsIgnoreCase(cmd)) {
                CryptoUtils.encryptFile(in, out, pwd);
                System.out.println("Encrypted -> " + out.toString());
            } else if ("decrypt".equalsIgnoreCase(cmd)) {
                CryptoUtils.decryptFile(in, out, pwd);
                System.out.println("Decrypted -> " + out.toString());
            } else {
                System.err.println("Unknown command: " + cmd);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
