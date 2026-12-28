Feature: Native App trade

  @App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @EGM
  Scenario: The direction of buy limit pending order is displayed correctly on the portfolio pending orders tab
    Given the user launch the app
    And the user logs in on the App login page
    And the user taps button "Markets" on the app footer
    And the user places a pending order with direction "BUY" and order type "Buy Limit" on the instrument details page
    And the user taps back button on the app trade view
    And the user taps button "Portfolio" on the app footer
    When the user selects tab "Pending Orders" on the portfolio page
    Then the user sees the value "Direction" is displayed correctly on the portfolio page




