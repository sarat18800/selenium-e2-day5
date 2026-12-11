package com.company.tests.mobile;

import com.company.mobile.MobileDriverFactory;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Map;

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
            try {
                // MENU key dismisses a swipe lock screen (same effect as adb keyevent 82).
                // Send MENU (82): dismisses a swipe lock screen, same as adb keyevent 82.
                try { driver.executeScript("mobile: pressKey", Map.of("keycode", 82)); } catch (Exception ignored) {}
                try { driver.executeScript("mobile: pressButton", Map.of("button", "MENU")); } catch (Exception ignored) {}
            } catch (Exception ignored) {
                // device already unlocked - fine
            }
            try {
                // A freshly booted emulator can sit on the lock screen - dismiss it so the app shows.
                driver.executeScript("mobile: unlock", Map.of("type", "pin"));
            } catch (Exception ignored) {
                // already unlocked - fine
            }
            try {
                // Make sure Settings is the foreground app even if the session started behind the lock screen.
                driver.activateApp("com.android.settings");
            } catch (Exception ignored) {
                // wait below will report the real problem if the app is not showing
            }
            String title = new WebDriverWait(driver, Duration.ofSeconds(60))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//*[@resource-id='com.android.settings:id/homepage_title' or @text='Settings']")))
                    .getText();
            Assert.assertTrue(title.contains("Settings"), "Unexpected title: " + title);
        } finally {
            driver.quit();
        }
    }
}
