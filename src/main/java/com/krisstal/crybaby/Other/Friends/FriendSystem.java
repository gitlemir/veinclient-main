package com.krisstal.crybaby.Other.Friends;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static com.krisstal.crybaby.ExampleMod.mc;

public class FriendSystem {
    private static final String FRIENDS_FILE = "friends.txt";
    private static final String DIRECTORY = "azens";
    private static final Path friendsFile;

    static {
        Path directory = Paths.get(mc.gameDirectory.getPath(), DIRECTORY);
        directory.toFile().mkdirs();
        friendsFile = directory.resolve(FRIENDS_FILE);
    }

    public static void toggleFriend(String nick) {
        try {
            if (isFriend(nick)) {
                removeFriendFromFile(nick);
            } else {
                addFriendToFile(nick);
            }
        } catch (IOException e) {
        }
    }

    public static boolean isFriend(String nick) {
        try {
            return isFriendInFile(nick);
        } catch (IOException e) {
            return false;
        }
    }

    private static void addFriendToFile(String nick) throws IOException {
        try (Writer writer = new BufferedWriter(new FileWriter(friendsFile.toFile(), true))) {
            writer.write(nick + "\n");
        }
    }

    private static void removeFriendFromFile(String nick) throws IOException {
        List<String> friends = new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(friendsFile)) {
            BufferedReader bufferedReader = new BufferedReader(reader);
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (!line.equals(nick)) {
                    friends.add(line);
                }
            }
        }
        try (Writer writer = new BufferedWriter(new FileWriter(friendsFile.toFile()))) {
            for (String friend : friends) {
                writer.write(friend + "\n");
            }
        }
    }

    private static boolean isFriendInFile(String nick) throws IOException {
        try (Reader reader = Files.newBufferedReader(friendsFile)) {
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