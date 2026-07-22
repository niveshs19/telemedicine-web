package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class RegistrationPage extends BasePage {

    private final By fullNameField = AppiumBy.xpath("//android.widget.EditText[1]");
    private final By phoneField = AppiumBy.xpath("//android.widget.EditText[2]");
    private final By emailField = AppiumBy.xpath("//android.widget.EditText[3]");
    private final By ageField = AppiumBy.xpath("//android.widget.EditText[4]");
    private final By aadharField = AppiumBy.xpath("//android.widget.EditText[5]");
    private final By addressField = By.xpath("(//android.widget.EditText)[last()-2]");
    private final By passwordField = By.xpath("(//android.widget.EditText)[last()]");
    
    private final By submitButton = AppiumBy.androidUIAutomator("new UiSelector().text(\"Register\")");

    public RegistrationPage(AndroidDriver driver) {
        super(driver);
    }

    public void registerPatient(String name, String phone, String email, String age, String aadhar, String address, String password) {
        writeText(fullNameField, name);
        writeText(phoneField, phone);
        writeText(emailField, email);
        writeText(ageField, age);
        writeText(aadharField, aadhar);
        writeText(addressField, address);
        writeText(passwordField, password);
        click(submitButton);
    }
}
