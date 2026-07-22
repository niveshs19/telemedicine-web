package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.RoleSelectionPage;

public class LoginTest extends BaseTest {

    @Test
    public void testPatientMobileLogin() {
        RoleSelectionPage roleSelectionPage = new RoleSelectionPage(driver);
        roleSelectionPage.selectRole("Patient");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("P1001", "password123");

        // Verify successful login by checking for elements on the patient dashboard
        boolean dashboardLoaded = driver.findElements(io.appium.java_client.AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"Video Consultation\")"
        )).size() > 0;
        Assert.assertTrue(dashboardLoaded, "Patient Dashboard screen did not load after login.");
    }
}
