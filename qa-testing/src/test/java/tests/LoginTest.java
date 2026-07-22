package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.RoleSelectionPage;
import pages.PatientDashboardPage;
import utilities.ConfigReader;

public class LoginTest extends BaseTest {

    @Test
    public void testPatientLogin() {
        driver.get(ConfigReader.getProperty("baseUrl"));

        RoleSelectionPage roleSelectionPage = new RoleSelectionPage(driver);
        roleSelectionPage.selectRole("Patient Portal");
        roleSelectionPage.clickProceed();

        LoginPage loginPage = new LoginPage(driver);
        // Using existing user credentials P1001 / password123 as specified in test case inventory
        loginPage.login("P1001", "password123");

        PatientDashboardPage patientDashboardPage = new PatientDashboardPage(driver);
        Assert.assertTrue(driver.getCurrentUrl().contains("patient_dashboard"), 
            "User was not redirected to the Patient Dashboard.");
    }
}
