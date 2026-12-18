Feature: Native App trade

    @App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @EGM @AppTest
    Scenario: The don't show again checkbox is not checked by default after the disclaimer prompt is closed
      Given the user launch the app
      And the user logs in on the App login page
      And the user taps button "Markets" on the app footer
      When the user taps symbol on the app markets page
      And the user selects direction "BUY" on the app trade view
      And the user taps button "BUY" on the instrument details page
      Then the user sees "Don't Show Again" checkbox is unchecked on the confirmation pop up




