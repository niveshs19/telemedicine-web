package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private final By usernameField = AppiumBy.xpath("//android.widget.EditText[1]");
    private final By passwordField = AppiumBy.xpath("//android.widget.EditText[2]");
    private final By loginButton = AppiumBy.androidUIAutomator("new UiSelector().text(\"Login\")");
    private final By registerLink = AppiumBy.androidUIAutomator("new UiSelector().text(\"Register Now\")");
    private final By forgotPassLink = AppiumBy.androidUIAutomator("new UiSelector().text(\"Forgot Password?\")");

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    public void login(String username, String password) {
        writeText(usernameField, username);
        writeText(passwordField, password);
        click(loginButton);
    }

    public void clickRegisterNow() {
        click(registerLink);
    }

    public void clickForgotPassword() {
        click(forgotPassLink);
    }
}
