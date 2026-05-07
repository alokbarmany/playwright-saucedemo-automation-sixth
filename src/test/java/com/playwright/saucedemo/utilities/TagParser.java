package com.playwright.saucedemo.utilities;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class to extract and process scenario tags
 */
public class TagParser {
    private static final Pattern DATA_FILE_PATTERN = Pattern.compile("(?:@)?dataFile:([^\\s]+)");
    private static final Pattern USERS_SELECTOR_PATTERN = Pattern.compile("(?:@)?users:([^\\s]+)");

    /**
     * Extract data file path from scenario tags
     * Example: @dataFile:env/qa/data/loginData.json
     * 
     * @param tagsString comma-separated tags string from scenario
     * @return data file path or null if not found
     */
    public static String extractDataFilePath(String tagsString) {
        if (tagsString == null || tagsString.isEmpty()) {
            return null;
        }

        Matcher matcher = DATA_FILE_PATTERN.matcher(tagsString);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * Parse environment placeholder in file path
     * Example: env/{env}/data/loginData.json -> env/qa/data/loginData.json
     * 
     * @param filePath file path with potential {env} placeholder
     * @param envValue environment value (e.g., 'qa', 'dev', 'prod')
     * @return resolved file path
     */
    public static String resolveEnvPath(String filePath, String envValue) {
        if (filePath == null) {
            return null;
        }
        if (envValue == null || envValue.isEmpty()) {
            envValue = "qa"; // default environment
        }
        return filePath.replace("{env}", envValue);
    }

    /**
     * Extract user selection expression from scenario tags.
     * Examples:
     * - @users:all
     * - @users:count=5
     * - @users:username=standard_user,visual_user
    * - @users:where=address.state=NJ
    * - @users:where=permissions[0].name=checkout
     *
     * @param tagsString combined tags string
     * @return user selector value or null if not present
     */
    public static String extractUsersSelector(String tagsString) {
        if (tagsString == null || tagsString.isEmpty()) {
            return null;
        }

        Matcher matcher = USERS_SELECTOR_PATTERN.matcher(tagsString);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
