package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    // Wait until element is visible
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Wait until element is clickable
    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    // Safe click with JS fallback and stale retry
    protected void click(By locator) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                waitClickable(locator).click();
                return;
            } catch (StaleElementReferenceException e) {
                System.out.println(" Element became stale during click, retrying...");
            } catch (ElementClickInterceptedException e) {
                System.out.println("Click intercepted, using JS click fallback...");
                try {
                    WebElement el = driver.findElement(locator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                    return;
                } catch (Exception ignored) {}
            } catch (Exception e) {
                // fallback JS click
                try {
                    WebElement el = driver.findElement(locator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                    return;
                } catch (Exception ignored) {}
            }
        }
    }

    // Safe typing method with stale element retry and small delay for autocomplete
    protected void clearAndType(By locator, String text) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                WebElement el = waitVisible(locator);
                el.click();
                el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
                el.sendKeys(text);
                Thread.sleep(500); // small delay for suggestion refresh
                return;
            } catch (StaleElementReferenceException e) {
                System.out.println(" Element went stale during typing, retrying...");
            } catch (ElementNotInteractableException e) {
                System.out.println(" Element not interactable yet, retrying...");
            } catch (InterruptedException ignored) {}
        }
    }

    // Check if element exists in DOM
    protected boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // Get visible text from element
    protected String getText(By locator) {
        try {
            return waitVisible(locator).getText();
        } catch (StaleElementReferenceException e) {
            System.out.println("Retrying text retrieval due to stale reference...");
            return waitVisible(locator).getText();
        }
    }

    // Wait for partial title match
    protected void waitTitleContains(String part) {
        wait.until(ExpectedConditions.titleContains(part));
    }
}
