package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PatientDashboardPage extends BasePage {

    private final By videoConsultCard = By.xpath("//h4[text()='Video Consultation']/ancestor::div[contains(@class, 'cursor-pointer')]");
    private final By voiceConsultCard = By.xpath("//h4[text()='Voice Consultation']/ancestor::div[contains(@class, 'cursor-pointer')]");
    private final By uploadPrescriptionBtn = By.xpath("//button[text()='Upload Prescription']");
    private final By logoutButton = By.xpath("//button[contains(@title, 'Logout') or .//i[@data-lucide='log-out']]");
    
    // Waiting Area selectors
    private final By languageSelect = By.xpath("//label[contains(text(), 'Preferred Language')]/following-sibling::select");
    private final By requestDoctorBtn = By.xpath("//button[contains(text(), 'Request Doctor Connection')]");

    public PatientDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void clickVideoConsultation() {
        click(videoConsultCard);
    }

    public void clickVoiceConsultation() {
        click(voiceConsultCard);
    }

    public void clickUploadPrescription() {
        click(uploadPrescriptionBtn);
    }

    public void chooseLanguage(String lang) {
        selectByVisibleText(languageSelect, lang);
    }

    public void selectSpecialty(String spec) {
        By specCard = By.xpath("//div[contains(@class, 'border') and text()='" + spec + "']");
        click(specCard);
    }

    public void clickRequestConnection() {
        click(requestDoctorBtn);
    }

    public void logout() {
        click(logoutButton);
    }

    public boolean isWaitingScreenDisplayed() {
        return isElementDisplayed(By.xpath("//h3[contains(text(), 'Connecting to Doctor')]"));
    }
}
