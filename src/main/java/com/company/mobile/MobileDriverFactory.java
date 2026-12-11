package com.company.mobile;

import com.company.config.ConfigReader;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.URL;

/**
 * Mobile driver factory (Day 5).
 * Creates an AndroidDriver session on the Appium server using Capabilities from config.
 * Needs: Appium server running (appium --port=4723) + a connected Android device/emulator.
 * Mobile tests are kept OUT of the default suite (see testng-mobile.xml).
 */
public final class MobileDriverFactory {
    private MobileDriverFactory() {}

    public static AndroidDriver createAndroidDriver() {
        try {
            UiAutomator2Options options = new UiAutomator2Options()
                    .setPlatformName(ConfigReader.get("mobile.platform.name", "Android"))
                    .setAutomationName(ConfigReader.get("mobile.automation.name", "UiAutomator2"))
                    .setDeviceName(ConfigReader.get("mobile.device.name", "emulator-5554"))
                    .setPlatformVersion(ConfigReader.get("mobile.platform.version", "13"))
                    .setAppPackage(ConfigReader.get("mobile.app.package"))
                    .setAppActivity(ConfigReader.get("mobile.app.activity"))
                    .setNoReset(true);
            // Fresh emulator boots can sit on the lock screen - let the driver dismiss it at session start.
            options.setCapability("appium:unlockType", "pin");
            return new AndroidDriver(new URL(ConfigReader.get("mobile.server.url")), options);
        } catch (Exception e) {
            throw new RuntimeException("Cannot create AndroidDriver - is the Appium server running "
                    + "and a device/emulator connected?", e);
        }
    }
}
