package com.krisstal.crybaby.Other;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class CheckingUUID {
    public static String getUUID() {
        try {

            Process process = Runtime.getRuntime().exec(new String[]{
                    "powershell",
                    "-Command",
                    "(Get-WmiObject Win32_ComputerSystemProduct).UUID"
            });

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line.trim());
                }
            }

            int exitCode = process.waitFor();
            String uuid = output.toString();

            // Добавляем вывод в консоль
            System.out.println("[Rebalance Visuals] System UUID: " + uuid);

            if (exitCode != 0) {
                System.err.println("PowerShell error, exit code: " + exitCode);
                return null;
            }

            return uuid;
        } catch (Exception e) {
            System.err.println("UUID error: " + e.getMessage());
            return null;
        }
    }
}