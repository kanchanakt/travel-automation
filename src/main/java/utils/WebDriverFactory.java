package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class WebDriverFactory {

    public static WebDriver createDriver() {
        // Always download matching driver for your installed Chrome
        WebDriverManager.chromedriver().clearResolutionCache().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--start-maximized");

        WebDriver driver = null;
        try {
            driver = new ChromeDriver(options);
        } catch (Exception e) {
            System.out.println("Chrome launch failed. Retrying in headless mode...");
            options.addArguments("--headless=new"); // headless fallback
            driver = new ChromeDriver(options);
        }
        return driver;
    }
}
