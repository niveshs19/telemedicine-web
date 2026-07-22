package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegistrationPage extends BasePage {

    private final By fullNameField = By.xpath("//label[contains(text(), 'Full Name')]/following-sibling::input");
    private final By phoneField = By.xpath("//label[contains(text(), 'Phone Number')]/following-sibling::input");
    private final By emailField = By.xpath("//label[contains(text(), 'Email Address')]/following-sibling::input");
    private final By aadharField = By.xpath("//label[contains(text(), 'Aadhaar Number')]/following-sibling::input");
    private final By ageField = By.xpath("//label[contains(text(), 'Age')]/following-sibling::input");
    private final By genderSelect = By.xpath("//label[contains(text(), 'Gender')]/following-sibling::select");
    private final By addressField = By.xpath("//label[contains(text(), 'Address')]/following-sibling::textarea");
    private final By passwordField = By.xpath("//label[contains(text(), 'Choose Password')]/following-sibling::input");
    private final By submitButton = By.xpath("//button[@type='submit']");
    
    // For doctor role
    private final By specialtySelect = By.xpath("//label[contains(text(), 'Specialty')]/following-sibling::select");

    // File uploads
    private final By profilePhotoUpload = By.xpath("//label[contains(text(), 'Profile Photo')]/following-sibling::input[@type='file']");
    private final By documentUpload = By.xpath("//label[contains(text(), 'Verify document')]/following-sibling::input[@type='file']");

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    public void fillCommonFields(String name, String phone, String email, String aadhar, String age, String gender, String address, String password) {
        writeText(fullNameField, name);
        writeText(phoneField, phone);
        writeText(emailField, email);
        writeText(aadharField, aadhar);
        writeText(ageField, age);
        selectByVisibleText(genderSelect, gender);
        writeText(addressField, address);
        writeText(passwordField, password);
    }

    public void selectSpecialty(String specialty) {
        selectByVisibleText(specialtySelect, specialty);
    }

    public void uploadProfilePhoto(String absolutePath) {
        writeText(profilePhotoUpload, absolutePath);
    }

    public void uploadVerificationDoc(String absolutePath) {
        writeText(documentUpload, absolutePath);
    }

    public void submit() {
        click(submitButton);
    }
}
