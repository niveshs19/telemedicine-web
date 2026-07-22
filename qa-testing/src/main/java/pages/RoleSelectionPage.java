package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RoleSelectionPage extends BasePage {
    
    private final By proceedButton = By.xpath("//button[contains(text(), 'Proceed to Login')]");

    public RoleSelectionPage(WebDriver driver) {
        super(driver);
    }

    public void selectRole(String roleLabel) {
        By roleCard = By.xpath("//h4[text()='" + roleLabel + "']/ancestor::div[contains(@class, 'cursor-pointer')]");
        click(roleCard);
    }

    public void clickProceed() {
        click(proceedButton);
    }
}
