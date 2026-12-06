package id.pritani.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By judul = By.xpath("//h1[normalize-space()='Masuk']");
    private final By email = By.id("login_email");
    private final By password = By.id("login_password");
    private final By tombolMasuk = By.cssSelector("button[type='submit']");
    private final By pesanAlert = By.cssSelector("[role='alert']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void goTo() {
        open("/login");
    }

    public String headerTitle() {
        return text(judul);
    }

    public void login(String emailValue, String passwordValue) {
        type(email, emailValue);
        type(password, passwordValue);
        click(tombolMasuk);
    }

    public String alert() {
        return text(pesanAlert);
    }
}
