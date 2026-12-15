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

public class ItemTypePage extends BasePage {

    private final By TITLE = By.xpath("//h1[normalize-space()='Jenis Barang']");
    private final By ADD_BUTTON = By.xpath("//button[normalize-space()='Tambah Jenis Barang']");
    private final By MODAL = By.cssSelector("[role='dialog']");

    private final By NAME_INPUT = By.id("item_name");
    private final By CATEGORY_SELECT = By.id("item_category");
    private final By UNIT_INPUT = By.id("item_unit");

    private final By SUBMIT_BUTTON = By.cssSelector("[role='dialog'] button[type='submit']");
    private final By SUCCESS_MESSAGE = By.cssSelector("main [role='status']");
    private final By VALIDATION_MESSAGE = By.cssSelector("[role='dialog'] [role='alert']");
    private final By DELETE_CONFIRM = By.cssSelector(".swal2-popup:not(.swal2-toast) .swal2-confirm");
    private final By SEARCH_INPUT = By.id("search");
    private final By FILTER_CATEGORY = By.id("filter_category");
    private final By APPLY_FILTER_BUTTON = By.xpath("//button[normalize-space()='Terapkan']");

    public ItemTypePage(WebDriver driver) {
        super(driver);
    }

    public ItemTypePage goTo() {
        open("/item-types");
        return this;
    }

    public String headerTitle() {
        return text(TITLE);
    }

    public ItemTypePage openItemTypeModal() {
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

    public ItemTypePage addItemType(String name, String category, String unit) {
        type(NAME_INPUT, name);
        selectCategory(category);
        replace(UNIT_INPUT, unit);
        click(SUBMIT_BUTTON);
        return this;
    }

    /**
     * Memilih opsi "Kategori Barang". Menerima value opsi ("grain", "rice",
     * "bran", "husk", "broken_rice") maupun label yang tampil ("Gabah",
     * "Beras", "Bekatul", "Sekam", "Menir").
     */
    public ItemTypePage selectCategory(String category) {
        Select select = new Select(find(CATEGORY_SELECT));
        try {
            select.selectByValue(category);
        } catch (NoSuchElementException e) {
            select.selectByVisibleText(category);
        }
        return this;
    }

    /**
     * Membuka modal edit untuk jenis barang tertentu, lalu menunggu sampai
     * Alpine selesai mengisi form dengan data jenis barang tersebut.
     */
    public ItemTypePage openEditModal(String itemTypeName) {
        By editButton = rowButton(itemTypeName, "Edit");

        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            if (isEditModalFilled(d, itemTypeName)) {
                return true;
            }
            try {
                d.findElement(editButton).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException | NoSuchElementException e) {
                // Alpine.js mungkin belum siap; coba lagi pada polling berikutnya.
            }
            return isEditModalFilled(d, itemTypeName);
        });

        return this;
    }

    public ItemTypePage editItemType(String currentName, String name, String category, String unit) {
        openEditModal(currentName);
        replace(NAME_INPUT, name);
        selectCategory(category);
        replace(UNIT_INPUT, unit);
        click(SUBMIT_BUTTON);
        return this;
    }

    /**
     * Menghapus jenis barang lewat tombol Hapus dan konfirmasi SweetAlert.
     */
    public ItemTypePage deleteItemType(String itemTypeName) {
        By deleteButton = rowButton(itemTypeName, "Hapus");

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

    public String successMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_MESSAGE))
                .getText()
                .trim();
    }

    /**
     * Pesan validasi pertama di dalam modal (role="alert"), mis. saat nama
     * barang kosong atau duplikat.
     */
    public String validationMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(VALIDATION_MESSAGE))
                .getText()
                .trim();
    }

    public boolean isModalOpen() {
        return find(MODAL).isDisplayed();
    }

    public ItemTypePage search(String keyword) {
        find(SEARCH_INPUT).sendKeys(keyword, Keys.ENTER);
        return this;
    }

    /**
     * Menyaring tabel berdasarkan kategori, mempertahankan kata kunci
     * pencarian yang sedang aktif.
     */
    public ItemTypePage filterByCategory(String category) {
        new Select(find(FILTER_CATEGORY)).selectByValue(category);
        click(APPLY_FILTER_BUTTON);
        return this;
    }

    public boolean hasRow(String name) {
        return !driver.findElements(
                By.xpath("//table//tbody/tr[td[normalize-space()='" + name + "']]")).isEmpty();
    }

    private boolean isEditModalFilled(WebDriver driver, String itemTypeName) {
        if (!driver.findElement(MODAL).isDisplayed()) {
            return false;
        }
        return itemTypeName.equals(driver.findElement(NAME_INPUT).getAttribute("value"));
    }

    private By rowButton(String itemTypeName, String label) {
        return By.xpath("//table//tbody/tr[td[normalize-space()='" + itemTypeName + "']]"
                + "//button[normalize-space()='" + label + "']");
    }
}
