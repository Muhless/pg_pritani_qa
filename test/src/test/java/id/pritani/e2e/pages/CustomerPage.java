package id.pritani.e2e.pages;

import java.time.Duration;
import java.util.NoSuchElementException;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CustomerPage extends BasePage {

    private final By TITLE = By.xpath("(//h1[normalize-space()='Pelanggan'])");
    private final By ADD_BUTTON = By.xpath("(//button[normalize-space()='   Tambah Pelanggan'])");
    private final By MODAL = By.cssSelector("[role='dialog']");

    private final By NAME_INPUT = By.id("customer_name");
    private final By TYPE_SELECT = By.id("customer_type");
    private final By PHONE_INPUT = By.id("customer_phone");
    private final By ADDRESS_INPUT = By.id("customer_address");

    private final By SUBMIT_BUTTON = By.cssSelector("[role='dialog'] button[type='submit']");
    private final By SUCCESS_MESSAGE = By.cssSelector("main [role='status']");
    private final By DELETE_CONFIRM = By.cssSelector(".swal2-popup:not(.swal2-toast) .swal2-confirm");
    private final By SEARCH_INPUT = By.id("search");

    public CustomerPage(WebDriver driver) {
        super(driver);
    }

    public CustomerPage goTo() {
        open("/customers");
        return this;
    }

    public String headerTitle() {
        return text(TITLE);
    }

    public CustomerPage openCustomerModal() {
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            if (d.findElement(MODAL).isDisplayed()) {
                return true;
            }
            try {
                d.findElement(ADD_BUTTON).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
                // Modal mungkin sedang bertransisi; cek ulang pada polling berikutnya.
            }
            return d.findElement(MODAL).isDisplayed();
        });
        return this;
    }

    public CustomerPage addCustomer(String name, String type, String phone, String address) {
        type(NAME_INPUT, name);
        selectType(type);
        type(PHONE_INPUT, phone);
        type(ADDRESS_INPUT, address);
        click(SUBMIT_BUTTON);
        return this;
    }

    /**
     * Memilih opsi "Jenis Pelanggan". Menerima value opsi ("store",
     * "distributor", "individual") maupun label yang tampil ("Toko",
     * "Distributor", "Perorangan").
     */
    public CustomerPage selectType(String type) {
        Select select = new Select(find(TYPE_SELECT));
        try {
            select.selectByValue(type);
        } catch (NoSuchElementException e) {
            select.selectByVisibleText(type);
        }
        return this;
    }

    /**
     * Membuka modal edit untuk pelanggan tertentu, lalu menunggu sampai Alpine
     * selesai mengisi form dengan data pelanggan tersebut.
     */
    public CustomerPage openEditModal(String customerName) {
        By editButton = rowButton(customerName, "Edit");

        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            if (isEditModalFilled(d, customerName)) {
                return true;
            }
            try {
                d.findElement(editButton).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException | NoSuchElementException e) {
                // Alpine.js mungkin belum siap; coba lagi pada polling berikutnya.
            }
            return isEditModalFilled(d, customerName);
        });

        return this;
    }

    public CustomerPage editCustomer(String currentName, String name, String type, String phone, String address) {
        openEditModal(currentName);
        replace(NAME_INPUT, name);
        selectType(type);
        replace(PHONE_INPUT, phone);
        replace(ADDRESS_INPUT, address);
        click(SUBMIT_BUTTON);
        return this;
    }

    /**
     * Menghapus pelanggan lewat tombol Hapus dan konfirmasi SweetAlert.
     */
    public CustomerPage deleteCustomer(String customerName) {
        By deleteButton = rowButton(customerName, "Hapus");

        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            if (!d.findElements(DELETE_CONFIRM).isEmpty() && d.findElement(DELETE_CONFIRM).isDisplayed()) {
                return true;
            }
            try {
                d.findElement(deleteButton).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException | NoSuchElementException e) {
                // Tombol belum bisa diklik; coba lagi pada polling berikutnya.
            }
            return !d.findElements(DELETE_CONFIRM).isEmpty() && d.findElement(DELETE_CONFIRM).isDisplayed();
        });

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(DELETE_CONFIRM))
                .click();

        return this;
    }

    private boolean isEditModalFilled(WebDriver driver, String customerName) {
        if (!driver.findElement(MODAL).isDisplayed()) {
            return false;
        }
        return customerName.equals(driver.findElement(NAME_INPUT).getAttribute("value"));
    }

    private By rowButton(String customerName, String label) {
        return By.xpath("//table//tbody/tr[td[normalize-space()='" + customerName + "']]"
                + "//button[normalize-space()='" + label + "']");
    }

    public String successMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_MESSAGE))
                .getText()
                .trim();
    }

    public CustomerPage search(String keyword) {
        find(SEARCH_INPUT).sendKeys(keyword, Keys.ENTER);
        return this;
    }

    public boolean hasRow(String name) {
        return !driver.findElements(
                By.xpath("//table//tbody/tr[td[normalize-space()='" + name + "']]")).isEmpty();
    }
}
