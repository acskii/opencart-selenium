package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.EnvironmentConfig;

import java.util.List;

public class StorePage extends BasePage {

    private static final By FEATURED_PRODUCTS =
            By.cssSelector("#content .product-thumb");
    private static final By CART_LINK =
            By.cssSelector("#header-cart a, #cart button");
    private static final By SUCCESS_ALERT =
            By.cssSelector("#alert .alert-success");

    public StorePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToHome() {
        navigateTo(EnvironmentConfig.getBaseUrl());
    }

    public void navigateToCart() {
        navigateTo(EnvironmentConfig.route("checkout/cart"));
    }

    public void navigateToCheckout() {
        navigateTo(EnvironmentConfig.route("checkout/checkout"));
    }

    public void navigateToContact() {
        navigateTo(EnvironmentConfig.route("information/contact"));
    }

    public void navigateToCategory(String categoryName) {
        navigateTo(EnvironmentConfig.route("product/category&path=20"));
        try {
            waitHelper.waitForUrlContains("product/category");
        } catch (Exception ignored) {}
    }

    public boolean isHomePageLoaded() {
        return driver.findElements(By.cssSelector("#content")).size() > 0
                && driver.findElements(By.cssSelector("#logo")).size() > 0;
    }

    public int getFeaturedProductCount() {
        return driver.findElements(FEATURED_PRODUCTS).size();
    }

    public boolean openFirstFeaturedProduct() {
        List<WebElement> links = driver.findElements(
                By.cssSelector("#content .product-thumb h4 a"));
        if (links.isEmpty()) return false;
        clickElement(links.get(0));
        waitHelper.waitForPageLoad();
        return driver.getCurrentUrl().contains("product_id=");
    }

    public boolean addFirstOptionToCart() {
        List<WebElement> buttons = driver.findElements(By.id("button-cart"));
        if (buttons.isEmpty()) return false;
        clickElement(buttons.get(0));
        waitHelper.customWait(700);
        return isCartSuccessDisplayed();
    }

    public boolean isCartSuccessDisplayed() {
        List<WebElement> alerts = driver.findElements(SUCCESS_ALERT);
        for (WebElement alert : alerts) {
            if (alert.isDisplayed()) return true;
        }
        return false;
    }

    public String getCartText() {
        try {
            WebElement cart = driver.findElement(CART_LINK);
            return cart.getText();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean clickWishlistFromProduct() {
        List<WebElement> buttons = driver.findElements(By.cssSelector(
                "#button-wishlist, button[formaction*='wishlist.add'], "
                + "button[data-original-title*='Wish'], button[title*='Wish'], a[href*='wishlist']"));
        if (buttons.isEmpty()) return false;
        clickElement(buttons.get(0));
        waitHelper.customWait(700);
        return true;
    }

    public boolean clickCompareFromProduct() {
        List<WebElement> buttons = driver.findElements(By.cssSelector(
                "#button-compare, button[formaction*='compare.add'], "
                + "button[data-original-title*='Compare'], button[title*='Compare'], a[href*='compare']"));
        if (buttons.isEmpty()) return false;
        clickElement(buttons.get(0));
        waitHelper.customWait(700);
        return true;
    }

    public boolean switchCurrency(String code) {
        try {
            List<WebElement> currencyButtons = driver.findElements(
                    By.cssSelector("#form-currency [data-bs-toggle='dropdown']"));
            if (!currencyButtons.isEmpty()) {
                clickElement(currencyButtons.get(0));
                waitHelper.customWait(300);
            }
            List<WebElement> options = driver.findElements(
                    By.cssSelector("#form-currency [data-code]"));
            for (WebElement option : options) {
                if (code.equalsIgnoreCase(option.getAttribute("data-code"))) {
                    clickElement(option);
                    waitHelper.waitForPageLoad();
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isContactFormVisible() {
        return !driver.findElements(By.id("input-name")).isEmpty()
                && !driver.findElements(By.id("input-email")).isEmpty()
                && !driver.findElements(By.id("input-enquiry")).isEmpty();
    }

    public String getPageSourceText() {
        return driver.getPageSource();
    }
}
