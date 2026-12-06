package id.pritani.e2e.tests;

import java.time.Duration;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import org.testng.annotations.Test;

import id.pritani.e2e.base.BaseTest;
import id.pritani.e2e.config.Config;
import id.pritani.e2e.pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test
    public void loginBerhasil() {
        LoginPage login = new LoginPage(driver);
        login.goTo();

        assertEquals(login.headerTitle(), "Masuk");

        login.login(Config.ADMIN_EMAIL, Config.ADMIN_PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(Config.BASE_URL + "/"));

        assertEquals(driver.getCurrentUrl(), Config.BASE_URL + "/");
        assertTrue(driver.getTitle().contains("Dashboard"));
    }

    @Test
    public void loginGagal() {
        LoginPage login = new LoginPage(driver);
        login.goTo();

        login.login("admin@pritani.test", "salah");

        assertEquals(login.alert(), "Email atau password salah.");
    }
}
