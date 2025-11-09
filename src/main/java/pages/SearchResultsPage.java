package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.*;
import java.util.stream.Collectors;

public class SearchResultsPage extends BasePage {

    private final By priceCells = By.xpath(
        "//div[contains(@class,'price') or contains(text(),'₹') or " +
        "contains(@data-testid,'price') or contains(@class,'amount')]"
    );

    private final By flightCard = By.xpath(
        "//div[contains(@class,'flight') or contains(@class,'result') or contains(@class,'card')]"
    );

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until flight search results (cards or prices) are visible.
     */
    public void waitForResults() {
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(flightCard),
                ExpectedConditions.visibilityOfElementLocated(priceCells)
            ));
            Thread.sleep(1500); // allow dynamic data to settle
        } catch (Exception e) {
            System.out.println("Timeout: Flight results not visible yet.");
        }
    }

    /**
     * Reads and sorts flight prices in ascending order.
     * Filters invalid or duplicate values.
     */
    public List<Integer> getSortedFlightPrices() {
        waitForResults();

        List<WebElement> priceElements = driver.findElements(priceCells);
        List<Integer> prices = new ArrayList<>();

        for (WebElement element : priceElements) {
            try {
                String raw = element.getText().replaceAll("[^0-9]", "");
                if (!raw.isEmpty()) {
                    int value = Integer.parseInt(raw);
                    if (value > 100) prices.add(value); // ignore small junk
                }
            } catch (StaleElementReferenceException ignored) {
                System.out.println("Price element went stale, skipping...");
            }
        }

        if (prices.isEmpty()) {
            System.out.println("No flight prices found on the page.");
            return prices;
        }

        // Remove duplicates and sort ascending
        prices = prices.stream().distinct().sorted().collect(Collectors.toList());
        System.out.println("Found " + prices.size() + " valid flight prices.");
        return prices;
    }

    /**
     * Prints the cheapest and second cheapest flight prices (if available).
     */
    public void printCheapestTwo() {
        List<Integer> sortedPrices = getSortedFlightPrices();

        if (sortedPrices.size() >= 2) {
            System.out.println("----------------------------------------");
            System.out.println("Cheapest Flight Price: ₹" + sortedPrices.get(0));
            System.out.println("Second Cheapest Price: ₹" + sortedPrices.get(1));
            System.out.println("----------------------------------------");
        } else if (sortedPrices.size() == 1) {
            System.out.println("Only one flight available. Price: ₹" + sortedPrices.get(0));
        } else {
            System.out.println("No valid flight prices found to compare.");
        }
    }

    
    public boolean hasAtLeastNResults(int n) {
        try {
            waitForResults();
            List<WebElement> priceElements = driver.findElements(priceCells);
            int validCount = 0;

            for (WebElement el : priceElements) {
                try {
                    String txt = el.getText().replaceAll("[^0-9]", "");
                    if (!txt.isEmpty() && Integer.parseInt(txt) > 100) validCount++;
                } catch (Exception ignored) {}
            }

            System.out.println("Found " + validCount + " valid flight prices on the page.");
            return validCount >= n;

        } catch (Exception e) {
            System.out.println("Error while validating results: " + e.getMessage());
            return false;
        }
    }
}
