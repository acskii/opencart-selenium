# Test Execution Report — OpenCart Shopping Cart

- **Date:** 10/12/2026 00:03:54 – 00:05:01
- **Browser:** Chrome
- **Base URL:** `http://localhost/opencart-4.1.0.4/upload/`
- **Source Log:** `src\main\resources\logs\TestLog_20261210_000354.txt`

## Automation Test Results

| Test Case | Test Input / Target | Expected Behavior | Automation Result | Details / Notes |
|:---|:---|:---|:---:|:---|
| **TC_025** | Add first featured product (`MacBook`) & inspect cart table | All 5 cart item columns (Image, Name/Model, Qty, Unit Price, Total) display accurately | **PASS** | Verified all 5 columns: Image (`present`), Name (`MacBook`), Model (`Product 16`), Qty (`1`), Unit (`$602.00`), Total (`$602.00`). |
| **TC_026** | Add two distinct featured products to cart | Cart displays 2 separate rows with distinct product names | **PASS** | Added 2 different featured products (out of 4 found). Cart row count = `2`; distinct names = `2`. |
| **TC_027 / TC_028** | Click product **Name** link and product **Image** link in cart | Both links redirect to the respective product detail page | **PASS** | Both Name and Image clicks navigated to `...route=product/product&language=en-gb&product_id=43`. |
| **TC_029** | Update item quantity from `1` to `3` | Quantity updates to `3`; line total and order total recalculate accurately | **PASS** | Qty updated to `3`. Line total updated from `$602.00` to `$1,806.00`; Order Total = `$1,802.00`. |
| **TC_030** | Update item quantity to `0` | Validation error shown or item handled according to specification | **FAIL**| Item was silently removed (`count: 1 → 0`, `removed=true`), and no validation alert was displayed (`errorShown=false`, `alert=''`). |
| **TC_031** | Remove the last remaining item from the cart | Empty cart state displayed with empty message and visible Continue button | **PASS** | `isCartEmpty()=true`; message displayed `'Your shopping cart is empty!'`; Continue button visible (`true`). |
| **TC_032** | Add 2 products and remove 1 of them | Cart count decreases from `2` to `1`; cart is not empty | **PASS** | Count updated `2 → 1`; `isCartEmpty()=false` as expected. |
| **TC_033 / TC_034** | Update item quantity (`1` → `2`) and verify price breakdown | Sub-Total, Eco Tax, VAT, and Total recalculate accurately | **PASS** | Sub-Total updated `$500.00` → `$1,000.00`. Eco Tax = `$2.00`, VAT = `$200.00`, Total = `$1,202.00`. |
| **TC_035 / TC_036** | Add item and subsequently clear/remove from cart; inspect header widget | Header cart summary updates dynamically in real time | **PASS** | Header updated from `'1 item(s) - $602.00'` before removal to `'0 item(s) - $0.00'` after removal. |
| **TC_040 / TC_041** | Submit an invalid coupon code in the cart | Appropriate error/warning alert displayed for invalid coupon | **FAIL** | Invalid coupon submission returned an empty response (`Invalid-coupon response: ''`) and did not log a `PASSED` status. |
| **TC_044 / TC_045** | Click **Continue Shopping** button while cart has `1` item | Redirects to home page while preserving existing cart items | **PASS** | Redirected to `...route=common/home&language=en-gb`; cart count remained `1 → 1`. |
| **TC_046** | Proceed to checkout as a guest with `1` item| Expected guest checkout restriction/prompt per manual spec | **FAIL** | Allowed direct entry to `...route=checkout/checkout&language=en-gb` (`onCheckout=true`), matching known manual defect. |
| **TC_047** | Attempt to navigate to checkout while cart is empty | Checkout blocked; user redirected back to cart with empty message | **PASS** | Redirected to `...route=checkout/cart&language=en-gb` (`redirected=true`, `emptyMsg=true`). |
| **TC_048** | Add `1` item to cart and navigate to a footer page (`Contact Us`) | Cart state and item count persist across site navigation | **PASS** | Navigated to `...route=information/contact`; cart count remained `1 → 1`. |

## Summary

- **Total automated test blocks executed:** 19  test cases
- **Passed:** 15 test cases
- **Failed:** 4 test cases