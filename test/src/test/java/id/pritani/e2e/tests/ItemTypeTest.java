package id.pritani.e2e.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import id.pritani.e2e.base.BaseTest;
import id.pritani.e2e.config.Config;
import id.pritani.e2e.pages.ItemTypePage;
import id.pritani.e2e.pages.LoginPage;

public class ItemTypeTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void loginAsAdmin() {
        LoginPage login = new LoginPage(driver);
        login.goTo();
        login.login(Config.ADMIN_EMAIL, Config.ADMIN_PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(Config.BASE_URL + "/"));
    }

    @Test
    public void addItemType() {
        String name = uniqueName("Beras Uji");

        ItemTypePage itemTypePage = new ItemTypePage(driver);
        itemTypePage.goTo();
        assertEquals(itemTypePage.headerTitle(), "Jenis Barang");

        itemTypePage.openItemTypeModal()
                .addItemType(name, "Beras", "kg");

        assertEquals(itemTypePage.successMessage(), "Jenis barang berhasil ditambahkan.");
        assertEquals(driver.getCurrentUrl(), Config.BASE_URL + "/item-types");

        itemTypePage.search(name);
        assertTrue(itemTypePage.hasRow(name), "Jenis barang " + name + " should appear in the table");
    }

    @Test
    public void editItemType() {
        String name = uniqueName("Bekatul Uji");
        String editedName = name + " Revisi";

        ItemTypePage itemTypePage = new ItemTypePage(driver);
        itemTypePage.goTo();
        itemTypePage.openItemTypeModal()
                .addItemType(name, "Bekatul", "kg");

        itemTypePage.search(name);
        itemTypePage.editItemType(name, editedName, "Menir", "karung");

        assertEquals(itemTypePage.successMessage(), "Jenis barang berhasil diperbarui.");

        itemTypePage.search(editedName);
        assertTrue(itemTypePage.hasRow(editedName), "Jenis barang " + editedName + " should appear in the table");
        assertFalse(itemTypePage.hasRow(name), "Jenis barang " + name + " should no longer exist");
    }

    @Test
    public void deleteItemType() {
        String name = uniqueName("Sekam Uji");

        ItemTypePage itemTypePage = new ItemTypePage(driver);
        itemTypePage.goTo();
        itemTypePage.openItemTypeModal()
                .addItemType(name, "Sekam", "kg");

        itemTypePage.search(name);
        assertTrue(itemTypePage.hasRow(name), "Jenis barang " + name + " should appear before deletion");

        itemTypePage.deleteItemType(name);

        assertEquals(itemTypePage.successMessage(), "Jenis barang berhasil dihapus.");

        itemTypePage.search(name);
        assertFalse(itemTypePage.hasRow(name), "Jenis barang " + name + " should be removed from the table");
    }

    @Test
    public void addItemTypeWithoutNameShowsValidationError() {
        ItemTypePage itemTypePage = new ItemTypePage(driver);
        itemTypePage.goTo();
        itemTypePage.openItemTypeModal()
                .addItemType("", "Beras", "kg");

        assertEquals(itemTypePage.validationMessage(), "Nama barang wajib diisi.");
        assertTrue(itemTypePage.isModalOpen(), "Form jenis barang should stay open after a validation error");
        assertEquals(driver.getCurrentUrl(), Config.BASE_URL + "/item-types");
    }

    @Test
    public void duplicateNameInSameCategoryShowsValidationError() {
        String name = uniqueName("Gabah Uji");

        ItemTypePage itemTypePage = new ItemTypePage(driver);
        itemTypePage.goTo();
        itemTypePage.openItemTypeModal()
                .addItemType(name, "Gabah", "kg");
        assertEquals(itemTypePage.successMessage(), "Jenis barang berhasil ditambahkan.");

        itemTypePage.openItemTypeModal()
                .addItemType(name, "Gabah", "kg");

        assertEquals(itemTypePage.validationMessage(), "Nama barang sudah ada pada kategori ini.");
        assertTrue(itemTypePage.isModalOpen(), "Form jenis barang should stay open after a duplicate name");
    }

    @Test
    public void filterItemTypesByCategory() {
        String name = uniqueName("Menir Uji");

        ItemTypePage itemTypePage = new ItemTypePage(driver);
        itemTypePage.goTo();
        itemTypePage.openItemTypeModal()
                .addItemType(name, "Menir", "kg");

        itemTypePage.search(name);
        assertTrue(itemTypePage.hasRow(name), "Jenis barang " + name + " should appear before filtering");

        itemTypePage.filterByCategory("rice");
        assertFalse(itemTypePage.hasRow(name), "Jenis barang " + name + " should be hidden by the Beras filter");

        itemTypePage.filterByCategory("broken_rice");
        assertTrue(itemTypePage.hasRow(name), "Jenis barang " + name + " should appear again under the Menir filter");
    }

    private String uniqueName(String prefix) {
        return prefix + " " + System.currentTimeMillis();
    }
}
