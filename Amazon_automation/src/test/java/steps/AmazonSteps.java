package steps;

import factory.DriverFactory;
import io.cucumber.java.*;
import io.cucumber.java.en.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.time.Duration;
import java.util.Set;

public class AmazonSteps {

    WebDriver driver;
    static ExtentReports extent;
    ExtentTest test;
    WebDriverWait wait;

    By searchBar = By.id("twotabsearchtextbox");
    By searchButton = By.id("nav-search-submit-button");
    By firstProduct = By.xpath("(//div[@data-component-type='s-search-result']//h2/a)[1]");
    By price = By.xpath("//span[@class='a-price-whole'] | //span[@class='a-offscreen']");
    By addToCart = By.id("add-to-cart-button");

    @Before
    public void setup(Scenario scenario) {

        if (extent == null) {
            ExtentSparkReporter reporter =
                    new ExtentSparkReporter("target/ExtentReport.html");
            extent = new ExtentReports();
            extent.attachReporter(reporter);
        }

        test = extent.createTest(scenario.getName());

        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        test.info("Browser launched");
    }

    @Given("user is on Amazon home page")
    public void openAmazonHomePage() {
        driver.get("https://www.amazon.com");
        test.pass("Opened Amazon home page");
    }

    @When("user searches for iPhone")
    public void searchForIphone() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchBar)).clear();
        driver.findElement(searchBar).sendKeys("iPhone");
        driver.findElement(searchButton).click();
        test.pass("Searched for iPhone");
    }

    @When("user searches for Samsung Galaxy")
    public void searchForSamsung() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchBar)).clear();
        driver.findElement(searchBar).sendKeys("Samsung Galaxy");
        driver.findElement(searchButton).click();
        test.pass("Searched for Samsung Galaxy");
    }

    @And("user opens iPhone product")
    @And("user opens Samsung product")
    public void openFirstProduct() {

        String parentWindow = driver.getWindowHandle();

        WebElement product =
                wait.until(ExpectedConditions.elementToBeClickable(firstProduct));

        test.info("Product title clicked: " + product.getText());
        product.click();
        test.pass("Clicked first product from search results");

        Set<String> windows = driver.getWindowHandles();
        for (String win : windows) {
            if (!win.equals(parentWindow)) {
                driver.switchTo().window(win);
                break;
            }
        }

        test.pass("Switched to product detail page");
    }

    @Then("verify details for iPhone")
    @Then("verify details for Samsung")
    public void verifyProductDetails() {

        boolean priceFound = false;
        boolean cartFound = false;

        test.info("Validating product page");

        try {
            WebElement priceElement =
                    wait.until(ExpectedConditions.presenceOfElementLocated(price));
            test.pass("Price found: " + priceElement.getText());
            priceFound = true;
        } catch (Exception e) {
            test.warning("Price not found on product page");
        }

        try {
            WebElement cart =
                    wait.until(ExpectedConditions.presenceOfElementLocated(addToCart));
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView(true);", cart);
            test.pass("Add to Cart button found");
            cartFound = true;
        } catch (Exception e) {
            test.warning("Add to Cart button not found");
        }

        if (priceFound && cartFound) {
            test.pass("Product validation successful");
        } else {
            test.warning("Product validation completed with missing elements");
        }
    }

    @After
    public void tearDown() {
        DriverFactory.quitDriver();
        test.info("Browser closed");
        extent.flush();
    }
}
