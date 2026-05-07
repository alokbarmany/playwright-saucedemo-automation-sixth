package com.playwright.saucedemo.utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores per-scenario user index plans built in the TestNG data provider,
 * then serves the next user index when hooks execute each scenario run.
 */
public class ScenarioExecutionPlanner {

    private static final Map<String, List<Integer>> SCENARIO_USER_INDEXES = new HashMap<>();
    private static final Map<String, Integer> SCENARIO_CURSOR = new HashMap<>();

    private ScenarioExecutionPlanner() {
    }

    public static synchronized void reset() {
        SCENARIO_USER_INDEXES.clear();
        SCENARIO_CURSOR.clear();
    }

    public static synchronized void register(String scenarioName, List<Integer> indexes) {
        SCENARIO_USER_INDEXES.put(scenarioName, new ArrayList<>(indexes));
        SCENARIO_CURSOR.put(scenarioName, 0);
    }

    public static synchronized int nextIndex(String scenarioName) {
        List<Integer> indexes = SCENARIO_USER_INDEXES.get(scenarioName);
        if (indexes == null || indexes.isEmpty()) {
            return 1;
        }

        int cursor = SCENARIO_CURSOR.getOrDefault(scenarioName, 0);
        int safeCursor = Math.min(cursor, indexes.size() - 1);
        int selectedIndex = indexes.get(safeCursor);
        SCENARIO_CURSOR.put(scenarioName, cursor + 1);
        return selectedIndex;
    }
}
