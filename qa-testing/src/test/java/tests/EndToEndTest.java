package tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import utilities.ConfigReader;

public class EndToEndTest extends BaseTest {

    @Test
    public void testFullPatientConsultationFlow() {
        driver.get(ConfigReader.getProperty("baseUrl"));

        // Step 1: Navigating to Patient Registration
        RoleSelectionPage roleSelectionPage = new RoleSelectionPage(driver);
        roleSelectionPage.selectRole("Patient Portal");
        roleSelectionPage.clickProceed();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.clickRegisterNow();

        // Step 2: Patient Registration
        RegistrationPage registrationPage = new RegistrationPage(driver);
        String uniqueSuffix = String.valueOf(System.currentTimeMillis()).substring(8);
        String testPassword = "password@123";
        registrationPage.fillCommonFields(
            "E2E Patient " + uniqueSuffix,
            "990000" + uniqueSuffix,
            "e2e" + uniqueSuffix + "@example.com",
            "9999888877" + uniqueSuffix.substring(0, 2),
            "34",
            "Female",
            "ASHA Validation District, Block 3",
            testPassword
        );
        registrationPage.submit();

        // Retrieve Generated ID from the success page
        By generatedIdLocator = By.xpath("//span[contains(text(), 'Generated System ID')]/following-sibling::span");
        String generatedPatientId = driver.findElement(generatedIdLocator).getText();
        System.out.println("E2E Test Registered Patient ID: " + generatedPatientId);

        // Navigate to Portal Selection to login
        click(By.xpath("//button[contains(text(), 'Go to Portal selection')]"));

        // Step 3: Log In as the new Patient
        roleSelectionPage.selectRole("Patient Portal");
        roleSelectionPage.clickProceed();
        loginPage.login(generatedPatientId, testPassword);

        // Step 4: Book Consultation Request
        PatientDashboardPage patientDashboardPage = new PatientDashboardPage(driver);
        patientDashboardPage.clickVideoConsultation();
        patientDashboardPage.chooseLanguage("English");
        patientDashboardPage.selectSpecialty("General Medicine");
        patientDashboardPage.clickRequestConnection();

        // Verify Waiting Screen displays and poll animation is active
        Assert.assertTrue(patientDashboardPage.isWaitingScreenDisplayed(),
            "Waiting Screen did not load after consultation request.");
    }

    private void click(By locator) {
        new BasePage(driver).click(locator);
    }
}
