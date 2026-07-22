package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By usernameField = By.xpath("//input[@type='text']");
    private final By passwordField = By.xpath("//input[@type='password']");
    private final By submitButton = By.xpath("//button[@type='submit']");
    private final By registerNowLink = By.xpath("//button[text()='Register Now']");
    private final By forgotPasswordLink = By.xpath("//button[text()='Forgot Password?']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String username, String password) {
        writeText(usernameField, username);
        writeText(passwordField, password);
        click(submitButton);
    }

    public void clickRegisterNow() {
        click(registerNowLink);
    }

    public void clickForgotPassword() {
        click(forgotPasswordLink);
    }
}
