package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;

public class FlightsPage extends BasePage {

    private final By fromInput = By.xpath("//input[@placeholder='Where from?' or @id='from' or contains(@aria-label,'From')]");
    private final By toInput   = By.xpath("//input[@placeholder='Where to?' or @id='to' or contains(@aria-label,'To')]");
    private final By suggestionFirst = By.xpath("(//ul[contains(@class,'autocomplete') or contains(@class,'suggest')]//li)[1]");

    private final By openCalendar = By.xpath("//div[contains(@class,'date') or @role='button' or .//input[contains(@placeholder,'Depart')]]");
    private final By nextMonthBtn = By.xpath("//button[contains(@aria-label,'Next month') or contains(@data-testid,'next') or contains(.,'next')]");
    private final By anyEnabledDayNextMonth = By.xpath("(//div[@role='grid' or @aria-label]//div[not(@aria-disabled='true') and @role='gridcell'])[1]");

    private final By searchBtn = By.xpath("//button[contains(.,'Search') or contains(.,'Search flights') or @type='submit']");

    public FlightsPage(WebDriver driver) {
        super(driver);
    }

    /** 
     * Enters the source city into the "From" field with retry handling 
     */
    public FlightsPage enterSource(String city) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                clearAndType(fromInput, city);
                Thread.sleep(800); // wait for suggestions to appear
                if (isPresent(suggestionFirst)) click(suggestionFirst);
                break;
            } catch (StaleElementReferenceException e) {
                System.out.println("⚠️ Source input went stale. Retrying...");
            } catch (InterruptedException ignored) {}
        }
        return this;
    }

    /** 
     * Enters the destination city into the "To" field with retry handling 
     */
    public FlightsPage enterDestination(String city) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                clearAndType(toInput, city);
                Thread.sleep(800); // small delay for autosuggest
                if (isPresent(suggestionFirst)) click(suggestionFirst);
                break;
            } catch (StaleElementReferenceException e) {
                System.out.println("⚠️ Destination input went stale. Retrying...");
            } catch (InterruptedException ignored) {}
        }
        return this;
    }

    /**
     * Selects any available date from the next month in the calendar widget
     */
    public FlightsPage selectNextMonthDate() {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                click(openCalendar);
                Thread.sleep(500);
                click(nextMonthBtn);
                Thread.sleep(500);
                click(anyEnabledDayNextMonth);
                break;
            } catch (StaleElementReferenceException e) {
                System.out.println(" Calendar elements went stale. Retrying...");
            } catch (InterruptedException ignored) {}
        }
        return this;
    }

    /**
     * Clicks the Search button and transitions to the Search Results page
     */
    public SearchResultsPage clickSearch() {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                click(searchBtn);
                break;
            } catch (StaleElementReferenceException e) {
                System.out.println("Search button went stale. Retrying...");
            }
        }
        return new SearchResultsPage(driver);
    }
}
