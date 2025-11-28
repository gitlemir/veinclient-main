package com.krisstal.crybaby.Other;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

public class roleclass {
    public static boolean isOwner;
    private static final String PASTEBIN_URL = "https://pastebin.com/raw/LyCyFqLt";
    public static void init() {
        String uuid = CheckingUUID.getUUID();
        isOwner = uuid != null && checkUUID(uuid);
    }
    private static boolean checkUUID(String uuid) {
        try {
            URL url = new URL(PASTEBIN_URL);
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);

            if (conn.getResponseCode() == 200) {
                try (BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()))) {

                    Set<String> validUUIDs = new HashSet<>();
                    String line;
                    while ((line = in.readLine()) != null) {
                        validUUIDs.add(line.trim().toLowerCase());
                    }

                    return validUUIDs.contains(uuid.toLowerCase());
                }
            }
        } catch (Exception e) {
            System.err.println("Owner check failed: " + e.getMessage());
        }
        return false;
    }
}
