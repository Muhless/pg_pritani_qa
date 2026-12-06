package id.pritani.e2e.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class FarmerPage extends BasePage {

    private final By title = By.xpath("//h1[normalize-space()='Petani']");
    private final By addButton = By.xpath("//button[normalize-space()='Tambah Petani']");
    private final By modal = By.cssSelector("[role='dialog']");

    private final By nameInput = By.id("farmer_name");
    private final By nikInput = By.id("farmer_nik");
    private final By phoneInput = By.id("farmer_phone");
    private final By addressInput = By.id("farmer_address");

    private final By submitButton = By.cssSelector("[role='dialog'] button[type='submit']");
    private final By successMessage = By.cssSelector("main [role='status']");
    private final By searchInput = By.id("search");

    public FarmerPage(WebDriver driver) {
        super(driver);
    }

    public FarmerPage goTo() {
        open("/farmers");
        return this;
    }

    public String headerTitle() {
        return text(title);
    }

    /**
     * Opens the "Tambah Petani" modal. Retries the click because the button is wired
     * through Alpine.js, which may not have booted yet on the first attempt.
     */
    public FarmerPage openAddForm() {
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            if (d.findElement(modal).isDisplayed()) {
                return true;
            }
            try {
                d.findElement(addButton).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
                // The modal was toggled mid-click; verify its state on the next poll.
            }
            return d.findElement(modal).isDisplayed();
        });
        return this;
    }

    public FarmerPage addFarmer(String name, String nik, String phone, String address) {
        type(nameInput, name);
        type(nikInput, nik);
        type(phoneInput, phone);
        type(addressInput, address);
        click(submitButton);
        return this;
    }

    public String successMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(successMessage))
                .getText()
                .trim();
    }

    public FarmerPage search(String keyword) {
        find(searchInput).sendKeys(keyword, Keys.ENTER);
        return this;
    }

    public boolean hasRow(String name) {
        return !driver.findElements(
                By.xpath("//table//tbody/tr[td[normalize-space()='" + name + "']]")).isEmpty();
    }
}
