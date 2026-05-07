package com.playwright.saucedemo.runners;

import com.playwright.saucedemo.utilities.ConfigLoader;
import com.playwright.saucedemo.utilities.ScenarioDataProvider;
import com.playwright.saucedemo.utilities.ScenarioExecutionPlanner;
import com.playwright.saucedemo.utilities.TagParser;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.Pickle;
import io.cucumber.testng.PickleWrapper;
import org.testng.annotations.DataProvider;

import java.util.ArrayList;
import java.util.List;

@CucumberOptions(features = "src/test/resources/feature", glue = {
        "com.playwright.saucedemo.stepdefinitions" }, plugin = { "pretty", "summary" },
        tags = "@valid_login_from_json")
public class CucumberTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        Object[][] baseScenarios = super.scenarios();
        String env = System.getProperty("env", "qa");
        ConfigLoader.load(env);

        ScenarioExecutionPlanner.reset();
        List<Object[]> expandedScenarios = new ArrayList<>();

        for (Object[] scenarioRow : baseScenarios) {
            ScenarioMeta meta = extractScenarioMeta(scenarioRow);
            String dataFileTag = TagParser.extractDataFilePath(meta.tagsString);

            if (dataFileTag == null) {
                expandedScenarios.add(scenarioRow);
                continue;
            }

            String resolvedDataFile = TagParser.resolveEnvPath(dataFileTag, env);
            String usersSelector = TagParser.extractUsersSelector(meta.tagsString);
            List<Integer> selectedIndexes = ScenarioDataProvider.resolveUserIndexes(resolvedDataFile, usersSelector);

            if (selectedIndexes.isEmpty()) {
                throw new IllegalStateException(
                        "No users matched selector '" + usersSelector + "' for scenario '" + meta.name
                                + "' and data file '" + resolvedDataFile + "'");
            }

            ScenarioExecutionPlanner.register(meta.name, selectedIndexes);
            for (int i = 0; i < selectedIndexes.size(); i++) {
                expandedScenarios.add(scenarioRow);
            }

            System.out.println("\n========== Scenario User Selection ==========");
            System.out.println("Scenario: " + meta.name);
            System.out.println("Data file: " + resolvedDataFile);
            System.out.println("Selector: " + (usersSelector == null ? "default:all-rows" : usersSelector));
            System.out.println("User indexes: " + selectedIndexes);
            System.out.println("Runs planned: " + selectedIndexes.size());
            System.out.println("============================================\n");
        }

        return expandedScenarios.toArray(new Object[0][]);
    }

    private ScenarioMeta extractScenarioMeta(Object[] scenarioRow) {
        String scenarioName = "unknown-scenario";
        String tagsString = "";

        if (scenarioRow.length > 0 && scenarioRow[0] instanceof PickleWrapper) {
            Pickle pickle = ((PickleWrapper) scenarioRow[0]).getPickle();
            if (pickle != null) {
                scenarioName = pickle.getName();
                tagsString = String.join(" ", pickle.getTags());
            }
        }

        return new ScenarioMeta(scenarioName, tagsString);
    }

    private static class ScenarioMeta {
        private final String name;
        private final String tagsString;

        private ScenarioMeta(String name, String tagsString) {
            this.name = name;
            this.tagsString = tagsString;
        }
    }
}
