# APP-3492 — Open-position direction on the portfolio history list

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Portfolio History list

## Feature File

`src/test/java/Features/NativeApp/trade/APP-3492.feature`

## Scenario Title

User sees the direction of open position on the portfolio history list

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @XPro @AppTest @Test @EGM`

Effective entity tags: `@EBL_MT5` and `@EGM`. `@XPro` is an unresolved declaration with no Android package mapping. The scenario has `@Test`. The scoped command still selects it with `@Test`.

## Environment

- product=app
- env=bauuat
- platform=ANDROID
- EBL_MT5 symbol=XAUUSD
- EGM symbol=XAGUSD

Use the entity credentials already loaded by `the user logs in on the App login page`. Do not copy passwords into this prompt or other generated artifacts.

## Test Steps

1. Given the user launch the app
2. And the user logs in on the App login page
3. And the user taps button "Markets" on the app footer
4. And the user creates a "BUY" position on the instrument details page
5. When the user taps back button on the app trade view
6. And the user taps button "Portfolio" on the app footer
7. And the user selects tab "History" on the portfolio page
8. Then the user sees transaction record item "Direction" on the portfolio history list and closes the open position

## Expected Assertions

Direction is checked on the latest matching history record for this product code and captured volume. When that latest record is Open, the expected direction is the order direction, BUY. Direction compare ignores case, so `Buy` matches `BUY`. After that check passes, the step selects the Open Positions tab and closes the open position through the existing portfolio close path.

- EBL_MT5: latest Open row, unless a Close row is at or after that Open timestamp.
- EGM: this scenario has not closed the position, so `closeConfirmationTime` is blank and Direction is an open-position check. The latest fully readable matching card must be Open, and direction must match the order direction. That Open card must show a readable Open fill under the Lots-line Open header. History fill is not required to equal captured confirmation `Target`, because that Target can tick after `getExecutedPrice()`. The Open card timestamp must not be earlier than captured `openConfirmationTime`. A leftover Open or Close card from an earlier trade must not pass. If `openConfirmationTime` is missing, or the Open fill is clipped or unreadable, the assertion fails and keeps waiting. A leftover Close card as the latest readable card fails and keeps waiting. The Open card must show the product code, Open, same-line Buy or Sell, same-line today's timestamp, and the lot value under Lots. A missing product code, direction, volume, date, or fill price is a failed assertion. A same-symbol card above the list top is treated as not fully readable. After a BUY open, Direction is Open + Buy.

## Device evidence

Android run from the failed EGM case:

- Entity `EGM`, symbol `XAGUSD`, platform Android.
- Prior steps passed: launch, login, Markets, create BUY, Portfolio, History tab.
- Failed assertion: `Direction was not shown on the portfolio history record for XAGUSD. Latest portfolio history Open row was not visible for XAGUSD`.
- History cards showed Silver / XAGUSD / Open / Buy / timestamp on the same line / Lots with the volume underneath, partly covered by the center footer button.
- Root cause from source inspection: `latestHistoryShowsDirection()` branched only EIEHK versus EBL. EGM fell through to `eblSymbolFact()`, which expects volume to the right of Open and the timestamp below Open.

## Entity coverage

### EBL_MT5

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`, artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Direction")` on the latest Open row, then `selectTab("Open Positions")` and `AppTradeView.closePosition()`.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the EBL history row geometry. No new device inspection in this change.
- Runtime result: not run.

### EGM

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`, artifact `src/main/resources/egm.apk.zip`. Installed build was not re-verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemDisplayed("Direction")` through `latestEgmDirection`. The matcher reuses EGM History card grouping: product code, Open/Close, same-line Buy/Sell, same-line today timestamp, and lot value under Lots. Because this scenario has not closed yet, Direction requires the latest fully readable matching card to be Open, to show the order direction, and to show a readable Open fill under the Lots-line Open header. The action chip Open is not the fill price. The Open timestamp must belong to this trade: it must not be earlier than `openConfirmationTime` captured in `getExecutedPrice()`. History fill is not compared to the captured confirmation Target. A leftover Close card or a leftover Open card from an earlier trade cannot pass. A same-symbol card above the list top is treated as not fully readable. If the lot value or fill price is covered by the footer, the Direction wait reuses bounded `scrollPortfolioListUp()` and re-reads after the scroll. After a successful Direction check, the existing step still selects Open Positions and closes the open position.
- Status: implemented for Android. iOS is not implemented.
- Evidence: later EGM Android rerun found the Open Buy card for XAGUSD at `2026-12-28 14:36:57` with Open fill `42.031`, while captured confirmation Target was `42.023`. Confirmation frames showed Target ticking (`42.033`, then `42.031`). Source inspection of the existing EGM History card matcher. No new device inspection in this change.
- Runtime result: previous EGM rerun failed on fill-price equality. This change is not run.

### Unresolved

- `@XPro` has no supported Android package mapping.

## Scoped commands

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3492.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAGUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3492.feature \
  -Dcucumber.filter.tags="@Test"
```
