package id.pritani.e2e.pages;

import id.pritani.e2e.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    private final WebDriver driver;

    private final By judul = By.xpath("//h1[normalize-space()='Masuk']");
    private final By email = By.id("login_email");
    private final By password = By.id("login_password");
    private final By tombolMasuk = By.cssSelector("button[type='submit']");
    private final By pesanAlert = By.cssSelector("[role='alert']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void goTo() {
        driver.get(Config.BASE_URL + "/login");
    }

    public String headerTitle() {
        return driver.findElement(judul).getText().trim();
    }

    public void login(String emailValue, String passwordValue) {
        driver.findElement(email).sendKeys(emailValue);
        driver.findElement(password).sendKeys(passwordValue);
        driver.findElement(tombolMasuk).click();
    }

    public String alert() {
        return driver.findElement(pesanAlert).getText().trim();
    }
}
