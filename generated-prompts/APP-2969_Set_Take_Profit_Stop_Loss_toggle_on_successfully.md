# APP-2969 — Take Profit and Stop Loss toggle on the modify order page

Turn on Take Profit and Stop Loss from the Modify Order page opened by the trade-view edit control. Follow AGENTS.md and AGENTS-APP.md.

## Module / Page

Native App trade — instrument details pending order, trade view edit, then Modify Order

## Feature File

`src/test/java/Features/NativeApp/trade/APP-2969.feature`

## Scenario Title

Take Profit & Stop Loss toggle on successfully on the modify order page

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @EGM @Test`

Effective entity tags: `@EBL_MT5`, `@EIEHK`, and `@EGM`. `@XPro` is an unresolved declaration with no Android package mapping. The tag is left in place. iOS is not implemented and is not claimed.

## Environment

- product=app
- env=bauuat
- platform=ANDROID
- symbol=XAUUSD

Run once for `entity=EBL_MT5`, once for `entity=EIEHK`, and once for `entity=EGM`. Use the credentials already recorded for the App login binding. Do not copy passwords into this prompt or other generated artifacts.

## Test Data

- Direction: BUY
- Order type: Buy Limit
- Symbol: XAUUSD, from `TradeSymbol.properties` unless `-Dsymbol` overrides it
- Lot size: `TradeRecord.LOT_SIZE` = 0.5
- The placed pending order does not include Take Profit or Stop Loss

## Test Steps

1. Given the user launch the app
2. And the user logs in on the App login page
3. And the user taps button "Markets" on the app footer
4. And the user places a pending order with direction "BUY" and order type "Buy Limit" on the instrument details page
5. When the user taps "edit" cta button on the app trade view
6. And the user switches on take profit and stop loss on the modify order page
7. Then the user sees that the Take Profit and Stop Loss toggles are turned "on" on the modify order page

## Expected Assertions

- The Modify Order header is visible before the switch is tapped.
- EBL_MT5 and EIEHK use the `android.widget.Switch` on the same row as the label that names both Take Profit or Target Profit and Stop Loss. `Set Target Profit` is also accepted. Price fields that contain `(` are not the switch row.
- Do not tap the first Switch on the page. Pending Order sits on a different row.
- Do not treat a Stop Loss field label as proof that the EBL_MT5 or EIEHK switch is on. Those entities read the switch `checked` attribute.
- EGM has no Switch on this row. Tap the right side of the `Take Profit & Stop Loss` content-desc row (87% of the window width, label center Y). The smallest on-screen combined label is the row.
- EGM is on only when a dedicated Stop Loss field is visible. The name is read from `text` or `content-desc`, contains `Stop Loss`, and does not also name Take Profit or Target Profit. The marker `(`, `≤`, `≥`, `<=`, or `>=` may be on that node or on another node in the same row. The assertion reads the field without scrolling. A stale hierarchy is retried and is not treated as off.
- Visibility uses UiAutomator `bounds` before `getLocation()`, because React Native often reports location `0,0`.
- A missing switch, a missing `checked` value, or a missing EGM Stop Loss field fails the step.
- After the assertion, the step taps back and cancels the pending order.

## Implementation Requirements

- Reuse `AppPOManager.getAppModifyOrderPage()`.
- Keep the step text on the modify order page. Do not bind these steps to the instrument details page.
- The trade-view edit control opens Modify Order for the pending order created in this scenario.
- `APP-2970` calls the same on/off methods. The EGM branch runs only when the resolved entity is EGM. `APP-2970` is not retagged in this change.

## Entity coverage

### EBL_MT5

- Target: env `bauuat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`. Artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`. `mt5uat` selects the same package and artifact. Installed versionName was not read.
- UI path: Markets, Buy Limit pending order, trade-view edit, Modify Order Switch on the Take Profit / Stop Loss row.
- Status: Android Switch path unchanged by the EGM fix. The screen was not inspected on a device for this change.
- Evidence: source inspection of `AppModifyOrderPage.turnSwitch`. No new device hierarchy was captured.
- Runtime result: not run for this change.

### EIEHK

- Target: env `bauuat`, platform `ANDROID`, package `com.efsg.eiehktrading.android`. Artifact `com.efsg.eietrading.android_0.0.220-20261012.apk.zip`. `mt5uat` selects the same package and artifact. Installed versionName was not read.
- UI path: same trade-view edit route. Modify Order selects the Switch on the Take Profit / Stop Loss row by bounds. `Set Target Profit` remains an accepted label.
- Status: Android Switch path unchanged by the EGM fix. iOS is not implemented.
- Evidence: source inspection of `AppModifyOrderPage.turnSwitch`. No new device hierarchy was captured.
- Runtime result: not run for this change.

### EGM

- Target: env `bauuat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`. Artifact `src/main/resources/egm.apk.zip`. `mt5uat` selects the same package and artifact. Installed versionName was not read.
- UI path: Markets, Buy Limit pending order, trade-view edit (`AppTradeView.openEgmPendingModify`), Modify Order content-desc row `Take Profit & Stop Loss`.
- Status: Android path taps the right side of that row and asserts a dedicated Stop Loss field. The Modify Order screen was not inspected on a device for this change. iOS is not implemented.
- Evidence: the 8-second `turnSwitch` wait failed because `shownTargetProfitSwitch()` stayed null after the combined label was found. The order ticket already taps this EGM row by content-desc in `AppInstrumentDetailsPage`. No Modify Order hierarchy was captured.
- Runtime result: not run for this change.

### Unresolved

- `@XPro` has no supported Android package mapping. No `@XPro` behavior was added.

## Scoped commands

Not executed.

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-2969.feature \
  -Dcucumber.filter.tags="@Test and @EBL_MT5"

mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EIEHK -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-2969.feature \
  -Dcucumber.filter.tags="@Test and @EIEHK"

mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-2969.feature \
  -Dcucumber.filter.tags="@Test and @EGM"
```
