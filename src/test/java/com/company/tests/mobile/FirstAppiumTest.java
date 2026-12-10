package com.company.tests.mobile;

import com.company.mobile.MobileDriverFactory;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * First Appium test (Day 5): open the Android Settings app and verify its title.
 * Run only with: Appium server + Android emulator/device, via testng-mobile.xml.
 * Deliberately NOT in the default suite, so `mvn test` stays green without a device.
 */
public class FirstAppiumTest {

    @Test(groups = "mobile", description = "Open Android Settings app and verify title")
    public void openSettingsApp() {
        AndroidDriver driver = MobileDriverFactory.createAndroidDriver();
        try {
            String title = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            By.id("com.android.settings:id/homepage_title")))
                    .getText();
            Assert.assertTrue(title.contains("Settings"), "Unexpected title: " + title);
        } finally {
            driver.quit();
        }
    }
}
