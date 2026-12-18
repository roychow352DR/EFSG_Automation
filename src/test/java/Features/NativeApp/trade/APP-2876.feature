Feature: Native App trade

    @App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @EGM
    Scenario: The stop loss price decreased by 1 point after minus button is tapped
      Given the user launch the app
      And the user logs in on the App login page
      And the user taps button "Markets" on the app footer
      When the user taps symbol on the app markets page
      And the user selects direction "BUY" on the app trade view
      And the user taps take profit and stop loss toggle on the instrument details page
      And the user fills in the text field "Stop Loss" with direction "BUY" on the instrument details page
      And the user taps button "-" of the "Stop Loss" input text field on the instrument details page
      Then the user sees the "Stop Loss" price is decreased by 1 point on the instrument details page


