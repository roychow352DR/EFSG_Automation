# APP-119 — Lv1 registration gate after BUY

Create native Appium Java automation based on AGENTS.md and AGENTS-APP.md in this repository.

## Module / Page

Native App trade — Markets symbol, trade-view BUY quote, and the Lv1 registration gate

## Feature File

`src/test/java/Features/NativeApp/trade/APP-119.feature`

## Scenario Title

Lv1 user sees a page with This service is for registered user only after tapping on Sell/Buy button

## Tags

`@App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @Test`

## Environment

- product=app
- env=bauuat or mt5uat
- entity=EBL_MT5
- platform=ANDROID or IOS

Lv1 is the app in an empty login state. Do not log in.

Approved iOS scope for this change: EBL_MT5 only. EIEHK and `@XPro` are deferred.

## Test Steps

1. Given the user launch the app
2. And the user taps button "Markets" on the app footer
3. When the user taps symbol on the app markets page
4. And the user taps direction "BUY" on the app trade view
5. Then the user sees a page with a content "This service is for registered user only."

## Expected Assertions

- After BUY is tapped, wait until the registration gate is visible.
- The visible page content equals `This service is for registered user only.` exactly, including the trailing period.
- A Markets symbol label does not satisfy the check. The text, content-desc, name, label, or value on a displayed element must equal that sentence.
- The current step still dismisses the gate after the assertion so the next launch does not reopen the overlay.

## Implementation Requirements

- Reuse `the user launch the app`, `the user taps button {string} on the app footer`, and `the user taps symbol on the app markets page`.
- Leave the app in the empty login state. Do not add a login step.
- Tap BUY through `AppPOManager.getAppTradeView().tapDirectionQuote(direction)`.
- Android `tapDirectionQuote` reuses the existing quote locators (`content-desc` starting with `BUY,` and the parent clickable groups), uses `tapBottomMost` when the order ticket is closed and `tapVisible` when it is open, and returns after the first successful tap.
- iOS `tapDirectionQuote` taps the bottom-most quote whose name or label begins with `BUY `. It does not wait for an order ticket.
- Do not call `selectDirection` or `waitForOrderTicket`. Those wait for `Market Order`, `Limit / Stop Order`, or `Lots`, which an Lv1 gate does not show.
- Read the gate through `getVisiblePageContent(expectedContent)`. Wait up to 20 seconds for a displayed element whose observed text equals the expected sentence. Return that observed value. A missing sentence fails the wait. Do not click the element.

## iOS EBL_MT5 locator evidence

Observed on real device `EFTL’s iPhone` (`00008150-001A7D6E2EA0C01C`), EBL UAT `com.emperorfs.ebltrading.ios` 0.0.303, guest state:

- Footer: `XCUIElementTypeButton` with name/label `Markets`
- Markets list chrome: `Watchlist`
- Default symbol `XAGUSD`: accessibility id `XAGUSD` and row label `Silver XAGUSD`
- Trade-view quote: name/label `BUY <price>`
- Gate: `XCUIElementTypeStaticText` name/label/value `This service is for registered user only.`
- Gate back: unnamed header chevron near `x=16, y=62, 24x50`

## Coverage

| Entity | Platform | Status |
|---|---|---|
| EBL_MT5 | ANDROID | Existing implementation |
| EBL_MT5 | IOS | Implemented from device inspection; runtime not executed |
| EIEHK | ANDROID / IOS | Deferred by user for this change |
| XPro | any | Unresolved tag; deferred by user |

## Proposed commands

Do not run these without separate execution approval. Use headed native execution on the connected device. Do not use `clean` before a failed-scenario rerun.

```
mvn test -PAppTests -Dproduct=app -Denv=bauuat -Dentity=EBL_MT5 -Dplatform=IOS -Dcucumber.features=src/test/java/Features/NativeApp/trade/APP-119.feature -Dcucumber.filter.tags="@Test"
```

Local `GlobalData.properties` currently defaults to `entity=EGM`. APP-119 is not tagged `@EGM`, so the command must override `-Dentity=EBL_MT5`.
