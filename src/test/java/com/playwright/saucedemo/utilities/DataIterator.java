package com.playwright.saucedemo.utilities;

/**
 * Thread-local iterator context for currently selected data row.
 */
public class DataIterator {

    private static final ThreadLocal<Integer> CURRENT_INDEX = ThreadLocal.withInitial(() -> 1);

    private DataIterator() {
    }

    public static void setCurrentIndex(int index) {
        CURRENT_INDEX.set(index);
    }

    public static int getCurrentIndex() {
        return CURRENT_INDEX.get();
    }

    public static void clear() {
        CURRENT_INDEX.remove();
    }
}
