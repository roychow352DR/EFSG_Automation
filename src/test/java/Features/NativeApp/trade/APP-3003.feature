Feature: Native App trade

    @App @Smoke @Regression @Trade @EBL_MT5 @EIEHK @XPro @EGM
    Scenario: Back to modify pending order page after the confirmation dialogue is closed
      Given the user launch the app
      And the user logs in on the App login page
      And the user taps button "Me" on the app footer
      And the user toggles on trade confirmation on the app setting page
      And the user taps button "Markets" on the app footer
      And the user places a pending order with direction "BUY" and order type "Buy Stop" on the instrument details page
      When the user taps "edit" cta button on the app trade view
      And the user taps button "Modify Order" on the modify order page
      And the user taps button "x" on the confirmation pop up of modify order page
      Then the user sees "Modify Order" page
