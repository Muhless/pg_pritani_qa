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
import id.pritani.e2e.pages.CustomerPage;
import id.pritani.e2e.pages.LoginPage;

public class CustomerTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void loginAsAdmin() {
        LoginPage login = new LoginPage(driver);
        login.goTo();
        login.login(Config.ADMIN_EMAIL, Config.ADMIN_PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(Config.BASE_URL + "/"));
    }

    @Test
    public void addCustomer() {
        String name = uniqueName();

        CustomerPage customerPage = new CustomerPage(driver);
        customerPage.goTo();
        assertEquals(customerPage.headerTitle(), "Pelanggan");

        customerPage.openCustomerModal()
                .addCustomer(name, "Toko", "08871165522", "Kp. Juanda No.02");

        assertEquals(customerPage.successMessage(), "Pelanggan berhasil ditambahkan.");
        assertEquals(driver.getCurrentUrl(), Config.BASE_URL + "/customers");

        customerPage.search(name);
        assertTrue(customerPage.hasRow(name), "Pelanggan " + name + " should appear in the table");
    }

    @Test
    public void editCustomer() {
        String name = uniqueName();
        String editedName = name + " edited";

        CustomerPage customerPage = new CustomerPage(driver);
        customerPage.goTo();
        customerPage.openCustomerModal()
                .addCustomer(name, "Toko", "08871165522", "Kp. Juanda No.02");

        customerPage.search(name);
        customerPage.editCustomer(name, editedName, "Distributor", "08871165553", "Kp. Kiara");

        assertEquals(customerPage.successMessage(), "Data pelanggan berhasil diperbarui.");

        customerPage.search(editedName);
        assertTrue(customerPage.hasRow(editedName), "Pelanggan " + editedName + " should appear in the table");
        assertFalse(customerPage.hasRow(name), "Pelanggan " + name + " should no longer exist");
    }

    @Test
    public void deleteCustomer() {
        String name = uniqueName();

        CustomerPage customerPage = new CustomerPage(driver);
        customerPage.goTo();
        customerPage.openCustomerModal()
                .addCustomer(name, "Toko", "08871165522", "Kp. Juanda No.02");

        customerPage.search(name);
        assertTrue(customerPage.hasRow(name), "Pelanggan " + name + " should appear before deletion");

        customerPage.deleteCustomer(name);

        assertEquals(customerPage.successMessage(), "Pelanggan berhasil dihapus.");

        customerPage.search(name);
        assertFalse(customerPage.hasRow(name), "Pelanggan " + name + " should be removed from the table");
    }

    private String uniqueName() {
        return "Customer " + System.currentTimeMillis();
    }
}
