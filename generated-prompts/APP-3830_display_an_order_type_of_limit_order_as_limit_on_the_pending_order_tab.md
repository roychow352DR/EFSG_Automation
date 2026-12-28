# APP-3830 — Limit order type on the portfolio pending order tab

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Portfolio Pending Orders tab

## Feature File

`src/test/java/Features/NativeApp/trade/APP-3830.feature`

## Scenario Title

Display an order type of buy limit order as limit on the portfolio pending order tab

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @AppTest @Test @EGM`

Effective entity tags: `@EBL_MT5` and `@EGM`. iOS is out of scope.

## Environment

- product=app
- env=bauuat
- platform=ANDROID
- EBL_MT5 symbol=XAUUSD
- EGM symbol=XAGUSD

Login uses the existing `the user logs in on the App login page` step. Do not copy credentials into this prompt or other generated artifacts.

## Test Steps

1. Given the user launch the app
2. And the user logs in on the App login page
3. And the user taps button "Markets" on the app footer
4. When the user places a pending order with direction "BUY" and order type "Buy Limit" on the instrument details page
5. And the user taps back button on the app trade view
6. And the user taps button "Portfolio" on the app footer
7. And the user selects tab "Pending Orders" on the portfolio page
8. Then the user sees order type "Limit" of pending order is displayed on the pending order tab of portfolio page

## Expected Assertions

`AppPortfolioPage.createdPendingOrderTypeDisplayed("Limit")` finds the created pending card on the portfolio Pending Orders tab. The expected type, symbol, direction, and price must be present before a match. A missing or blank value fails. `Limit` must be the card's own text. `Buy Limit` does not satisfy it. The price comparison ignores thousands separators and trailing-zero differences.

- EBL_MT5: the card must show `Limit`, `AppTradeView.selectedDirection`, `AppMarketsPage.tradeSymbol`, and `AppInstrumentDetailsPage.stopOrderPrice`.
- EGM: the card is identified by `AppMarketsPage.tradeSymbol`, the captured direction and today's timestamp on the same line as the order-type chip, the captured volume under `Lots`, and `AppInstrumentDetailsPage.stopOrderPrice` under `Target`. The timestamp must not be earlier than `openConfirmationTime`. A missing volume or confirmation time fails. Every field must be fully readable between the list top and the center footer button. The observed order-type chip on that card must equal `Limit`.

After the assertion passes, `cancelCreatedPendingOrder` cancels that same card. This scenario does not open a filter. A blank stored filter means the list is unfiltered. A stored filter that is neither `All` nor the traded symbol still fails before a tap.

## Entity coverage

### EBL_MT5

- Target: env `bauuat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`, artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`.
- Device evidence: emulator-5554, density 480, display 1280x2856, package in the foreground. Portfolio Pending Orders tab text is `Pending\nOrders`. One card showed `Gold`, `XAUUSD`, type `Limit` at about `[581,1530][877,1581]`, `BUY`, volume `0.50`, price `3966.55`, and timestamp `2026-10-26 10:10:39`. The type node is `android.widget.TextView` with no resource-id. The close icon is the leftmost icon on the right of the card.
- UI path: `AppPortfolioPage.createdPendingOrderTypeDisplayed` through `topmostCreatedPendingOrder`, and `cancelCreatedPendingOrder` through `leftmostCancelIcon`.
- Status: implemented for Android.
- Runtime result: not run.

### EGM

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`, artifact `src/main/resources/egm.apk.zip`.
- Evidence: failed EGM Android recording on emulator-5554. The card showed `XAGUSD`, `Buy`, `Limit`, `2026-12-28 17:36:52`, Lots `0.50`, Target `16.741`. The `Lots` and `Target` values were partly covered by the footer, and the `Cancel` button was below the visible area. The assertion passed. Cleanup then failed in `cancelCreatedPendingOrder` with `Created pending order row was not visible` after a single re-read of the card.
- UI path: `createdPendingOrderTypeDisplayed` through `waitForEgmCreatedPendingOrderType`. It reads one page-source snapshot and reuses the EGM History scrolling approach, with at most four scrolls in a 25-second wait. `cancelCreatedPendingOrder` delegates to `cancelEgmCreatedPendingOrder`, which locates the same card and taps its labeled `Cancel` button.
- Status: implemented for Android.
- Limitation: `openConfirmationTime` is captured only when the order confirmation overlay is shown. The existing EGM cancel confirmation check was left unchanged.
- Runtime result: previous EGM run failed. This change is not run.

## Scoped commands

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3830.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAGUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3830.feature \
  -Dcucumber.filter.tags="@Test"
```
