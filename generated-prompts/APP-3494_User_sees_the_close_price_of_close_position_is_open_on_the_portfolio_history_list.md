# APP-3494 — Close price on the portfolio history list

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Portfolio History list

## Feature File

`src/test/java/Features/NativeApp/trade/APP-3494.feature`

## Scenario Title

User sees the close position price is displayed on the portfolio history list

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
11. Then the user sees transaction record item "Close Price" on the portfolio history list

## Expected Assertions

`historyTransactionItemDisplayed("Close Price")` waits for the latest Close record for the traded symbol and captured volume. Before the Close Position confirmation is tapped, `captureCloseConfirmationPrice()` stores the overlay close fill in `AppInstrumentDetailsPage.closeExecutedPrice` and stamps `closeConfirmationTime`. Prices are compared as numbers after commas are removed. A missing expected price, a missing displayed price, or unequal numbers fails. Two nulls are not a success.

- EBL_MT5: latest Close row for the captured volume. The close row direction is the opposite of the opened BUY. The displayed Price is compared with `closeExecutedPrice`.
- EIEHK: latest card with Open and Close. The price on the `Close:` line is compared with `closeExecutedPrice`. Direction stays BUY.
- EGM: this scenario has already closed, so Close Price is read from the latest fully readable Close card. The Close fill is the plain decimal under the Lots-line Close header, not the Close action chip. That fill is compared with captured `closeExecutedPrice`. The Close timestamp must not be earlier than `closeConfirmationTime`. A leftover Close card from an earlier trade must not pass. If `closeConfirmationTime` or `closeExecutedPrice` is missing, or the Close fill is clipped or unreadable, the assertion fails and keeps waiting. The matching Open card may sit under the footer.

Open Price uses the same EGM card reader when a scenario asks for `"Open Price"`. If the position has not been closed, Open Price is read from the latest Open card and compared with captured `executedPrice`, and the Open timestamp must not be earlier than `openConfirmationTime`. If the position has been closed, Open Price is read from the latest Close card under the Lots-line Open header and compared with captured `executedPrice`, and the Close timestamp must not be earlier than `closeConfirmationTime`.

## Device evidence

Android run from the failed EGM case:

- Entity `EGM`, symbol `XAGUSD`, platform Android.
- Prior steps passed: launch, login, Markets, create BUY, close position, Portfolio, History tab.
- Failed assertion: `Close Price was not shown on the portfolio history record for XAGUSD. Latest history Close record for XAGUSD volume 0.50 direction SELL was not visible; expected price '41.633', displayed price was not read`.
- History showed Silver / XAGUSD / Close / Sell / `2026-12-28 15:57:49` / Lots partly covered by the center footer button, with Open `41.682` and Close `41.633`.
- Close confirmation showed Open `41.682` and Current `41.634` in one frame. The captured expected close price in the assertion was `41.633`.
- Root cause from source inspection: `latestHistoryShowsPrice()` branched only EIEHK versus EBL. EGM fell through to `latestEblHistoryPrice()`, which expects a Close row with volume and Price on the EBL geometry.

## Entity coverage

### EBL_MT5

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`, artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Close Price")` reads the plain decimal on the `Price` line of the latest Close row. A signed P/L value is ignored. The close row direction is the opposite of the opened BUY.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the EBL history row geometry. No new device inspection in this change.
- Runtime result: not run.

### EIEHK

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.efsg.eiehktrading.android`, artifact `com.efsg.eietrading.android_0.0.220-20261012.apk.zip`. Installed build was not verified in this change.
- UI path: the price on the `Close:` line of the latest matching card, between the label and the timestamp. Direction stays BUY.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the EIEHK history card geometry. No new device inspection in this change.
- Runtime result: not run.

### EGM

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`, artifact `src/main/resources/egm.apk.zip`. Installed build was not re-verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Close Price")` through `latestEgmHistoryPrice`. The matcher reuses EGM History card grouping and reads the Close fill under the Lots-line Close header. Because this scenario has already closed, Close Price requires the latest fully readable matching card to be Close, to show a readable Close fill equal to captured `closeExecutedPrice`, and to have a timestamp that is not earlier than `closeConfirmationTime`. The same helper reads Open Price from the Lots-line Open header: from the latest Open card before close, or from the latest Close card after close. If the fill is covered by the footer, the wait reuses bounded `scrollPortfolioListUp()` and re-reads after the scroll.
- Status: implemented for Android. iOS is not implemented.
- Evidence: failed EGM Android run named above, plus source inspection of the existing EGM History fill-price reader. No new device inspection in this change.
- Runtime result: previous EGM run failed. This change is not run.

### Unresolved

- `@XPro` has no supported Android package mapping.

## Scoped commands

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3494.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EIEHK -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3494.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAGUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3494.feature \
  -Dcucumber.filter.tags="@Test"
```
