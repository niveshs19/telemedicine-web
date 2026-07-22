package tests;

import io.appium.java_client.AppiumBy;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.By;
import pages.*;

public class E2EMobileTest extends BaseTest {

    @Test
    public void testMobileE2EConsultationBooking() {
        RoleSelectionPage roleSelectionPage = new RoleSelectionPage(driver);
        roleSelectionPage.selectRole("Patient");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.clickRegisterNow();

        RegistrationPage registrationPage = new RegistrationPage(driver);
        String uniqueSuffix = String.valueOf(System.currentTimeMillis()).substring(8);
        String testPassword = "Pass@word" + uniqueSuffix;
        
        registrationPage.registerPatient(
            "Mobile Patient " + uniqueSuffix,
            "998877" + uniqueSuffix,
            "mobile" + uniqueSuffix + "@example.com",
            "29",
            "11223344" + uniqueSuffix,
            "Mobile ASHA Block 2",
            testPassword
        );

        // Retrieve generated ID from screen text element
        By generatedIdLocator = AppiumBy.xpath("//android.widget.TextView[contains(@text, 'PID')]");
        String generatedPatientId = driver.findElement(generatedIdLocator).getText();
        System.out.println("E2E Mobile Registered ID: " + generatedPatientId);

        // Navigate back to Login screen
        click(AppiumBy.androidUIAutomator("new UiSelector().text(\"Go to Portal selection\")"));

        // Login as the new patient
        roleSelectionPage.selectRole("Patient");
        loginPage.login(generatedPatientId, testPassword);

        // Create booking request
        PatientDashboardPage patientDashboardPage = new PatientDashboardPage(driver);
        patientDashboardPage.clickVideoConsultation();
        patientDashboardPage.selectSpecialty("General Medicine");
        patientDashboardPage.clickRequestConnection();

        // Verify Waiting Area loads
        Assert.assertTrue(patientDashboardPage.isWaitingScreenDisplayed(),
            "Mobile Waiting Area did not load after request.");
    }

    private void click(By locator) {
        new BasePage(driver).click(locator);
    }
}
