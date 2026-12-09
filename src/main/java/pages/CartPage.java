package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;
import utils.EnvironmentConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * OpenCart 4.1.0.4 Shopping Cart page (route=checkout/cart).
 * Selectors verified against the live "Shopping Cart.html" snapshot.
 *
 * Important facts from the actual DOM:
 *   • Cart table: 5 columns [Image | Product(+Model) | Quantity form | Unit Price | Total]
 *     – Product model is inside  td:nth-child(2) small  → " - Model: Product 6"
 *   • Rows live inside  #output-cart > table
 *   • Totals live inside  <tfoot id="checkout-total">
 *   • Row remove is  <a class="btn btn-danger" href="…cart.remove">
 *   • Row update is  <button formaction="…cart.edit" title="Update">
 *   • Coupon apply is <button formaction="…coupon.save">  (NO id)
 *   • Shipping form IDs:  #input-country  /  #input-zone  /  #input-postcode  /  #button-quote
 *   • Gift Certificate accordion is NOT rendered on this build.
 */
public class CartPage extends BasePage {

    private static final String CART_URL     = EnvironmentConfig.route("checkout/cart");
    private static final String CHECKOUT_URL = EnvironmentConfig.route("checkout/checkout");

    // ---- Cart table ---------------------------------------------------
    private static final By CART_ROWS        = By.cssSelector("#output-cart > table > tbody > tr");
    private static final By PRODUCT_NAME_LINK = By.cssSelector("#output-cart tbody tr td:nth-child(2) a");
    private static final By MODEL_TEXT        = By.cssSelector("#output-cart tbody tr td:nth-child(2) small");
    private static final By QUANTITY_INPUTS   = By.cssSelector("#output-cart input[name='quantity']");
    private static final By UPDATE_BUTTON     = By.cssSelector(
            "#output-cart button[formaction*='cart.edit'], #output-cart button[title='Update']");
    private static final By REMOVE_BUTTONS    = By.cssSelector(
            "#output-cart a[href*='cart.remove'], #output-cart a[title='Remove']");

    // ---- Empty state --------------------------------------------------
    private static final By EMPTY_CART_MSG   = By.xpath(
            "//div[@id='content']//p[contains(.,'shopping cart is empty')]"
                    + " | //div[@id='content']//*[contains(text(),'shopping cart is empty')]");
    private static final By CONTINUE_BUTTON  = By.cssSelector(
            "#content a[href*='common/home'], #content a.btn-light");

    // ---- Totals (scoped to tfoot#checkout-total) ----------------------
    private static final By SUB_TOTAL = By.xpath("//tfoot[@id='checkout-total']//tr[td[contains(.,'Sub-Total')]]/td[last()]");
    private static final By ECO_TAX   = By.xpath("//tfoot[@id='checkout-total']//tr[td[contains(.,'Eco Tax')]]/td[last()]");
    private static final By VAT       = By.xpath("//tfoot[@id='checkout-total']//tr[td[contains(.,'VAT')]]/td[last()]");
    private static final By TOTAL     = By.xpath("//tfoot[@id='checkout-total']//tr[td[normalize-space()='Total']]/td[last()]");

    // ---- Coupon --------------------------------------------------------
    private static final By COUPON_INPUT = By.id("input-coupon");
    private static final By COUPON_APPLY = By.cssSelector(
            "button[formaction*='coupon.save'], #content button[formaction*='coupon.save']");
    private static final By COUPON_ALERT = By.cssSelector(
            "#alert .alert-success, #alert .alert-danger, #alert .alert-warning");

    // ---- Gift certificate (kept for forward-compat; section absent here) ----
    private static final By GIFT_INPUT = By.id("input-voucher");
    private static final By GIFT_APPLY = By.cssSelector("button[formaction*='voucher.save']");

    // ---- Shipping quote ------------------------------------------------
    private static final By SHIPPING_TOGGLE = By.cssSelector(
            "button[data-bs-target='#collapse-shipping'], a[href='#collapse-shipping']");
    private static final By SHIPPING_COUNTRY  = By.id("input-country");
    private static final By SHIPPING_ZONE     = By.id("input-zone");
    private static final By SHIPPING_POSTCODE = By.id("input-postcode");
    private static final By GET_QUOTES        = By.id("button-quote");
    private static final By SHIPPING_VALIDATION_ERROR = By.cssSelector(
            "#form-quote .invalid-feedback.d-block, #alert .alert-danger, #alert .alert-warning");

    // ---- Header cart ---------------------------------------------------
    private static final By HEADER_CART_BUTTON = By.cssSelector(
            "#cart .dropdown > button, #cart button, #header-cart button");

    @FindBy(css = "#content h1")
    private WebElement pageHeader;

    public CartPage(WebDriver driver) { super(driver); }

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
    // Item rows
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

    /** Column 2 contains " - Model: Product 6". Extract "Product 6". */
    public String getProductModel(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return "";
            List<WebElement> smalls = rows.get(rowIndex).findElements(MODEL_TEXT);
            if (smalls.isEmpty()) return "";
            String raw = smalls.get(0).getText().trim();          // " - Model: Product 6"
            int idx = raw.indexOf("Model:");
            return idx >= 0 ? raw.substring(idx + "Model:".length()).trim() : raw;
        } catch (Exception e) { return ""; }
    }

    public String getQuantityValue(int rowIndex) {
        try {
            List<WebElement> inputs = driver.findElements(QUANTITY_INPUTS);
            if (rowIndex >= inputs.size()) return "";
            return inputs.get(rowIndex).getAttribute("value");
        } catch (Exception e) { return ""; }
    }

    /** Unit price is column 4 in the real DOM (header order: Image, Product, Qty, Unit Price, Total). */
    public String getUnitPrice(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return "";
            return rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(4)")).getText().trim();
        } catch (Exception e) { return ""; }
    }

    /** Line total is column 5. */
    public String getLineTotal(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex >= rows.size()) return "";
            return rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(5)")).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Quantity update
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
    // Remove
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
        int guard = 0;
        while (getCartItemCount() > 0 && guard++ < 10) {
            removeItem(0);
            waitHelper.customWait(500);
        }
    }

    // ------------------------------------------------------------------
    // Empty state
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

    public boolean isContinueButtonVisible() {
        try {
            List<WebElement> els = driver.findElements(CONTINUE_BUTTON);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) { return false; }
    }

    // ------------------------------------------------------------------
    // Totals
    // ------------------------------------------------------------------
    public String getSubTotal() { return getTextOrEmpty(SUB_TOTAL); }
    public String getEcoTax()   { return getTextOrEmpty(ECO_TAX); }
    public String getVat()      { return getTextOrEmpty(VAT); }
    public String getTotal()    { return getTextOrEmpty(TOTAL); }

    private String getTextOrEmpty(By locator) {
        try {
            List<WebElement> els = driver.findElements(locator);
            return els.isEmpty() ? "" : els.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Coupon / Gift certificate
    // ------------------------------------------------------------------
    public void applyCoupon(String code) {
        try {
            WebElement input = driver.findElement(COUPON_INPUT);
            scrollToElement(input);
            input.clear();
            if (code != null && !code.isEmpty()) input.sendKeys(code);
            clickElement(driver.findElement(COUPON_APPLY));
            waitHelper.customWait(1000);
        } catch (Exception e) {
            System.out.println("⚠ Coupon apply failed: " + e.getMessage());
        }
    }

    /** Gift certificate accordion is not rendered in this build — safe no-op. */
    public boolean hasGiftCertificateSection() {
        return !driver.findElements(GIFT_INPUT).isEmpty()
                || !driver.findElements(By.cssSelector("[data-bs-target='#collapse-voucher']")).isEmpty();
    }

    public void applyGiftCertificate(String code) {
        if (!hasGiftCertificateSection()) {
            System.out.println("⚠ Gift certificate section not present in this build — skipping");
            return;
        }
        try {
            WebElement input = driver.findElement(GIFT_INPUT);
            scrollToElement(input);
            input.clear();
            if (code != null && !code.isEmpty()) input.sendKeys(code);
            clickElement(driver.findElement(GIFT_APPLY));
            waitHelper.customWait(1000);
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

    public void clickProductNameLink(int rowIndex) {
        try {
            List<WebElement> links = driver.findElements(PRODUCT_NAME_LINK);
            if (rowIndex < links.size()) { clickElement(links.get(rowIndex)); waitHelper.waitForPageLoad(); }
        } catch (Exception ignored) {}
    }

    public void clickProductImageLink(int rowIndex) {
        try {
            List<WebElement> rows = driver.findElements(CART_ROWS);
            if (rowIndex < rows.size()) {
                clickElement(rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(1) a")));
                waitHelper.waitForPageLoad();
            }
        } catch (Exception ignored) {}
    }

    // ------------------------------------------------------------------
    // Shipping estimate
    // ------------------------------------------------------------------
    public void expandShippingEstimate() {
        try {
            List<WebElement> toggles = driver.findElements(SHIPPING_TOGGLE);
            if (!toggles.isEmpty() && toggles.get(0).isDisplayed()) {
                List<WebElement> fields = driver.findElements(SHIPPING_COUNTRY);
                boolean expanded = !fields.isEmpty() && fields.get(0).isDisplayed();
                if (!expanded) {
                    clickElement(toggles.get(0));
                    waitHelper.customWait(600);
                }
            }
        } catch (Exception e) { /* panel already open */ }
    }

    public void estimateShipping(String country, String zone, String postcode) {
        expandShippingEstimate();
        try {
            if (country != null && !country.isEmpty()) {
                new Select(driver.findElement(SHIPPING_COUNTRY)).selectByVisibleText(country);
                waitHelper.customWait(600);   // zone list is populated asynchronously via AJAX
            }
            if (zone != null && !zone.isEmpty()) {
                new Select(driver.findElement(SHIPPING_ZONE)).selectByVisibleText(zone);
            }
            if (postcode != null) driver.findElement(SHIPPING_POSTCODE).sendKeys(postcode);
            clickElement(driver.findElement(GET_QUOTES));
            waitHelper.customWait(1000);
        } catch (Exception e) {
            System.out.println("⚠ Shipping estimate failed: " + e.getMessage());
        }
    }

    public boolean isShippingQuoteVisible() {
        try {
            return !driver.findElements(By.cssSelector(
                    "input[name='shipping_method'], #modal-shipping input[type='radio']")).isEmpty();
        } catch (Exception e) { return false; }
    }

    public String getShippingValidationError() {
        try {
            List<WebElement> errs = driver.findElements(SHIPPING_VALIDATION_ERROR);
            return errs.isEmpty() ? "" : errs.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Header cart
    // ------------------------------------------------------------------
    public String getHeaderCartText() {
        try { return driver.findElement(HEADER_CART_BUTTON).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    // ------------------------------------------------------------------
    // Checkout entry
    // ------------------------------------------------------------------
    public void clickCheckout() {
        try {
            clickElement(driver.findElement(By.cssSelector(
                    "#content a.btn-primary[href*='checkout/checkout'], a[href*='checkout/checkout']")));
            waitHelper.waitForPageLoad();
        } catch (Exception e) {
            System.out.println("⚠ Checkout click failed: " + e.getMessage());
        }
    }

    public boolean isOnCheckoutPage() { return driver.getCurrentUrl().contains("checkout/checkout"); }
    public boolean isRedirectedToCart() { return driver.getCurrentUrl().contains("checkout/cart"); }
}