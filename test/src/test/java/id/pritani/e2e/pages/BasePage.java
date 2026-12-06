package id.pritani.e2e.pages;

import id.pritani.e2e.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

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

    protected String text(By locator) {
        return find(locator).getText().trim();
    }
}
