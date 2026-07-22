package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class RoleSelectionPage extends BasePage {
    
    private final By dropdownTrigger = AppiumBy.androidUIAutomator("new UiSelector().text(\"Choose a role...\")");
    private final By adminPortalText = AppiumBy.androidUIAutomator("new UiSelector().text(\"Admin Portal\")");

    public RoleSelectionPage(AndroidDriver driver) {
        super(driver);
    }

    public void selectRole(String roleLabel) {
        click(dropdownTrigger);
        // roleLabel is either: "Patient", "Doctor", "ASHA Worker", "Pharmacist"
        By roleCard = AppiumBy.androidUIAutomator("new UiSelector().text(\"" + roleLabel + "\")");
        click(roleCard);
    }

    public void clickAdminPortal() {
        click(adminPortalText);
    }
}
