package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.*;
import utils.WebDriverFactory;

import java.util.ArrayList;

public class FlightSearchTest {
    private WebDriver driver;

    @BeforeClass
    public void setUp() {
        driver = WebDriverFactory.createDriver();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    public void flightSearchAutomationTest() {
        // 1) Navigate to app
        HomePage home = new HomePage(driver).open("https://www.cleartrip.com/");

        // 2) Go to Flights
        FlightsPage flights = home.goToFlightsSection();

        // 3) Enter source/destination
        flights.enterSource("Bengaluru")
               .enterDestination("Delhi")

               // 4) Select a date next month
               .selectNextMonthDate()

               // 5) Click Search
               .clickSearch();

        // 6) Identify and print cheapest and second cheapest flight details
        SearchResultsPage results = new SearchResultsPage(driver);
        results.printCheapestTwo();
        Assert.assertTrue(results.hasAtLeastNResults(1), "No results loaded!");

        // 7) Open a new tab in same session, switch to it, and go to Google
        String originalWindow = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get("https://www.google.com/");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("google"));
        System.out.println("Opened Google in a new tab.");

        //  Additional scenario:
        // 8) Switch back to results tab and re-validate results are still present
        for (String h : driver.getWindowHandles()) {
            if (h.equals(originalWindow)) {
                driver.switchTo().window(h);
                break;
            }
        }
        System.out.println("Switched back to results tab.");
        Assert.assertTrue(results.hasAtLeastNResults(1), "Results disappeared after tab switch!");
    }
}
