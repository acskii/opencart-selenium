package utils;

public final class TestData {
    public static final String PRODUCT_IPHONE   = "iPhone";
    public static final String PRODUCT_MACBOOK  = "MacBook Air";
    public static final String PRODUCT_SAMSUNG  = "Samsung Galaxy Tab";
    public static final String CATEGORY_PHONES  = "Phones & PDAs";
    public static final String CATEGORY_LAPTOPS = "Laptops & Notebooks";
    public static final String COUPON_INVALID   = "INVALID123";
    public static final String GIFT_INVALID     = "INVALID-GC";
    public static final String SHIPPING_COUNTRY = "United Kingdom";
    public static final String SHIPPING_ZONE    = "Greater London";
    public static final String SHIPPING_POSTCODE= "SW1A 1AA";

    public static String randomEmail() {
        return "qa_" + System.currentTimeMillis() + "@example.com";
    }

    private TestData() {}
}