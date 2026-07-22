package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdminDashboardPage extends BasePage {

    private final By verifyDetailsBtn = By.xpath("//button[text()='Verify Details']");
    private final By approveAccountBtn = By.xpath("//button[text()='Approve Account']");
    private final By rejectAccountBtn = By.xpath("//button[text()='Reject Account']");

    public AdminDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void clickVerifyDetails() {
        click(verifyDetailsBtn);
    }

    public void approveUser() {
        click(approveAccountBtn);
    }

    public void rejectUser() {
        click(rejectAccountBtn);
    }
}
