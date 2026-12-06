package id.pritani.e2e.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import id.pritani.e2e.base.BaseTest;
import id.pritani.e2e.config.Config;
import id.pritani.e2e.pages.FarmerPage;
import id.pritani.e2e.pages.LoginPage;

public class FarmerTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void loginAsAdmin() {
        LoginPage login = new LoginPage(driver);
        login.goTo();
        login.login(Config.ADMIN_EMAIL, Config.ADMIN_PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(Config.BASE_URL + "/"));
    }

    @Test
    public void addFarmer() {
        String name = "Michael Test " + System.currentTimeMillis();
        String nik = uniqueNik();

        FarmerPage farmerPage = new FarmerPage(driver);
        farmerPage.goTo();
        assertEquals(farmerPage.headerTitle(), "Petani");

        farmerPage.openAddForm()
                .addFarmer(name, nik, "08871165551", "Kp. Kiara RT.06 RW.01");

        assertEquals(farmerPage.successMessage(), "Petani berhasil ditambahkan.");
        assertEquals(driver.getCurrentUrl(), Config.BASE_URL + "/farmers");

        farmerPage.search(name);
        assertTrue(farmerPage.hasRow(name), "Petani " + name + " should appear in the table");
    }

    private String uniqueNik() {
        return String.valueOf(
                ThreadLocalRandom.current().nextLong(1_000_000_000_000_000L, 9_000_000_000_000_000L));
    }
}
