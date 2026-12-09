package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.EnvironmentConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * OpenCart 4 Shopping Cart page (route=checkout/cart).
 * Covers manual cases TC_025–TC_049: item rows, quantity update, remove,
 * totals, coupon, gift certificate, shipping estimate, header cart, checkout entry.
 */
public class CartPage extends BasePage {

    private static final String CART_URL      = EnvironmentConfig.route("checkout/cart");
    private static final String CHECKOUT_URL  = EnvironmentConfig.route("checkout/checkout");

    // Cart table rows (OpenCart 4 default theme uses table.table-bordered inside #checkout-cart)
    private static final By CART_ROWS        = By.cssSelector("#checkout-cart table tbody tr, #content table.table-bordered tbody tr");
    private static final By PRODUCT_NAME_LINK = By.cssSelector("#checkout-cart table tbody tr td:nth-child(2) a, #content table.table-bordered tbody tr td:nth-child(2) a");
    private static final By QUANTITY_INPUTS  = By.cssSelector("#checkout-cart input[name*='quantity'], #content table.table-bordered input[name*='quantity']");
    private static final By UPDATE_BUTTON    = By.cssSelector("#checkout-cart button[data-original-title='Update'], #checkout-cart button[type='submit'], #content table.table-bordered button[type='submit']");
    private static final By REMOVE_BUTTONS  = By.cssSelector("#checkout-cart button[data-original-title='Remove'], #checkout-cart .btn-danger, #content table.table-bordered .btn-danger");

    private static final By EMPTY_CART_MSG  = By.xpath("//div[@id='content']//p[contains(.,'Your shopping cart is empty')]");
    private static final By CONTINUE_BUTTON = By.cssSelector("#content a.btn-primary, #content a[href*='common/home']");

    private static final By SUB_TOTAL       = By.xpath("//table[contains(@class,'table')]//td[contains(.,'Sub-Total')]/following-sibling::td");
    private static final By ECO_TAX         = By.xpath("//table[contains(@class,'table')]//td[contains(.,'Eco Tax')]/following-sibling::td");
    private static final By VAT             = By.xpath("//table[contains(@class,'table')]//td[contains(.,'VAT')]/following-sibling::td");
    private static final By TOTAL           = By.xpath("//table[contains(@class,'table')]//td[contains(.,'Total')]/following-sibling::td");

    private static final By COUPON_INPUT    = By.id("input-coupon");
    private static final By COUPON_APPLY    = By.id("button-coupon");
    private static final By GIFT_INPUT      = By.id("input-voucher");
    private static final By GIFT_APPLY      = By.id("button-voucher");
    private static final By COUPON_ALERT    = By.cssSelector("#alert .alert-success, #alert .alert-danger, #alert .alert-warning");

    private static final By SHIPPING_COUNTRY = By.id("input-shipping-country");
    private static final By SHIPPING_ZONE    = By.id("input-shipping-zone");
    private static final By SHIPPING_POSTCODE= By.id("input-shipping-postcode");
    private static final By GET_QUOTES       = By.id("button-quotes");

    private static final By HEADER_CART_BUTTON = By.cssSelector("#header-cart button, #cart button, #header-cart a");

    @FindBy(css = "#content h1")
    private WebElement pageHeader;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    // ------------------------------------------------------------------
    // Navigation
    // ------------------------------------------------------------------
    public void navigateToCart() {
        navigateTo(CART_URL);
        waitHelper.customWait(300);
    }

    public void navigateToCheckout() {
        navigateTo(CHECKOUT_URL);
        waitHelper.customWait(300);
    }

    public void continueShopping() {
        clickElement(driver.findElement(CONTINUE_BUTTON));
        waitHelper.waitForPageLoad();
    }

    // ------------------------------------------------------------------
    // Item rows (TC_025, TC_026)
    // ------------------------------------------------------------------
    public int getCartItemCount() {
        try { return driver.findElements(CART_ROWS).size(); }
        catch (Exception e) { return 0; }
    }

    public List<String> getCartProductNames() {
        List<String> names = new ArrayList<>();
        try {
            for (WebElement link : driver.findElements(PRODUCT_NAME_LINK)) {
                String t = link.getText().trim();
                if (!t.isEmpty()) names.add(t);
            }
        } catch (Exception ignored) {}
        return names;
    }

    public boolean isProductImageDisplayed(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return false;
            return !rows.get(rowIndex).findElements(By.cssSelector("td:nth-child(1) img")).isEmpty();
        } catch (Exception e) { return false; }
    }

    public String getProductModel(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return "";
            return rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
        } catch (Exception e) { return ""; }
    }

    public String getQuantityValue(int rowIndex) {
        try {
            List<WebElement> inputs = driver.findElements(QUANTITY_INPUTS);
            if (rowIndex >= inputs.size()) return "";
            return inputs.get(rowIndex).getAttribute("value");
        } catch (Exception e) { return ""; }
    }

    public String getUnitPrice(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return "";
            return rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(5)")).getText().trim();
        } catch (Exception e) { return ""; }
    }

    public String getLineTotal(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return "";
            return rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(6)")).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Quantity update (TC_029, TC_030, TC_034)
    // ------------------------------------------------------------------
    public void setQuantity(int rowIndex, int qty) {
        try {
            List<WebElement> inputs = driver.findElements(QUANTITY_INPUTS);
            if (rowIndex >= inputs.size()) return;
            WebElement input = inputs.get(rowIndex);
            scrollToElement(input);
            input.clear();
            input.sendKeys(String.valueOf(qty));
        } catch (Exception e) {
            System.out.println("⚠ Could not set quantity: " + e.getMessage());
        }
    }

    public void clickUpdate() {
        try {
            clickElement(driver.findElement(UPDATE_BUTTON));
            waitHelper.customWait(800);
        } catch (Exception e) {
            System.out.println("⚠ Update button click failed: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Remove (TC_031, TC_032, TC_036)
    // ------------------------------------------------------------------
    public void removeItem(int rowIndex) {
        try {
            List<WebElement> buttons = driver.findElements(REMOVE_BUTTONS);
            if (rowIndex >= buttons.size()) return;
            WebElement btn = buttons.get(rowIndex);
            scrollToElement(btn);
            clickElement(btn);
            waitHelper.customWait(700);
        } catch (Exception e) {
            System.out.println("⚠ Remove failed: " + e.getMessage());
        }
    }

    public void removeAllItems() {
        while (getCartItemCount() > 0) {
            removeItem(0);
            waitHelper.customWait(500);
        }
    }

    // ------------------------------------------------------------------
    // Empty state (TC_031, TC_036)
    // ------------------------------------------------------------------
    public boolean isCartEmpty() {
        try {
            return !driver.findElements(EMPTY_CART_MSG).isEmpty()
                    && driver.findElements(CART_ROWS).isEmpty();
        } catch (Exception e) { return false; }
    }

    public String getEmptyCartMessage() {
        try {
            List<WebElement> msgs = driver.findElements(EMPTY_CART_MSG);
            return msgs.isEmpty() ? "" : msgs.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Totals (TC_033, TC_034, TC_035)
    // ------------------------------------------------------------------
    public String getSubTotal()  { return getTextOrEmpty(SUB_TOTAL); }
    public String getEcoTax()    { return getTextOrEmpty(ECO_TAX); }
    public String getVat()       { return getTextOrEmpty(VAT); }
    public String getTotal()     { return getTextOrEmpty(TOTAL); }

    private String getTextOrEmpty(By locator) {
        try {
            List<WebElement> els = driver.findElements(locator);
            return els.isEmpty() ? "" : els.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Coupon / Gift certificate (TC_039–TC_043)
    // ------------------------------------------------------------------
    public void applyCoupon(String code) {
        try {
            WebElement input = driver.findElement(COUPON_INPUT);
            scrollToElement(input);
            input.clear();
            if (code != null && !code.isEmpty()) input.sendKeys(code);
            clickElement(driver.findElement(COUPON_APPLY));
            waitHelper.customWait(800);
        } catch (Exception e) {
            System.out.println("⚠ Coupon apply failed: " + e.getMessage());
        }
    }

    public void applyGiftCertificate(String code) {
        try {
            WebElement input = driver.findElement(GIFT_INPUT);
            scrollToElement(input);
            input.clear();
            if (code != null && !code.isEmpty()) input.sendKeys(code);
            clickElement(driver.findElement(GIFT_APPLY));
            waitHelper.customWait(800);
        } catch (Exception e) {
            System.out.println("⚠ Gift certificate apply failed: " + e.getMessage());
        }
    }

    public String getCouponAlertText() {
        try {
            List<WebElement> alerts = driver.findElements(COUPON_ALERT);
            return alerts.isEmpty() ? "" : alerts.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    public boolean isCouponSuccessDisplayed() {
        try {
            List<WebElement> success = driver.findElements(By.cssSelector("#alert .alert-success"));
            return !success.isEmpty() && success.get(0).isDisplayed();
        } catch (Exception e) { return false; }
    }

    // ------------------------------------------------------------------
    // Shipping estimate (TC_037, TC_038)
    // ------------------------------------------------------------------
    public void estimateShipping(String country, String zone, String postcode) {
        try {
            if (country != null) new org.openqa.selenium.support.ui.Select(driver.findElement(SHIPPING_COUNTRY)).selectByVisibleText(country);
            waitHelper.customWait(400);
            if (zone != null && !zone.isEmpty()) new org.openqa.selenium.support.ui.Select(driver.findElement(SHIPPING_ZONE)).selectByVisibleText(zone);
            if (postcode != null) driver.findElement(SHIPPING_POSTCODE).sendKeys(postcode);
            clickElement(driver.findElement(GET_QUOTES));
            waitHelper.customWait(800);
        } catch (Exception e) {
            System.out.println("⚠ Shipping estimate failed: " + e.getMessage());
        }
    }

    public boolean isShippingQuoteVisible() {
        try {
            return !driver.findElements(By.cssSelector("input[name='shipping_method']")).isEmpty();
        } catch (Exception e) { return false; }
    }

    public String getShippingValidationError() {
        try {
            List<WebElement> errs = driver.findElements(By.cssSelector("#alert .alert-danger, .text-danger"));
            return errs.isEmpty() ? "" : errs.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Header cart (TC_035, TC_036)
    // ------------------------------------------------------------------
    public String getHeaderCartText() {
        try { return driver.findElement(HEADER_CART_BUTTON).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Checkout entry (TC_046, TC_047)
    // ------------------------------------------------------------------
    public void clickCheckout() {
        try {
            clickElement(driver.findElement(By.cssSelector("#content a.btn-primary[href*='checkout/checkout'], a[href*='checkout/checkout']")));
            waitHelper.waitForPageLoad();
        } catch (Exception e) {
            System.out.println("⚠ Checkout click failed: " + e.getMessage());
        }
    }

    public boolean isOnCheckoutPage() {
        return driver.getCurrentUrl().contains("checkout/checkout");
    }

    public boolean isRedirectedToCart() {
        return driver.getCurrentUrl().contains("checkout/cart");
    }
}