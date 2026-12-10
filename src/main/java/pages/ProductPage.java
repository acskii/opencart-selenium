package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * OpenCart 4 Product Detail page (route=product/product&product_id=...).
 */
public class ProductPage extends BasePage {

    private static final By QUANTITY_INPUT   = By.id("input-quantity");
    private static final By ADD_TO_CART_BTN  = By.id("button-cart");
    private static final By WISHLIST_BTN     = By.cssSelector("#button-wishlist, button[formaction*='wishlist.add']");
    private static final By COMPARE_BTN      = By.cssSelector("#button-compare, button[formaction*='compare.add']");
    private static final By SUCCESS_ALERT    = By.cssSelector("#alert .alert-success");
    private static final By REVIEW_TAB       = By.cssSelector("a[href='#tab-review']");
    private static final By REVIEW_NAME      = By.id("input-author");
    private static final By REVIEW_TEXT      = By.id("input-text");
    private static final By REVIEW_RATING    = By.cssSelector("input[name='rating']");
    private static final By REVIEW_SUBMIT    = By.id("button-review");
    private static final By REVIEW_SUCCESS   = By.cssSelector("#alert .alert-success, .text-success");

    @FindBy(css = "#content h1")
    private WebElement productTitle;

    @FindBy(css = ".price-new, .price")
    private WebElement productPrice;

    public ProductPage(WebDriver driver) { super(driver); }

    // ------------------------------------------------------------------
    // Navigation
    // ------------------------------------------------------------------
    public boolean isOnProductPage() {
        return driver.getCurrentUrl().contains("product/product");
    }

    public String getProductName() {
        try { return productTitle.getText().trim(); }
        catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Quantity / Add to cart
    // ------------------------------------------------------------------
    public void setQuantity(int qty) {
        try {
            WebElement input = driver.findElement(QUANTITY_INPUT);
            scrollToElement(input);
            input.clear();
            input.sendKeys(String.valueOf(qty));
        } catch (Exception e) {
            System.out.println("⚠ Could not set quantity: " + e.getMessage());
        }
    }

    public void addToCart() {
        try {
            clickElement(driver.findElement(ADD_TO_CART_BTN));
            waitHelper.customWait(800);
        } catch (Exception e) {
            System.out.println("⚠ Add to cart failed: " + e.getMessage());
        }
    }

    public boolean isAddToCartSuccessDisplayed() {
        try {
            List<WebElement> alerts = driver.findElements(SUCCESS_ALERT);
            return !alerts.isEmpty() && alerts.get(0).isDisplayed();
        } catch (Exception e) { return false; }
    }

    // ------------------------------------------------------------------
    // Wishlist / Compare
    // ------------------------------------------------------------------
    public void clickWishlist() {
        try {
            clickElement(driver.findElement(WISHLIST_BTN));
            waitHelper.customWait(600);
        } catch (Exception e) {
            System.out.println("⚠ Wishlist click failed: " + e.getMessage());
        }
    }

    public void clickCompare() {
        try {
            clickElement(driver.findElement(COMPARE_BTN));
            waitHelper.customWait(600);
        } catch (Exception e) {
            System.out.println("⚠ Compare click failed: " + e.getMessage());
        }
    }

    public boolean isWishlistSuccessDisplayed() {
        try {
            return !driver.findElements(SUCCESS_ALERT).isEmpty();
        } catch (Exception e) { return false; }
    }

    // ------------------------------------------------------------------
    // Reviews
    // ------------------------------------------------------------------
    public void openReviewTab() {
        try {
            clickElement(driver.findElement(REVIEW_TAB));
            waitHelper.customWait(400);
        } catch (Exception e) {
            System.out.println("⚠ Review tab not available: " + e.getMessage());
        }
    }

    public void submitReview(String name, String text, int rating) {
        try {
            WebElement nameInput = driver.findElement(REVIEW_NAME);
            nameInput.clear();
            nameInput.sendKeys(name);
            WebElement textArea = driver.findElement(REVIEW_TEXT);
            textArea.clear();
            textArea.sendKeys(text);
            List<WebElement> stars = driver.findElements(REVIEW_RATING);
            if (rating > 0 && rating <= stars.size()) stars.get(rating - 1).click();
            clickElement(driver.findElement(REVIEW_SUBMIT));
            waitHelper.customWait(800);
        } catch (Exception e) {
            System.out.println("⚠ Review submission failed: " + e.getMessage());
        }
    }

    public boolean isReviewSuccessDisplayed() {
        try {
            return !driver.findElements(REVIEW_SUCCESS).isEmpty();
        } catch (Exception e) { return false; }
    }
}