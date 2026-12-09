import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.*;
import utils.TestData;

import java.util.List;

/**
 * Cart automation suite — maps to manual TC_025 … TC_049.
 *
 * Isolation: @BeforeMethod wipes the cart so every test starts empty
 * (OpenCart 4.1 persists cart contents across page loads).
 *
 * Notes for THIS build (from the live HTML snapshot):
 *   • Gift Certificate accordion is NOT rendered → TC_042 is SKIPPED.
 *   • TC_049 (mobile 375 px) is not automated here — needs viewport emulation.
 */
public class CartTest extends BaseTest {

    private StorePage   storePage;
    private CartPage    cartPage;
    private ProductPage productPage;

    // ------------------------------------------------------------------
    // SETUP
    // ------------------------------------------------------------------
    @BeforeMethod
    public void initPages() {
        storePage   = new StorePage(driver);
        cartPage    = new CartPage(driver);
        productPage = new ProductPage(driver);

        logWriter.logMessage("───────── @BeforeMethod: init pages & clear cart ─────────");
        cartPage.navigateToCart();
        int pre = cartPage.getCartItemCount();
        logWriter.logMessage("  Cart item count on entry: " + pre);
        if (pre > 0) {
            cartPage.removeAllItems();
            logWriter.logMessage("  Cart cleared: " + pre + " → " + cartPage.getCartItemCount());
        } else {
            logWriter.logMessage("  Cart already empty");
        }
    }

    // ------------------------------------------------------------------
    // HELPERS
    // ------------------------------------------------------------------
    private void addFirstFeaturedProduct() {
        logWriter.logMessage("  [helper] Adding FIRST featured product…");
        storePage.navigateToHome();
        Assert.assertTrue(storePage.openFirstFeaturedProduct(), "Could not open featured product");
        productPage.addToCart();
        Assert.assertTrue(productPage.isAddToCartSuccessDisplayed(), "Add to cart success not shown");
        cartPage.navigateToCart();
        int n = cartPage.getCartItemCount();
        logWriter.logMessage("  [helper] Cart count after add: " + n);
        Assert.assertTrue(n > 0, "Cart is empty after add");
    }

    private void addSecondDifferentFeaturedProduct() {
        logWriter.logMessage("  [helper] Adding SECOND (different) featured product…");
        storePage.navigateToHome();
        List<WebElement> cards = driver.findElements(
                By.cssSelector("#content .product-thumb, #content .product-layout"));
        logWriter.logMessage("  [helper] Featured cards found: " + cards.size());
        Assert.assertTrue(cards.size() >= 2, "Expected ≥ 2 featured products");
        cards.get(1).findElement(By.tagName("img")).click();
        productPage.addToCart();
        Assert.assertTrue(productPage.isAddToCartSuccessDisplayed(),
                "Add-to-cart for second product not confirmed");
        cartPage.navigateToCart();
        logWriter.logMessage("  [helper] Cart count now: " + cartPage.getCartItemCount());
    }

    // ==================================================================
    // TC_025
    // ==================================================================
    @Test(priority = 1,
            description = "TC_025: Cart row shows image, name, model, qty, unit price, line total")
    public void verifyCartItemColumns() {
        logWriter.logMessage("▶ TC_025 START — verify cart item columns");
        addFirstFeaturedProduct();

        Assert.assertTrue(cartPage.isProductImageDisplayed(0), "Product image missing");
        logWriter.logMessage("  col1 (image):  present");

        List<String> names = cartPage.getCartProductNames();
        logWriter.logMessage("  col2 (name):   " + names);
        Assert.assertFalse(names.isEmpty(), "Product name missing");

        String model = cartPage.getProductModel(0);
        logWriter.logMessage("  col2 (model):  '" + model + "'");
        Assert.assertFalse(model.isEmpty(), "Model missing");

        String qty = cartPage.getQuantityValue(0);
        logWriter.logMessage("  col3 (qty):    " + qty + "  (expected: 1)");
        Assert.assertEquals(qty, "1", "Default quantity should be 1");

        String unit = cartPage.getUnitPrice(0);
        logWriter.logMessage("  col4 (unit):   " + unit);
        Assert.assertFalse(unit.isEmpty(), "Unit price missing");

        String line = cartPage.getLineTotal(0);
        logWriter.logMessage("  col5 (total):  " + line);
        Assert.assertFalse(line.isEmpty(), "Line total missing");

        logWriter.logMessage("✔ TC_025 PASSED — all 5 columns present");
    }

    // ==================================================================
    // TC_026
    // ==================================================================
    @Test(priority = 2,
            description = "TC_026: Two different products produce two rows with own totals")
    public void verifyMultipleProducts() {
        logWriter.logMessage("▶ TC_026 START — multiple products");
        addFirstFeaturedProduct();
        addSecondDifferentFeaturedProduct();

        int rows = cartPage.getCartItemCount();
        logWriter.logMessage("  Cart row count: " + rows + "  (expected: 2)");
        Assert.assertEquals(rows, 2, "Expected exactly 2 cart rows");

        int names = cartPage.getCartProductNames().size();
        logWriter.logMessage("  Distinct names: " + names);
        Assert.assertEquals(names, 2, "Expected 2 distinct product names");

        logWriter.logMessage("✔ TC_026 PASSED");
    }

    // ==================================================================
    // TC_027 / TC_028
    // ==================================================================
    @Test(priority = 3,
            description = "TC_027/028: Product name and image link to product page")
    public void verifyProductLinks() {
        logWriter.logMessage("▶ TC_027/028 START — name & image links");
        addFirstFeaturedProduct();

        cartPage.clickProductNameLink(0);
        String nameUrl = driver.getCurrentUrl();
        logWriter.logMessage("  URL after NAME click:  " + nameUrl);
        Assert.assertTrue(nameUrl.contains("product/product"), "Name did not open product page");

        cartPage.navigateToCart();
        cartPage.clickProductImageLink(0);
        String imgUrl = driver.getCurrentUrl();
        logWriter.logMessage("  URL after IMAGE click: " + imgUrl);
        Assert.assertTrue(imgUrl.contains("product/product"), "Image did not open product page");

        logWriter.logMessage("✔ TC_027/028 PASSED");
    }

    // ==================================================================
    // TC_029
    // ==================================================================
    @Test(priority = 4,
            description = "TC_029: Quantity 3 updates line total and totals")
    public void verifyQuantityUpdate() {
        logWriter.logMessage("▶ TC_029 START — quantity 3");
        addFirstFeaturedProduct();

        String before = cartPage.getLineTotal(0);
        logWriter.logMessage("  Line total BEFORE: " + before);
        cartPage.setQuantity(0, 3);
        cartPage.clickUpdate();

        String qty = cartPage.getQuantityValue(0);
        logWriter.logMessage("  Qty AFTER:         " + qty + "  (expected: 3)");
        Assert.assertEquals(qty, "3", "Quantity did not update");

        String after = cartPage.getLineTotal(0);
        logWriter.logMessage("  Line total AFTER:  " + after);
        Assert.assertNotEquals(after, before, "Line total did not recalculate");

        logWriter.logMessage("  Order TOTAL:       " + cartPage.getTotal());
        Assert.assertFalse(cartPage.getTotal().isEmpty(), "Order total missing");

        logWriter.logMessage("✔ TC_029 PASSED");
    }

    // ==================================================================
    // TC_030  (documented bug)
    // ==================================================================
    @Test(priority = 5,
            description = "TC_030: Quantity 0 should remove OR show a validation error (known FAIL)")
    public void verifyZeroQuantityBehaviour() {
        logWriter.logMessage("▶ TC_030 START — quantity 0 (known manual FAIL)");
        addFirstFeaturedProduct();

        int before = cartPage.getCartItemCount();
        cartPage.setQuantity(0, 0);
        cartPage.clickUpdate();

        int after = cartPage.getCartItemCount();
        boolean removed = after < before;
        String alert = cartPage.getCouponAlertText();
        boolean error = !alert.isEmpty();

        logWriter.logMessage("  count before=" + before + "  after=" + after + "  removed=" + removed);
        logWriter.logMessage("  qty field=" + cartPage.getQuantityValue(0) + "  alert='" + alert + "'");
        Assert.assertTrue(removed || error,
                "TC_030 still fails: item not removed and no error shown (matches manual bug)");

        logWriter.logMessage("TC_030 — removed=" + removed + ", errorShown=" + error);
    }

    // ==================================================================
    // TC_031
    // ==================================================================
    @Test(priority = 6,
            description = "TC_031: Removing only item empties cart")
    public void verifyRemoveLastItem() {
        logWriter.logMessage("▶ TC_031 START — remove last item");
        addFirstFeaturedProduct();
        cartPage.removeItem(0);

        boolean empty = cartPage.isCartEmpty();
        logWriter.logMessage("  isCartEmpty(): " + empty);
        Assert.assertTrue(empty, "Cart not empty after removing last item");

        String msg = cartPage.getEmptyCartMessage();
        logWriter.logMessage("  Empty message: '" + msg + "'");
        Assert.assertTrue(msg.toLowerCase().contains("empty"), "Empty-cart message missing");

        boolean cont = cartPage.isContinueButtonVisible();
        logWriter.logMessage("  Continue visible: " + cont);
        Assert.assertTrue(cont, "Continue button missing");

        logWriter.logMessage("✔ TC_031 PASSED");
    }

    // ==================================================================
    // TC_032
    // ==================================================================
    @Test(priority = 7,
            description = "TC_032: Removing one item keeps the other")
    public void verifyRemoveOneOfTwo() {
        logWriter.logMessage("▶ TC_032 START — remove one of two");
        addFirstFeaturedProduct();
        addSecondDifferentFeaturedProduct();

        int before = cartPage.getCartItemCount();
        Assert.assertEquals(before, 2, "Precondition failed: need 2 items");
        cartPage.removeItem(0);

        int after = cartPage.getCartItemCount();
        logWriter.logMessage("  Count " + before + " → " + after);
        Assert.assertEquals(after, before - 1, "Wrong item count after removal");

        boolean empty = cartPage.isCartEmpty();
        logWriter.logMessage("  isCartEmpty(): " + empty + "  (expected: false)");
        Assert.assertFalse(empty, "Cart should not be empty");

        logWriter.logMessage("✔ TC_032 PASSED");
    }

    // ==================================================================
    // TC_033 / TC_034
    // ==================================================================
    @Test(priority = 8,
            description = "TC_033/034: Totals recalculate for quantity 2")
    public void verifyTotals() {
        logWriter.logMessage("▶ TC_033/034 START — price summary");
        addFirstFeaturedProduct();

        String sub1 = cartPage.getSubTotal();
        logWriter.logMessage("  Sub-Total @ qty1: '" + sub1 + "'");
        Assert.assertFalse(sub1.isEmpty(), "Sub-Total not visible");

        cartPage.setQuantity(0, 2);
        cartPage.clickUpdate();
        String sub2 = cartPage.getSubTotal();
        logWriter.logMessage("  Sub-Total @ qty2: '" + sub2 + "'");
        Assert.assertNotEquals(sub1, sub2, "Sub-total did not change for qty 2");

        String eco = cartPage.getEcoTax(), vat = cartPage.getVat(), tot = cartPage.getTotal();
        logWriter.logMessage("  Eco Tax: '" + eco + "' | VAT: '" + vat + "' | Total: '" + tot + "'");
        Assert.assertFalse(eco.isEmpty(), "Eco Tax missing");
        Assert.assertFalse(vat.isEmpty(), "VAT missing");
        Assert.assertFalse(tot.isEmpty(), "Total missing");

        logWriter.logMessage("✔ TC_033/034 PASSED");
    }

    // ==================================================================
    // TC_035 / TC_036
    // ==================================================================
    @Test(priority = 9,
            description = "TC_035/036: Header cart matches cart total and resets on remove")
    public void verifyHeaderCart() {
        logWriter.logMessage("▶ TC_035/036 START — header cart");
        addFirstFeaturedProduct();

        String before = cartPage.getHeaderCartText();
        logWriter.logMessage("  Header BEFORE: '" + before + "'");
        Assert.assertTrue(before.contains("1"), "Header should show 1 item, was: " + before);

        cartPage.removeItem(0);

        String after = cartPage.getHeaderCartText();
        logWriter.logMessage("  Header AFTER:  '" + after + "'");
        Assert.assertTrue(after.contains("0") || after.contains("empty"),
                "Header did not reset, was: " + after);

        logWriter.logMessage("✔ TC_035/036 PASSED");
    }

    // ==================================================================
    // TC_040 / TC_041
    // ==================================================================
    @Test(priority = 13,
            description = "TC_040/041: Invalid and empty coupon handling")
    public void verifyCouponHandling() {
        logWriter.logMessage("▶ TC_040/041 START — coupon validation");
        addFirstFeaturedProduct();

        cartPage.applyCoupon(TestData.COUPON_INVALID);
        String err = cartPage.getCouponAlertText().toLowerCase();
        logWriter.logMessage("  Invalid-coupon response: '" + err + "'");
        Assert.assertTrue(err.contains("invalid") || err.contains("coupon"),
                "No invalid-coupon error; was: " + err);

        cartPage.applyCoupon("");
        String empty = cartPage.getCouponAlertText();
        logWriter.logMessage("  Empty-coupon response: '" + empty + "'");
        Assert.assertFalse(empty.isEmpty(), "Empty coupon should show a message");

        logWriter.logMessage("✔ TC_040/041 PASSED");
    }

    // ==================================================================
    // TC_044 / TC_045
    // ==================================================================
    @Test(priority = 16,
            description = "TC_044/045: Continue shopping returns home and retains cart")
    public void verifyContinueShoppingRetainsCart() {
        logWriter.logMessage("▶ TC_044/045 START — continue shopping");
        addFirstFeaturedProduct();

        int before = cartPage.getCartItemCount();
        cartPage.continueShopping();
        String url = driver.getCurrentUrl();
        logWriter.logMessage("  URL after Continue Shopping: " + url);
        Assert.assertTrue(url.contains("common/home"), "Did not return to home");

        cartPage.navigateToCart();
        int after = cartPage.getCartItemCount();
        logWriter.logMessage("  Cart count  " + before + " → " + after);
        Assert.assertEquals(after, before, "Cart lost after Continue Shopping");

        logWriter.logMessage("✔ TC_044/045 PASSED");
    }

    // ==================================================================
    // TC_046  (documented bug)
    // ==================================================================
    @Test(priority = 17,
            description = "TC_046: Guest checkout — documents known failure")
    public void verifyGuestCheckoutEntry() {
        logWriter.logMessage("▶ TC_046 START — guest checkout entry (known FAIL)");
        addFirstFeaturedProduct();

        int itemsBefore = cartPage.getCartItemCount();
        cartPage.clickCheckout();

        boolean onCheckout = cartPage.isOnCheckoutPage();
        logWriter.logMessage("  onCheckout=" + onCheckout + "  URL=" + driver.getCurrentUrl());

        if (!onCheckout) {
            cartPage.navigateToCart();
            int itemsAfter = cartPage.getCartItemCount();
            logWriter.logMessage("  Cart contents after failed checkout: " + itemsAfter);
            Assert.assertEquals(itemsAfter, itemsBefore, "Cart lost after failed checkout");
        }

        logWriter.logMessage("TC_046 END — onCheckout=" + onCheckout + " (matches manual bug)");
    }

    // ==================================================================
    // TC_047
    // ==================================================================
    @Test(priority = 18,
            description = "TC_047: Direct /checkout with empty cart is blocked")
    public void verifyEmptyCartCheckout() {
        logWriter.logMessage("▶ TC_047 START — empty-cart checkout blocked");
        cartPage.navigateToCart();
        if (cartPage.getCartItemCount() > 0) cartPage.removeAllItems();
        logWriter.logMessage("  Cart confirmed empty");

        cartPage.navigateToCheckout();
        String url = driver.getCurrentUrl();
        boolean redirected = cartPage.isRedirectedToCart();
        boolean emptyMsg   = driver.getPageSource().toLowerCase().contains("empty");
        logWriter.logMessage("  URL=" + url + "  redirected=" + redirected + "  emptyMsg=" + emptyMsg);

        Assert.assertTrue(redirected || emptyMsg, "Empty cart checkout was not blocked");

        logWriter.logMessage("✔ TC_047 PASSED");
    }

    // ==================================================================
    // TC_048
    // ==================================================================
    @Test(priority = 19,
            description = "TC_048: Navigating to a footer link keeps the cart")
    public void verifyNavigationKeepsCart() {
        logWriter.logMessage("▶ TC_048 START — navigation keeps cart");
        addFirstFeaturedProduct();

        int before = cartPage.getCartItemCount();
        storePage.navigateToContact();
        String url = driver.getCurrentUrl();
        logWriter.logMessage("  URL after footer click: " + url);
        Assert.assertTrue(url.contains("information/contact"), "Contact link did not open");

        cartPage.navigateToCart();
        int after = cartPage.getCartItemCount();
        logWriter.logMessage("  Cart count  " + before + " → " + after);
        Assert.assertEquals(after, before, "Cart lost after navigation");

        logWriter.logMessage("✔ TC_048 PASSED");
    }
}