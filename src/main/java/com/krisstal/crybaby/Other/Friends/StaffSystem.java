package com.krisstal.crybaby.Other.Friends;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static com.krisstal.crybaby.ExampleMod.mc;

public class StaffSystem {
    private static final String Staff_FILE = "staff.txt";
    private static final String DIRECTORY = "azens";
    private static final Path StaffFile;

    static {
        Path directory = Paths.get(mc.gameDirectory.getPath(), DIRECTORY);
        directory.toFile().mkdirs();
        StaffFile = directory.resolve(Staff_FILE);
    }

    public static void toggleStaff(String nick) {
        try {
            if (isStaff(nick)) {
                removeStaffFromFile(nick);
            } else {
                addStaffToFile(nick);
            }
        } catch (IOException e) {
            System.err.println("Error managing friends: " + e.getMessage());
        }
    }

    public static boolean isStaff(String nick) {
        try {
            return isStaffInFile(nick);
        } catch (IOException e) {
            System.err.println("Error checking friends: " + e.getMessage());
            return false;
        }
    }

    private static void addStaffToFile(String nick) throws IOException {
        try (Writer writer = new BufferedWriter(new FileWriter(StaffFile.toFile(), true))) {
            writer.write(nick + "\n");
        }
    }

    private static void removeStaffFromFile(String nick) throws IOException {
        List<String> friends = new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(StaffFile)) {
            BufferedReader bufferedReader = new BufferedReader(reader);
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (!line.equals(nick)) {
                    friends.add(line);
                }
            }
        }
        try (Writer writer = new BufferedWriter(new FileWriter(StaffFile.toFile()))) {
            for (String friend : friends) {
                writer.write(friend + "\n");
            }
        }
    }

    private static boolean isStaffInFile(String nick) throws IOException {
        try (Reader reader = Files.newBufferedReader(StaffFile)) {
            BufferedReader bufferedReader = new BufferedReader(reader);
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (line.equals(nick)) {
                    return true;
                }
            }
        }
        return false;
    }

}