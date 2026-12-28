# APP-3502 — Open action on the portfolio history list

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Portfolio History list

## Feature File

`src/test/java/Features/NativeApp/trade/APP-3502.feature`

## Scenario Title

User sees the action of open position is open on the portfolio history list

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @AppTest @Test @EGM`

Effective entity tags: `@EBL_MT5` and `@EGM`. This scenario has `@Test`. The scoped command selects it with `@Test`.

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
8. Then the user sees transaction record item "Action" is "Open" on the portfolio history list

## Expected Assertions

The scenario does not close the position, so the position remains open. The latest history record for this product code and captured volume must have action Open. A later or earlier Close card does not satisfy this check when the latest matching card is Open. A Close card is not an Open record.

- EBL_MT5: the latest history row for this product code and captured volume must be Open.
- EGM: the latest History card by today's timestamp must show action Open. That Open card must show a readable Open fill under the Lots-line Open header. History fill is not required to equal captured confirmation `Target`, because that Target can tick after `getExecutedPrice()`. The Open card timestamp must not be earlier than captured `openConfirmationTime`. A leftover Open card from an earlier trade must not pass. If `openConfirmationTime` is missing, or the Open fill is clipped or unreadable, the assertion fails and keeps waiting. The card must also show the product code, same-line Buy or Sell, same-line today's timestamp, and the lot value under Lots. A missing product code, direction, volume, date, or fill price is a failed assertion.

## Device evidence

Android run from the failed EGM case:

- Entity `EGM`, symbol `XAGUSD`, platform Android.
- Prior steps passed: launch, login, Markets, create BUY, Portfolio, History tab.
- Failed assertion: `Action was not 'Open' on the portfolio history record for XAGUSD`.
- History cards showed Silver / XAGUSD / Open / Buy / timestamp on the same line / Lots with the volume underneath, partly covered by the center footer button.
- Root cause from source inspection: `latestHistoryActionIs()` branched only EIEHK versus EBL. EGM fell through to `eblSymbolFact()`, which expects volume to the right of Open and the timestamp below Open.

## Entity coverage

### EBL_MT5

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`, artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemEquals("Action", "Open")`.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection. No new device inspection in this change.
- Runtime result: not run.

### EGM

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`, artifact `src/main/resources/egm.apk.zip`. Installed build was not re-verified in this change.
- UI path: `AppPortfolioPage.historyTransactionItemEquals("Action", "Open")` through `latestEgmAction`. The matcher reuses EGM History card grouping: product code, Open/Close, same-line Buy/Sell, same-line today timestamp, and lot value under Lots. The latest matching card is chosen by timestamp, so an earlier Close card cannot satisfy the Open check. The Open card must show a readable Open fill under the Lots-line Open header. The action chip Open is not the fill price. The Open timestamp must belong to this trade: it must not be earlier than `openConfirmationTime` captured in `getExecutedPrice()`. History fill is not compared to the captured confirmation Target. If the lot value or fill price is covered by the footer, the Action wait reuses bounded `scrollPortfolioListUp()` and re-reads after the scroll. The scenario leaves the position open.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the shared EGM Direction/Action matcher used by APP-3492. The same Open fill equality check can fail APP-3502 when confirmation Target ticks. No new device inspection in this change.
- Runtime result: later EGM rerun of APP-3502 passed. This change is not run.

## Scoped commands

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3502.feature \
  -Dcucumber.filter.tags="@Test"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAGUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3502.feature \
  -Dcucumber.filter.tags="@Test"
```
