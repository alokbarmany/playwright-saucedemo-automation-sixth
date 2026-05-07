package com.playwright.saucedemo.utilities;

import com.fasterxml.jackson.databind.JsonNode;
import com.playwright.saucedemo.models.User;
import java.io.IOException;
import java.util.*;

/**
 * Utility class to provide parameterized scenario data from JSON files
 * Generates multiple scenario instances based on data entries in JSON
 */
public class ScenarioDataProvider {

    /**
     * Load JSON data file and return list of users
     * 
     * @param filePath path to the JSON file
     * @return List of User objects from JSON file
     */
    public static List<User> loadUsersFromFile(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            return new ArrayList<>();
        }
        return JsonDataReader.readUsers(filePath);
    }

    /**
     * Get the count of data entries in a JSON file
     * 
     * @param filePath path to the JSON file
     * @return number of users in the JSON file
     */
    public static int getDataCount(String filePath) {
        try {
            List<User> users = loadUsersFromFile(filePath);
            return users.size();
        } catch (IOException e) {
            System.out.println("Error reading data file: " + filePath);
            return 0;
        }
    }

    /**
     * Get user at specific index (1-based)
     * 
     * @param filePath path to the JSON file
     * @param index    1-based index of the user
     * @return User object at the specified index
     */
    public static User getUserAtIndex(String filePath, int index) throws IOException {
        List<User> users = loadUsersFromFile(filePath);
        if (index > 0 && index <= users.size()) {
            return users.get(index - 1);
        }
        throw new IOException("User at index " + index + " not found in file: " + filePath);
    }

    /**
     * Resolve matching user indexes for a scenario selector.
    * Supported selectors:
    * - null or empty: all rows from the JSON array
     * - all: all users
     * - count=N: first N users
     * - username=u1,u2: only listed usernames
     *
     * @param filePath      data file path
     * @param usersSelector selector expression from @users: tag
     * @return 1-based matching user indexes
     */
    public static List<Integer> resolveUserIndexes(String filePath, String usersSelector) {
        try {
            JsonNode rootArray = JsonDataReader.readRootArray(filePath);
            int arrayCount = rootArray.size();
            if (arrayCount == 0) {
                return new ArrayList<>();
            }

            if (usersSelector == null || usersSelector.isBlank()) {
                List<Integer> indexes = new ArrayList<>();
                for (int i = 1; i <= arrayCount; i++) {
                    indexes.add(i);
                }
                return indexes;
            }

            String selector = usersSelector.trim();
            if ("all".equalsIgnoreCase(selector)) {
                List<Integer> allIndexes = new ArrayList<>();
                for (int i = 1; i <= arrayCount; i++) {
                    allIndexes.add(i);
                }
                return allIndexes;
            }

            if (selector.toLowerCase().startsWith("count=")) {
                int count = Integer.parseInt(selector.substring("count=".length()));
                int boundedCount = Math.max(0, Math.min(count, arrayCount));
                List<Integer> indexes = new ArrayList<>();
                for (int i = 1; i <= boundedCount; i++) {
                    indexes.add(i);
                }
                return indexes;
            }

            if (selector.toLowerCase().startsWith("username=")) {
                String rawList = selector.substring("username=".length());
                String[] names = rawList.split(",");
                Set<String> requested = new HashSet<>();
                for (String name : names) {
                    if (!name.isBlank()) {
                        requested.add(name.trim());
                    }
                }

                List<Integer> indexes = new ArrayList<>();
                for (int i = 0; i < arrayCount; i++) {
                    JsonNode row = rootArray.get(i);
                    String username = JsonDataReader.getValueByPath(row, "username");
                    if (username != null && requested.contains(username)) {
                        indexes.add(i + 1);
                    }
                }
                return indexes;
            }

            if (selector.toLowerCase().startsWith("where=")) {
                String expression = selector.substring("where=".length()).trim();
                int eqIndex = expression.indexOf('=');
                if (eqIndex <= 0 || eqIndex == expression.length() - 1) {
                    throw new IllegalArgumentException(
                            "Invalid where selector. Expected format: where=path.to.field=value");
                }

                String path = expression.substring(0, eqIndex).trim();
                String expected = expression.substring(eqIndex + 1).trim();
                List<Integer> indexes = new ArrayList<>();

                for (int i = 0; i < arrayCount; i++) {
                    JsonNode row = rootArray.get(i);
                    String actual = JsonDataReader.getValueByPath(row, path);
                    if (actual != null && expected.equals(actual)) {
                        indexes.add(i + 1);
                    }
                }
                return indexes;
            }

            throw new IllegalArgumentException("Unsupported @users selector: " + usersSelector);
        } catch (IOException e) {
            throw new RuntimeException("Unable to load users from file: " + filePath, e);
        }
    }
}
