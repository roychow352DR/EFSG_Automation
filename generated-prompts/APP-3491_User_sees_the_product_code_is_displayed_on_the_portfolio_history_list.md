# APP-3491 — Product code on the portfolio history list

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Portfolio History list

## Feature File

`src/test/java/Features/NativeApp/trade/APP-3491.feature`

## Scenario Title

User sees the product code is displayed on the portfolio history list

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @AppTest @Test @EGM`

Effective entity tags: `@EBL_MT5`, `@EIEHK`, and `@EGM`. `@XPro` is an unresolved declaration with no Android package mapping. The scenario has `@Test`. The scoped command still selects it with `@Test`.

## Environment

- product=app
- env=bauuat
- platform=ANDROID
- EBL_MT5 symbol=XAUUSD
- EIEHK symbol=XAUUSD
- EGM symbol=XAGUSD

Use the entity credentials already loaded by `the user logs in on the App login page`. Do not copy passwords into this prompt or other generated artifacts.

## Test Steps

1. Given the user launch the app
2. And the user logs in on the App login page
3. And the user taps button "Markets" on the app footer
4. And the user creates a "BUY" position on the instrument details page
5. When the user taps "close" cta button on the app trade view
6. And the user taps button "Close Position" on the instrument details page
7. And the user taps button "Close Position" on the confirmation pop up
8. And the user taps back button on the app trade view
9. And the user taps button "Portfolio" on the app footer
10. And the user selects tab "History" on the portfolio page
11. Then the user sees transaction record item "Product Code" on the portfolio history list

## Expected Assertions

The scenario closes the position before History. Product Code is checked on the latest matching history record for this product and captured volume.

- EBL_MT5: latest Open and Close rows for the captured volume must both show the traded product code.
- EIEHK: latest card with Open and Close for the captured volume must show the traded product code.
- EGM: History is one card per deal. After close, the latest fully readable matching card must be Close, and its product code must equal the traded symbol. The card must also show same-line Buy or Sell, same-line today's timestamp, and the lot value under Lots. The Close timestamp must not be earlier than captured `closeConfirmationTime`. A leftover Close card from an earlier trade must not pass. If `closeConfirmationTime` is missing, or the latest card is incomplete, the assertion fails and keeps waiting. A same-symbol card above the list top is treated as not fully readable. The matching Open card may sit under the footer and is not required for this Product Code check.

## Device evidence

Android run from the failed EGM case:

- Entity `EGM`, symbol `XAGUSD`, platform Android.
- Prior steps passed: launch, login, Markets, create BUY, close position, Portfolio, History tab.
- Failed assertion: `Product Code was not shown on the portfolio history record for XAGUSD. Latest portfolio history Open/Close rows were not visible for volume 0.50`.
- History showed Silver / XAGUSD / Close / Sell / `2026-12-28 15:44:41` / Lots `0.50` partly covered by the center footer button, with Open `41.656` and Close `41.611`.
- Root cause from source inspection: `latestHistoryShowsProductCode()` branched only EIEHK versus EBL. EGM fell through to `latestEblRowsShowCode()`, which expects Open and Close rows with volume to the right of the action.

## Entity coverage

### EBL_MT5

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`, artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Product Code")` through `latestEblRowsShowCode`.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the EBL history row geometry. No new device inspection in this change.
- Runtime result: not run.

### EIEHK

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.efsg.eiehktrading.android`, artifact `com.efsg.eietrading.android_0.0.220-20261012.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Product Code")` through `latestEiehkCardShowsCode`.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the EIEHK history card geometry. No new device inspection in this change.
- Runtime result: not run.

### EGM

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`, artifact `src/main/resources/egm.apk.zip`. Installed build was not re-verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Product Code")` through `latestEgmCardShowsCode`. The matcher reuses EGM History card grouping: product code, Open/Close, same-line Buy/Sell, same-line today timestamp, and lot value under Lots. Because this scenario has already closed, Product Code requires the latest fully readable matching card to be Close and to show the traded product code. The Close timestamp must belong to this trade: it must not be earlier than `closeConfirmationTime` captured in `captureCloseConfirmationPrice()`. A leftover Close card from an earlier trade cannot pass. A same-symbol card above the list top is treated as not fully readable. If the lot value is covered by the footer, the Product Code wait reuses bounded `scrollPortfolioListUp()` and re-reads after the scroll.
- Status: implemented for Android. iOS is not implemented.
- Evidence: failed EGM Android run named above, plus source inspection of the existing EGM History card matcher. No new device inspection in this change.
- Runtime result: previous EGM run failed. This change is not run.

### Unresolved

- `@XPro` has no supported Android package mapping.

## Scoped commands

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3491.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EIEHK -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3491.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAGUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3491.feature \
  -Dcucumber.filter.tags="@Test"
```
