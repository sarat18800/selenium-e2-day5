package com.company.cucumber.hooks;

import com.company.driver.DriverManager;
import com.company.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber hooks.
 * @Before  runs before every scenario, @After after every scenario (even if it fails).
 * order = smaller runs first for @Before. value = tag expression -> hook runs only for those tags.
 */
public class Hooks {
    private static final Logger log = LogManager.getLogger(Hooks.class);

    @Before(order = 0)
    public void logStart(Scenario scenario) {
        log.info("START scenario: {} {}", scenario.getName(), scenario.getSourceTagNames());
    }

    // Tagged hook: runs only for @api scenarios
    @Before(value = "@api", order = 1)
    public void apiSetup() {
        log.info("API scenario - no browser will be opened");
    }

    // Screenshot is attached to the Cucumber HTML report when a step fails
    @AfterStep
    public void screenshotOnFailure(Scenario scenario) {
        if (scenario.isFailed() && DriverManager.hasDriver()) {
            scenario.attach(ScreenshotUtils.asBytes(), "image/png", "failure");
        }
    }

    @After
    public void tearDown(Scenario scenario) {
        log.info("END scenario: {} -> {}", scenario.getName(), scenario.getStatus());
        DriverManager.quit();
    }
}
