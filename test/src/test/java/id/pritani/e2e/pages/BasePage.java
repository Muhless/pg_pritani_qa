package id.pritani.e2e.pages;

import id.pritani.e2e.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected void open(String path) {
        driver.get(Config.BASE_URL + path);
    }

    protected WebElement find(By locator) {
        return driver.findElement(locator);
    }

    protected void click(By locator) {
        find(locator).click();
    }

    protected void type(By locator, String value) {
        find(locator).sendKeys(value);
    }

    protected void replace(By locator, String value) {
        var element = find(locator);
        element.clear();
        element.sendKeys(value);
    }

    protected String text(By locator) {
        // Navigasi bisa men-commit dokumen tepat setelah findElement, membuat
        // elemen jadi stale. FluentWait mengulang find + getText sampai stabil.
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> d.findElement(locator).getText().trim());
    }

    protected void select(By locator, String value) {
        new Select(find(locator)).selectByValue(value);
    }
}
