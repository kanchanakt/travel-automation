package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By flightsTab =
        By.xpath("//a[@href='/flights' or contains(@href,'flight') or normalize-space()='Flights']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String url) {
        driver.get(url);
        return this;
    }

    public FlightsPage goToFlightsSection() {
        click(flightsTab);
        return new FlightsPage(driver);
    }
}
