package com.company.driver;

import com.company.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Driver Factory pattern.
 * ONE place decides which browser to create, based on config (browser / headless).
 * Tests never call "new ChromeDriver()" directly.
 * Selenium Manager downloads the matching driver binary automatically.
 */
public final class DriverFactory {
    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {}

    public static WebDriver createDriver(String browser) {
        boolean headless = ConfigReader.getBoolean("headless");
        String b = browser == null ? "chrome" : browser.toLowerCase();
        log.info("Creating {} driver (headless={})", b, headless);

        switch (b) {
            case "firefox": {
                FirefoxOptions ff = new FirefoxOptions();
                if (headless) ff.addArguments("-headless");
                return new FirefoxDriver(ff);
            }
            case "edge": {
                EdgeOptions edge = new EdgeOptions();
                if (headless) edge.addArguments("--headless=new");
                edge.addArguments("--window-size=1920,1080");
                return new EdgeDriver(edge);
            }
            default: {
                ChromeOptions ch = new ChromeOptions();
                if (headless) ch.addArguments("--headless=new");
                ch.addArguments("--window-size=1920,1080", "--disable-search-engine-choice-screen");
                return new ChromeDriver(ch);
            }
        }
    }
}
