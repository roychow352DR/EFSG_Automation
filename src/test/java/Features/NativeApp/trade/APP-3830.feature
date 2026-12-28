Feature: Native App trade

  @App @Smoke @Regression @Trade @EBL_MT5 @AppTest @EGM
  Scenario: Display an order type of buy limit order as limit on the portfolio pending order tab
    Given the user launch the app
    And the user logs in on the App login page
    And the user taps button "Markets" on the app footer
    When the user places a pending order with direction "BUY" and order type "Buy Limit" on the instrument details page
    And the user taps back button on the app trade view
    And the user taps button "Portfolio" on the app footer
    And the user selects tab "Pending Orders" on the portfolio page
    Then the user sees order type "Limit" of pending order is displayed on the pending order tab of portfolio page


