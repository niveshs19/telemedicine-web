package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import utilities.ConfigReader;

import java.time.Duration;

public class MultiRoleVideoTest {

    @Test
    public void testAutomatedE2EVideoCallConnecting() throws Exception {
        String baseUrl = ConfigReader.getProperty("baseUrl");
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty("headless"));

        // Set up Chrome Options
        ChromeOptions options = new ChromeOptions();
        options.add_arguments("--use-fake-ui-for-media-stream"); // Auto-allows camera/mic permissions
        options.add_arguments("--use-fake-device-for-media-stream"); // Streams synthetic video frame
        if (headless) {
            options.add_arguments("--headless");
            options.add_arguments("--disable-gpu");
            options.add_arguments("--window-size=1920,1080");
            options.add_arguments("--no-sandbox");
            options.add_arguments("--disable-dev-shm-usage");
        }

        WebDriverManager.chromedriver().setup();

        // 1. Initialize Patient Driver
        System.out.println("[Patient] Launching browser session...");
        WebDriver patientDriver = new ChromeDriver(options);
        patientDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        patientDriver.manage().window().maximize();
        WebDriverWait patientWait = new WebDriverWait(patientDriver, Duration.ofSeconds(15));

        // 2. Initialize Doctor Driver
        System.out.println("[Doctor] Launching browser session...");
        WebDriver doctorDriver = new ChromeDriver(options);
        doctorDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        doctorDriver.manage().window().maximize();
        WebDriverWait doctorWait = new WebDriverWait(doctorDriver, Duration.ofSeconds(15));

        try {
            // STEP 1: Patient Login
            System.out.println("[Patient] Logging in...");
            patientDriver.get(baseUrl);
            RoleSelectionPage patientRole = new RoleSelectionPage(patientDriver);
            patientRole.selectRole("Patient Portal");
            patientRole.clickProceed();

            LoginPage patientLogin = new LoginPage(patientDriver);
            patientLogin.login("P1001", "password123");

            // STEP 2: Patient Booking Consultation Request
            System.out.println("[Patient] Booking Video Consultation...");
            PatientDashboardPage patientDashboard = new PatientDashboardPage(patientDriver);
            patientDashboard.clickVideoConsultation();
            patientDashboard.chooseLanguage("English");
            patientDashboard.selectSpecialty("General Medicine");
            patientDashboard.clickRequestConnection();

            Assert.assertTrue(patientDashboard.isWaitingScreenDisplayed(), "Patient did not enter waiting area.");

            // STEP 3: Doctor Login
            System.out.println("[Doctor] Logging in...");
            doctorDriver.get(baseUrl);
            RoleSelectionPage doctorRole = new RoleSelectionPage(doctorDriver);
            doctorRole.selectRole("Doctor Portal");
            doctorRole.clickProceed();

            LoginPage doctorLogin = new LoginPage(doctorDriver);
            // Login as Doctor using standard doc credentials
            doctorLogin.login("DOC1001", "password123");

            // STEP 4: Doctor Accepts Consultation Request
            System.out.println("[Doctor] Checking queue and accepting request...");
            DoctorDashboardPage doctorDashboard = new DoctorDashboardPage(doctorDriver);
            
            // Wait for Accept button to appear in queue and click
            doctorDashboard.acceptIncomingCall();

            // STEP 5: Verify Both Rooms Join Live Stream
            System.out.println("[System] Verifying call room connection...");
            patientWait.until(ExpectedConditions.urlContains("consultation"));
            doctorWait.until(ExpectedConditions.urlContains("consultation"));

            Assert.assertTrue(doctorDriver.getCurrentUrl().contains("consultation"), "Doctor did not join consultation room.");
            Assert.assertTrue(patientDriver.getCurrentUrl().contains("consultation"), "Patient did not join consultation room.");

            // Write Diagnostics Notes
            System.out.println("[Doctor] Writing prescription notes...");
            doctorDashboard.prescribeMedicines("Patient E2E test diagnosis", "FakeDrug 10mg");

            // Simulate call duration
            Thread.sleep(5000);

            // STEP 6: Doctor ends the call
            System.out.println("[System] Ending call...");
            doctorDashboard.endCall();

            // Verify redirect back to dashboards
            patientWait.until(ExpectedConditions.urlContains("patient_dashboard"));
            doctorWait.until(ExpectedConditions.urlContains("doctor_dashboard"));

            Assert.assertTrue(patientDriver.getCurrentUrl().contains("patient_dashboard"), "Patient did not redirect to dashboard.");
            Assert.assertTrue(doctorDriver.getCurrentUrl().contains("doctor_dashboard"), "Doctor did not redirect to dashboard.");
            System.out.println("[System] E2E Video Consultation Test passed successfully!");

        } finally {
            patientDriver.quit();
            doctorDriver.quit();
        }
    }
}
