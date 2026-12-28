# APP-3684 — Portfolio history open and close records

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Portfolio History list

## Feature File

`src/test/java/Features/NativeApp/trade/APP-3684.feature`

## Scenario Title

User sees open and close position histories on the portfolio history list

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @AppTest @Test1 @EGM`

Effective entity tags: `@EBL_MT5`, `@EIEHK`, and `@EGM`. `@XPro` is an unresolved declaration with no Android package mapping.

## Environment

- product=app
- env=bauuat
- platform=ANDROID
- EBL_MT5 and EIEHK symbol=XAUUSD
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
11. Then the user sees an open position record on the portfolio history list
12. And the user sees a close position record on the portfolio history list

## Expected Assertions

- EBL_MT5: the History list shows a separate Open row for the traded symbol, original direction, captured lot size, and today's date, plus a Close row on the opposite side.
- EIEHK: one history card shows the symbol, the original direction, and the captured lot size. The same card has an `Open:` line and a `Close:` line, each with today's date. The close line keeps the original direction.
- EGM: History is newest first. Each deal is a separate card. The Open card shows the traded symbol, action `Open`, the original direction (`Buy` for a BUY trade), the captured lot size under `Lots`, and today's date. The Close card shows the same symbol, action `Close`, the opposite direction (`Sell` for a BUY trade), the same captured lot size, and today's date. A Close card does not satisfy the Open assertion.
- A missing symbol, direction, volume, or date is a failed assertion.

## Device evidence

Android emulator recording from the failed EGM run:

- Video: `app_videos/User sees open and close position histories on the portfolio history list.mp4`
- Entity `EGM`, symbol `XAGUSD`, platform Android.
- Prior steps passed: launch, login, Markets, create BUY, close, Portfolio, History tab.
- Failed assertion: `Then the user sees an open position record on the portfolio history list` with `Open position history record was not shown for XAGUSD`.
- History is newest first. After close, the top card is the Close card. The matching Open card is below the footer.
- EGM History card layout: product name such as `Silver`, product code such as `XAGUSD`, action chip `Open` or `Close`, direction `Buy` or `Sell` on the same line, timestamp `yyyy-MM-dd HH:mm:ss` on the same line, then a `Lots` line with Open price and Close price or `-`, and the lot value such as `0.50` under `Lots`. Closing a BUY is shown as Close + Sell. Opening a BUY is shown as Open + Buy.

Earlier Android evidence for the other tagged entities:

- EBL package `com.emperorfs.ebltrading.android`: separate text nodes for the symbol, `Open` or `Close`, direction, volume, and `yyyy-MM-dd HH:mm:ss`. Closing a BUY position is shown as Close SELL.
- EIEHK package `com.efsg.eiehktrading.android`: one card with symbol, original direction, volume, then `Open:` price/time and `Close:` price/time. Closing a BUY position stays BUY.

## Entity coverage

### EBL_MT5

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.emperorfs.ebltrading.android`, artifact `com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyPositionRecordVisible` through `eblHistoryRowMatches`. Symbol sits left and above the action. Direction and volume sit to the right of the action. The date sits below the action.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the existing EBL history row geometry. No new device inspection in this change.
- Runtime result: not re-run in this change.

### EIEHK

- Target: env `bauuat` or `mt5uat`, platform `ANDROID`, package `com.efsg.eiehktrading.android`, artifact `com.efsg.eietrading.android_0.0.220-20261012.apk.zip`. Installed build was not verified in this change.
- UI path: `AppPortfolioPage.historyPositionRecordVisible` through `eiehkHistoryRowMatches`. One card keeps the original direction. `Open:` and `Close:` each need today's date.
- Status: implemented for Android. iOS is not implemented.
- Evidence: source inspection of the existing EIEHK history card geometry. No new device inspection in this change.
- Runtime result: not re-run in this change.

### EGM

- Target: env `bauuat`, platform `ANDROID`, package `com.emperorgm.egmtrading.android`, artifact `egm.apk.zip` / extracted `EGM-UAT--20261208.apk`. Installed build was not re-verified in this change.
- UI path: `AppPortfolioPage.historyPositionRecordVisible` through `egmHistoryRowMatches`. The matcher groups nearby texts on one card: symbol, action `Open` or `Close`, direction, timestamp, and the lot value under `Lots`. Direction compare ignores case, so `Buy` matches `BUY`. The date must be today. The visible-card limit uses `egmPortfolioTapLimitY()` because the EGM footer is Markets / Portfolio / Discover / Me. If the target card is covered by the footer, the wait reuses `scrollPortfolioListUp()` with a bounded scroll and then re-reads the screen.
- Status: implemented for Android. iOS is not implemented and still returns false.
- Evidence: failed EGM Android recording named above, plus source inspection of the previous EBL geometry that EGM was using. No new device inspection in this change.
- Runtime result: previous EGM run failed. This change is not re-run.

### Unresolved

- `@XPro` has no supported Android package mapping.

## Scoped commands

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3684.feature \
  -Dcucumber.filter.tags="@Test1"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EIEHK -Dplatform=ANDROID -Dsymbol=XAUUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3684.feature \
  -Dcucumber.filter.tags="@Test1"
```

```bash
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EGM -Dplatform=ANDROID -Dsymbol=XAGUSD \
  -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-3684.feature \
  -Dcucumber.filter.tags="@Test1"
```
