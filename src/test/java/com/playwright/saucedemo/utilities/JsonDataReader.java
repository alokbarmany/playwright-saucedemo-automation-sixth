package com.playwright.saucedemo.utilities;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.playwright.saucedemo.models.User;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class to read test data from JSON files
 */
public class JsonDataReader {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Pattern PATH_PART_PATTERN = Pattern.compile("([^\\[]+)(?:\\[(\\d+)\\])?");
    private static final ThreadLocal<List<Map<String, Object>>> TEST_DATA_ROWS_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Map<String, Object>> TEST_DATA_HOLDER = new ThreadLocal<>();

    private static InputStream getResourceStream(String resourcePath) throws IOException {
        InputStream inputStream = JsonDataReader.class.getClassLoader().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new IOException("Resource not found: " + resourcePath);
        }
        return inputStream;
    }

    /**
     * Read users from JSON file
     * 
     * @param resourcePath path to the JSON file in resources folder
     * @return List of User objects
     */
    public static List<User> readUsers(String resourcePath) throws IOException {
        InputStream inputStream = getResourceStream(resourcePath);

        return objectMapper.readValue(inputStream, new TypeReference<List<User>>() {
        });
    }

    /**
     * Read JSON as a root array.
     *
     * @param resourcePath path to JSON in resources
     * @return root array node
     * @throws IOException if resource missing or root is not an array
     */
    public static JsonNode readRootArray(String resourcePath) throws IOException {
        JsonNode root = objectMapper.readTree(getResourceStream(resourcePath));
        if (root == null || !root.isArray()) {
            throw new IOException("Expected root JSON array in file: " + resourcePath);
        }
        return root;
    }

    /**
     * Return size of root JSON array.
     */
    public static int getRootArrayCount(String resourcePath) throws IOException {
        return readRootArray(resourcePath).size();
    }

    /**
     * Load one JSON array row into ThreadLocal test data map.
     *
     * @param resourcePath path to JSON file in resources
     * @param rowIndex     1-based row index from root array
     * @throws IOException if JSON cannot be loaded
     */
    public static void loadTestData(String resourcePath, int rowIndex) throws IOException {
        loadAllTestData(resourcePath);
        setCurrentRow(rowIndex);
    }

    /**
     * Load first row from JSON array into ThreadLocal test data map.
     */
    public static void loadTestData(String resourcePath) throws IOException {
        loadTestData(resourcePath, 1);
    }

    /**
     * Load full JSON root array into ThreadLocal rows holder.
     */
    public static void loadAllTestData(String resourcePath) throws IOException {
        JsonNode root = readRootArray(resourcePath);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (JsonNode rowNode : root) {
            Map<String, Object> rowData = objectMapper.convertValue(rowNode, new TypeReference<Map<String, Object>>() {
            });
            rows.add(rowData == null ? new HashMap<>() : rowData);
        }
        TEST_DATA_ROWS_HOLDER.set(rows);
        if (!rows.isEmpty()) {
            TEST_DATA_HOLDER.set(rows.get(0));
        }
    }

    /**
     * Set current ThreadLocal row from the loaded full rows list.
     *
     * @param rowIndex 1-based row index
     */
    public static void setCurrentRow(int rowIndex) {
        List<Map<String, Object>> rows = TEST_DATA_ROWS_HOLDER.get();
        if (rows == null || rows.isEmpty()) {
            throw new IllegalStateException("Test data rows are not loaded in ThreadLocal context");
        }
        if (rowIndex < 1 || rowIndex > rows.size()) {
            throw new IllegalArgumentException(
                    "Row index " + rowIndex + " is out of range. Total rows: " + rows.size());
        }
        TEST_DATA_HOLDER.set(rows.get(rowIndex - 1));
    }

    /**
     * Return full ThreadLocal JSON array rows.
     */
    public static List<Map<String, Object>> getAllTestData() {
        return TEST_DATA_ROWS_HOLDER.get();
    }

    /**
     * Return current ThreadLocal test data map.
     */
    public static Map<String, Object> getTestData() {
        return TEST_DATA_HOLDER.get();
    }

    /**
     * Clear ThreadLocal test data to avoid memory leaks.
     */
    public static void clearTestData() {
        TEST_DATA_ROWS_HOLDER.remove();
        TEST_DATA_HOLDER.remove();
    }

    /**
     * Resolve a nested JSON path (dot notation with optional array indexes),
     * for example: address.state, profile.permissions[0].name
     *
     * @param node JSON node to evaluate
     * @param path dotted path
     * @return resolved value as text, or null if not found
     */
    public static String getValueByPath(JsonNode node, String path) {
        if (node == null || path == null || path.isBlank()) {
            return null;
        }

        JsonNode current = node;
        String[] parts = path.split("\\.");
        for (String rawPart : parts) {
            Matcher matcher = PATH_PART_PATTERN.matcher(rawPart.trim());
            if (!matcher.matches()) {
                return null;
            }

            String field = matcher.group(1);
            String idx = matcher.group(2);

            if (current == null || !current.has(field)) {
                return null;
            }
            current = current.get(field);

            if (idx != null) {
                if (!current.isArray()) {
                    return null;
                }
                int index = Integer.parseInt(idx);
                if (index < 0 || index >= current.size()) {
                    return null;
                }
                current = current.get(index);
            }
        }

        if (current == null || current.isNull()) {
            return null;
        }
        if (current.isValueNode()) {
            return current.asText();
        }
        return current.toString();
    }

    /**
     * Read users from testdata/users.json
     * 
     * @return List of User objects
     */
    public static List<User> readDefaultUsers() throws IOException {
        return readUsers("testdata/users.json");
    }

    /**
     * Get a user by username
     * 
     * @param resourcePath path to the JSON file
     * @param username     username to search for
     * @return User object or null if not found
     */
    public static User getUserByUsername(String resourcePath, String username) throws IOException {
        List<User> users = readUsers(resourcePath);
        return users.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get a user by username from default users.json
     * 
     * @param username username to search for
     * @return User object or null if not found
     */
    public static User getDefaultUserByUsername(String username) throws IOException {
        return getUserByUsername("testdata/users.json", username);
    }

    /**
     * Get the first user from specified JSON file
     * 
     * @param filePath path to the JSON file
     * @return First User object
     * @throws IOException if file not found or no users exist
     */
    public static User getFirstUserFromFile(String filePath) throws IOException {
        List<User> users = readUsers(filePath);
        if (users.isEmpty()) {
            throw new IOException("No users found in JSON file: " + filePath);
        }
        return users.get(0);
    }

    /**
     * Get the first user from default users.json
     * 
     * @return First User object
     * @throws IOException if file not found or no users exist
     */
    public static User getFirstUser() throws IOException {
        return getFirstUserFromFile("testdata/users.json");
    }

    /**
     * Get a specific user by index from specified JSON file
     * 
     * @param filePath path to the JSON file
     * @param index    1-based index of user to retrieve
     * @return User object at specified index
     * @throws IOException              if file not found
     * @throws IllegalArgumentException if index is out of range
     */
    public static User getUserByIndexFromFile(String filePath, int index) throws IOException {
        List<User> users = readUsers(filePath);
        if (index < 1 || index > users.size()) {
            throw new IllegalArgumentException(
                    "User index " + index + " is out of range. Total users: " + users.size());
        }
        return users.get(index - 1);
    }

    /**
     * Get a specific user by index from default users.json
     * 
     * @param index 1-based index of user to retrieve
     * @return User object at specified index
     * @throws IOException              if file not found
     * @throws IllegalArgumentException if index is out of range
     */
    public static User getUserByIndex(int index) throws IOException {
        return getUserByIndexFromFile("testdata/users.json", index);
    }

    /**
     * Convert current ThreadLocal test data map to User model.
     */
    public static User getUserFromTestData() {
        Map<String, Object> data = getTestData();
        if (data == null || data.isEmpty()) {
            return null;
        }
        return objectMapper.convertValue(data, User.class);
    }
}
