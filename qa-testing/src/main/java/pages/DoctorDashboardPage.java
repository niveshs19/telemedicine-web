package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DoctorDashboardPage extends BasePage {

    private final By acceptCallBtn = By.xpath("//button[contains(@class, 'bg-green-500')]");
    private final By declineCallBtn = By.xpath("//button[contains(@class, 'text-red-500')]");
    private final By prescribeMedsBtn = By.xpath("//button[text()='Prescribe Medicines']");
    
    // Consultation Room selectors
    private final By notesField = By.xpath("//textarea[contains(@placeholder, 'Write medical history')]");
    private final By prescriptionField = By.xpath("//textarea[contains(@placeholder, 'E.g., Paracetamol')]");
    private final By updateRecordBtn = By.xpath("//button[text()='Update Patient Health Record']");
    private final By endCallBtn = By.xpath("//button[contains(@class, 'bg-red-600') or .//i[@data-lucide='phone-off']]");

    public DoctorDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void acceptIncomingCall() {
        click(acceptCallBtn);
    }

    public void declineIncomingCall() {
        click(declineCallBtn);
    }

    public void prescribeMedicines(String notes, String drugs) {
        writeText(notesField, notes);
        writeText(prescriptionField, drugs);
        click(updateRecordBtn);
    }

    public void endCall() {
        click(endCallBtn);
    }

    public boolean isCallRoomActive() {
        return isElementDisplayed(notesField);
    }
}
