package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AshaDashboardPage extends BasePage {

    private final By registerPatientCard = By.xpath("//h4[text()='Register Rural Patient']/ancestor::button");
    private final By healthCheckCard = By.xpath("//h4[text()='Patient Health Check']/ancestor::button");
    
    // Validate screen
    private final By patientIdInput = By.xpath("//input[contains(@placeholder, 'E.g., PID123')]");
    private final By validateBtn = By.xpath("//button[contains(text(), 'Validate Patient ID')]");

    // Symptoms check screen
    private final By symptomsArea = By.xpath("//textarea");
    private final By tempInput = By.xpath("//input[@placeholder='98.6']");
    private final By bpInput = By.xpath("//input[@placeholder='120/80']");
    private final By sugarInput = By.xpath("//input[@placeholder='100']");
    private final By callTypeSelect = By.xpath("//select");
    private final By bookConsultationBtn = By.xpath("//button[text()='Book Doctor Consultation']");

    public AshaDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void clickRegisterPatient() {
        click(registerPatientCard);
    }

    public void clickHealthCheck() {
        click(healthCheckCard);
    }

    public void validatePatient(String patientId) {
        writeText(patientIdInput, patientId);
        click(validateBtn);
    }

    public void enterHealthDetails(String symptoms, String temp, String bp, String sugar, String callType) {
        writeText(symptomsArea, symptoms);
        writeText(tempInput, temp);
        writeText(bpInput, bp);
        writeText(sugarInput, sugar);
        selectByVisibleText(callTypeSelect, callType);
        click(bookConsultationBtn);
    }
}
