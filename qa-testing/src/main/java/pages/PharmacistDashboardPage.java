package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PharmacistDashboardPage extends BasePage {

    private final By ordersTab = By.xpath("//button[contains(text(), 'Prescription Orders')]");
    private final By inventoryTab = By.xpath("//button[contains(text(), 'Stock Inventory')]");
    private final By confirmBtn = By.xpath("//button[text()='Confirm']");
    private final By generateBillBtn = By.xpath("//button[text()='Generate Bill']");

    // Billing modal fields
    private final By drugNameInput = By.xpath("//input[contains(@placeholder, 'E.g., Paracetamol')]");
    private final By qtyInput = By.xpath("//label[text()='Qty']/following-sibling::input");
    private final By priceInput = By.xpath("//label[contains(text(), 'Unit Price')]/following-sibling::input");
    private final By addItemBtn = By.xpath("//button[text()='Add']");
    private final By confirmBillBtn = By.xpath("//button[contains(text(), 'Confirm Payment')]");

    public PharmacistDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void selectOrdersTab() {
        click(ordersTab);
    }

    public void selectInventoryTab() {
        click(inventoryTab);
    }

    public void confirmOrder() {
        click(confirmBtn);
    }

    public void clickGenerateBill() {
        click(generateBillBtn);
    }

    public void addBillItem(String drugName, String qty, String unitPrice) {
        writeText(drugNameInput, drugName);
        writeText(qtyInput, qty);
        writeText(priceInput, unitPrice);
        click(addItemBtn);
    }

    public void dispatchInvoice() {
        click(confirmBillBtn);
    }
}
