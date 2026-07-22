package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.By;
import pages.LoginPage;
import pages.RoleSelectionPage;
import pages.RegistrationPage;
import utilities.ConfigReader;

public class RegistrationTest extends BaseTest {

    @Test
    public void testPatientRegistration() {
        driver.get(ConfigReader.getProperty("baseUrl"));

        RoleSelectionPage roleSelectionPage = new RoleSelectionPage(driver);
        roleSelectionPage.selectRole("Patient Portal");
        roleSelectionPage.clickProceed();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.clickRegisterNow();

        RegistrationPage registrationPage = new RegistrationPage(driver);
        String uniqueSuffix = String.valueOf(System.currentTimeMillis()).substring(8);
        registrationPage.fillCommonFields(
            "Test Patient " + uniqueSuffix,
            "98765432" + uniqueSuffix.substring(0, 2),
            "test" + uniqueSuffix + "@example.com",
            "1234567890" + uniqueSuffix.substring(0, 2),
            "28",
            "Male",
            "123 Test Street, Rural Area",
            "Pass@word1"
        );
        registrationPage.submit();

        // Verify successful registration by checking for the success confirmation text
        boolean successMessageShown = driver.findElements(By.xpath("//h2[contains(text(), 'Registration Complete')]")).size() > 0;
        Assert.assertTrue(successMessageShown, "Registration Complete confirmation screen did not display.");
    }
}
