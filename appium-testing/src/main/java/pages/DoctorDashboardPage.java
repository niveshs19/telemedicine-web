package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class DoctorDashboardPage extends BasePage {

    // First button in the request card queue
    private final By acceptCallBtn = AppiumBy.xpath("//android.widget.Button[1]");
    private final By declineCallBtn = AppiumBy.xpath("//android.widget.Button[2]");
    
    // Call room note inputs
    private final By notesField = AppiumBy.xpath("//android.widget.EditText[1]");
    private final By prescriptionField = AppiumBy.xpath("//android.widget.EditText[2]");
    private final By updateRecordBtn = AppiumBy.androidUIAutomator("new UiSelector().text(\"Update Patient Health Record\")");
    private final By endCallBtn = AppiumBy.xpath("//android.widget.Button[last()]");

    public DoctorDashboardPage(AndroidDriver driver) {
        super(driver);
    }

    public void acceptCall() {
        click(acceptCallBtn);
    }

    public void prescribeMedicines(String notes, String drugs) {
        writeText(notesField, notes);
        writeText(prescriptionField, drugs);
        click(updateRecordBtn);
    }

    public void endCall() {
        click(endCallBtn);
    }
}
