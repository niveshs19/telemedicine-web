package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class PatientDashboardPage extends BasePage {

    private final By videoConsultCard = AppiumBy.androidUIAutomator("new UiSelector().text(\"Video Consultation\")");
    private final By voiceConsultCard = AppiumBy.androidUIAutomator("new UiSelector().text(\"Voice Consultation\")");
    private final By requestDoctorBtn = AppiumBy.androidUIAutomator("new UiSelector().text(\"Request Doctor Connection\")");
    
    // Status text in waiting area
    private final By waitingText = AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Connecting to Doctor\")");

    public PatientDashboardPage(AndroidDriver driver) {
        super(driver);
    }

    public void clickVideoConsultation() {
        click(videoConsultCard);
    }

    public void clickVoiceConsultation() {
        click(voiceConsultCard);
    }

    public void selectSpecialty(String specName) {
        By specialtyOption = AppiumBy.androidUIAutomator("new UiSelector().text(\"" + specName + "\")");
        click(specialtyOption);
    }

    public void clickRequestConnection() {
        click(requestDoctorBtn);
    }

    public boolean isWaitingScreenDisplayed() {
        return isElementDisplayed(waitingText);
    }
}
