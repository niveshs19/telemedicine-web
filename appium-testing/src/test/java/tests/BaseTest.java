package tests;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utilities.ConfigReader;

import java.net.URL;
import java.time.Duration;

public class BaseTest {
    protected AndroidDriver driver;

    public AndroidDriver getDriver() {
        return this.driver;
    }

    @BeforeMethod
    public void setUp() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(ConfigReader.getProperty("deviceName"));
        options.setPlatformName(ConfigReader.getProperty("platformName"));
        options.setApp(ConfigReader.getProperty("appPath"));
        options.setAutomationName("UiAutomator2");
        options.setNoReset(false);

        driver = new AndroidDriver(new URL(ConfigReader.getProperty("appiumServerUrl")), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(
            Integer.parseInt(ConfigReader.getProperty("timeout"))
        ));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
