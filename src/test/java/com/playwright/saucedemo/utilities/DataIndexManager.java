package com.playwright.saucedemo.utilities;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the current data entry index for parameterized test execution
 * This allows step definitions to access the correct data set for each scenario run
 */
public class DataIndexManager {
    private static final ThreadLocal<Integer> currentIndex = ThreadLocal.withInitial(() -> 0);

    /**
     * Set the current data index (1-based)
     * 
     * @param index 1-based index of the data entry
     */
    public static void setCurrentIndex(int index) {
        currentIndex.set(index);
    }

    /**
     * Get the current data index (1-based)
     * 
     * @return current 1-based index
     */
    public static int getCurrentIndex() {
        return currentIndex.get();
    }

    /**
     * Reset the index
     */
    public static void reset() {
        currentIndex.set(0);
    }

    /**
     * Clear the thread local
     */
    public static void clear() {
        currentIndex.remove();
    }
}
