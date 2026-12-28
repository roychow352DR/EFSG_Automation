package StepDefinitions.NativeApp.tradeSteps;

import Data.SymbolLotSizeStore;
import Data.TradeRecord;
import Data.TradeSymbolConfig;
import PageObject.NativeApp.*;
import io.cucumber.java.en.And;
import StepDefinitions.NativeApp.login.loginSteps;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import utils.BaseTest;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Locale;

public class tradeSteps extends BaseTest {

    AppPOManager appPoManager = loginSteps.appPOManager;
    TradeSymbolConfig tradeSymbolConfig = new TradeSymbolConfig();
    TradeRecord tradeRecord = new TradeRecord(appPoManager);

    @When("the user taps symbol on the app markets page")
    public void the_user_taps_symbol_on_the_app_markets_page() throws IOException {
        tradeRecord.tapSymbol();
    }

    @And("the user selects direction {string} on the app trade view")
    public void the_user_selects_direction_on_the_app_trade_view(String direction) {
        appPoManager.getAppTradeView().selectDirection(direction);

    }

    @And("the user taps direction {string} on the app trade view")
    public void the_user_taps_direction_on_the_app_trade_view(String direction) {
        appPoManager.getAppTradeView().tapDirectionQuote(direction);
    }

    @Then("the user sees a page with a content {string}")
    public void the_user_sees_a_page_with_a_content(String expectedContent) {
        Assert.assertEquals(
                appPoManager.getAppTradeView().getVisiblePageContent(expectedContent),
                expectedContent,
                "Registration gate content was not shown"
        );
        appPoManager.getAppTradeView().dismissVisibleGate(expectedContent);
    }

    @And("the user switches on take profit and stop loss on the instrument details page")
    public void the_user_switches_on_take_profit_and_stop_loss_on_the_app_trade_view() throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().switchProfitStopLoss();
    }

    @And("the user fills in the text field {string} with direction {string} on the instrument details page")
    public void the_user_fills_in_the_text_field_on_the_app_trade_view(String textFieldName, String direction) throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().fillInTextField(textFieldName, direction, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol), 10);
    }

    @And("the user taps button {string} on the instrument details page")
    public void the_user_taps_button_buy_on_the_app_trade_view(String buttonName) throws InterruptedException {
        Thread.sleep(2000);
        appPoManager.getAppInstrumentDetailsPage().tapsButton(buttonName);
    }

    @Then("the user sees the value {string} is displayed correctly with the user input value on the confirmation pop up")
    public void the_user_sees_the_value_is_displayed_correctly_with_the_user_input_value_on_the_confirmation_pop_up(String value) {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        appPoManager.getAppInstrumentDetailsPage().waitForConfirmationPopup();
        Assert.assertEquals(
                appPoManager.getAppInstrumentDetailsPage().getDetailValue(value, decimal),
                appPoManager.getAppInstrumentDetailsPage().getValidationValue(value)
        );
    }

    @And("the user fills in the text field {string} with value {string} on the instrument details page")
    public void the_user_fills_in_the_text_field_with_value_on_the_app_trade_view(String textFieldName, String value) throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().fillValueIntoTextField(textFieldName, value);
        appPoManager.getAppInstrumentDetailsPage().setEstMargin(tradeSymbolConfig.getInitialMargin(AppMarketsPage.tradeSymbol));
    }

    @Then("the user sees a new open position is displayed at the position tab of app trade view")
    public void the_user_sees_a_new_open_position_is_displayed_at_the_position_tab_of_app_trade_view() throws InterruptedException {
        Assert.assertTrue(
                appPoManager.getAppTradeView().isNewOpenPositionDisplayed(),
                "New open position was not shown on the Positions tab"
        );
        appPoManager.getAppTradeView().closePosition();

    }

    @Then("the user sees an open position is disappeared on the position tab of app trade view")
    public void the_user_sees_an_open_position_is_disappeared_on_the_position_tab_of_app_trade_view() throws InterruptedException {
        Assert.assertEquals(appPoManager.getAppTradeView().getNumberOfPositions(),AppTradeView.positionsCount);
    }

    @And("the user taps button {string} on the confirmation pop up")
    public void the_user_taps_button_on_the_confirmation_pop_up(String buttonName) throws InterruptedException {
        Thread.sleep(500);
        if (buttonName != null && buttonName.toLowerCase(Locale.ROOT).contains("close position")) {
            appPoManager.getAppInstrumentDetailsPage().captureCloseConfirmationPrice();
        } else if ("EGM".equalsIgnoreCase(BaseTest.productEntity)
                && ("Edit Position".equalsIgnoreCase(buttonName)
                || "Modify Order".equalsIgnoreCase(buttonName))) {
            appPoManager.getAppInstrumentDetailsPage().captureEgmEditConfirmationPrice();
        } else if (!buttonName.equalsIgnoreCase("Don't Show Again")
                && !buttonName.equalsIgnoreCase("Cross")
                && !buttonName.equalsIgnoreCase("x")) {
            appPoManager.getAppInstrumentDetailsPage().getExecutedPrice();
        }
        appPoManager.getAppInstrumentDetailsPage().tapsButtonOnConfirm(buttonName);
    }

    @And("the user taps button {string} on the confirmation pop up of cancel pending order")
    public void the_user_taps_button_on_the_confirmation_pop_up_of_cancel_pending_order(String buttonName) throws InterruptedException {
        Thread.sleep(500);
        // Cancel confirmation x dismisses the dialogue. It does not submit Cancel Order, so no fill price is required.
        if (buttonName != null
                && (buttonName.equalsIgnoreCase("x") || buttonName.equalsIgnoreCase("Cross"))) {
            appPoManager.getAppInstrumentDetailsPage().closeCancelPendingOrderConfirmation();
            return;
        }
        appPoManager.getAppInstrumentDetailsPage().getExecutedPrice();
        appPoManager.getAppInstrumentDetailsPage().tapsButtonOnConfirm(buttonName);
    }

    @And("the user taps {string} cta button on the app trade view")
    public void the_user_taps_cta_button_on_the_app_trade_view(String buttonName) throws InterruptedException {
        appPoManager.getAppTradeView().captureVisibleRowPrice();
        appPoManager.getAppTradeView().tapCtaButton(buttonName);
    }

    @Then("the user sees a dialogue with title {string} is prompted on the app trade view")
    public void the_user_sees_a_dialogue_with_title_is_prompted_on_the_app_trade_view(String title) {
        Assert.assertNotNull(title, "Expected dialogue title was missing");
        Assert.assertFalse(title.isBlank(), "Expected dialogue title was blank");
        String displayed = appPoManager.getAppTradeView().confirmationDialogueTitle();
        Assert.assertNotNull(displayed, "Cancel confirmation dialogue title was missing on the app trade view");
        Assert.assertFalse(displayed.isBlank(), "Cancel confirmation dialogue title was blank on the app trade view");
        Assert.assertEquals(displayed, title);
        appPoManager.getAppTradeView().confirmVisibleCancelOrder();
    }

    @And("the user selects order type {string} on the instrument details page")
    public void the_user_selects_order_type_on_the_app_trade_view(String orderType) throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().selectOrderType(orderType);
    }

    @And("the user selects stop limit order option {string} on the instrument details page")
    public void the_user_selects_stop_limit_order_option_as_detail_on_the_app_trade_view(String option) {
        appPoManager.getAppInstrumentDetailsPage().selectStopLimitOption(option);
    }

    @And("the user scrolls down the instrument details page")
    public void the_user_scrolls_down_the_app_trade_view() throws InterruptedException {
        Thread.sleep(500);
        appPoManager.getAppInstrumentDetailsPage().scrollDown();
    }

    @Then("the user sees a new pending order is displayed at the pending order tab of app trade view")
    public void the_user_sees_a_new_pending_order_is_displayed_at_the_pending_order_tab_of_app_trade_view() throws InterruptedException {
        Assert.assertTrue(
                appPoManager.getAppTradeView().isNewPendingOrderDisplayed(),
                "New pending order was not shown on the Pending Orders tab"
        );
        appPoManager.getAppTradeView().cancelOrder();
    }

    @Then("the user sees order type {string} of pending order is displayed on the pending order tab")
    public void the_user_sees_order_type_of_pending_order_is_displayed_on_the_pending_order_tab(String orderType) {
        Assert.assertNotNull(orderType, "Expected pending order type was missing");
        Assert.assertFalse(orderType.isBlank(), "Expected pending order type was blank");
        Assert.assertTrue(
                appPoManager.getAppTradeView().pendingOrderTypeDisplayed(orderType),
                "Order type " + orderType + " was not shown on the Pending Orders tab for "
                        + AppMarketsPage.tradeSymbol
        );
        appPoManager.getAppTradeView().cancelMatchedPendingOrder(orderType);
    }

    @Then("the user sees order type {string} of pending order is displayed on the pending order tab of portfolio page")
    public void the_user_sees_order_type_of_pending_order_is_displayed_on_the_pending_order_tab_of_portfolio_page(String orderType) {
        Assert.assertNotNull(orderType, "Expected pending order type was missing");
        Assert.assertFalse(orderType.isBlank(), "Expected pending order type was blank");
        Assert.assertTrue(
                appPoManager.getAppPortfolioPage().createdPendingOrderTypeDisplayed(orderType),
                "Order type " + orderType + " was not shown on the portfolio Pending Orders tab for "
                        + AppMarketsPage.tradeSymbol
        );
        appPoManager.getAppPortfolioPage().cancelCreatedPendingOrder();
    }

    @And("the user selects validity option {string} on the instrument details page")
    public void the_user_selects_validity_option_on_the_app_trade_view(String validity) {
        appPoManager.getAppInstrumentDetailsPage().selectValidity(validity);
    }

    @Then("the user sees stop order values are displayed correctly with the user input value on the confirmation pop up")
    public void the_user_sees_stop_order_values_are_displayed_correctly_with_the_user_input_value_on_the_confirmation_pop_up() {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        appPoManager.getAppInstrumentDetailsPage().waitForConfirmationPopup();
        for (String value : appPoManager.getAppTradeView().stopOrderConfirmationPageValues()) {
            Assert.assertEquals(
                    appPoManager.getAppInstrumentDetailsPage().getDetailValue(value, decimal),
                    appPoManager.getAppInstrumentDetailsPage().getValidationValue(value)
            );
        }
        appPoManager.getAppInstrumentDetailsPage().closeConfirmation();
    }

    @Then("the user sees stop order values are displayed correctly with the user input value on the cancel order confirmation pop up")
    public void the_user_sees_stop_order_values_are_displayed_correctly_with_the_user_input_value_on_the_cancel_order_confirmation_pop_up() {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        appPoManager.getAppInstrumentDetailsPage().waitForConfirmationPopup();
        for (String value : appPoManager.getAppTradeView().stopOrderConfirmationPageValues()) {
            Assert.assertEquals(
                    appPoManager.getAppInstrumentDetailsPage().getDetailValue(value, decimal),
                    appPoManager.getAppInstrumentDetailsPage().getValidationValue(value)
            );
        }
        appPoManager.getAppTradeView().closeDialogue();
        appPoManager.getAppTradeView().cancelOrder();
    }

    @Then("the user sees market order values are displayed correctly with the user input value on the confirmation pop up")
    public void the_user_sees_market_order_values_are_displayed_correctly_with_the_user_input_value_on_the_confirmation_pop_up() {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        appPoManager.getAppInstrumentDetailsPage().waitForConfirmationPopup();
        String marginRate = tradeSymbolConfig.getConfirmationMarginRate(productEntity, AppMarketsPage.tradeSymbol);
        if (marginRate != null) {
            appPoManager.getAppInstrumentDetailsPage().expectEstimatedMarginFromConfirmationSnapshot(
                    tradeSymbolConfig.getContractSize(AppMarketsPage.tradeSymbol),
                    marginRate,
                    decimal);
        }
        for (String value : appPoManager.getAppInstrumentDetailsPage().marketOrderConfirmationPageValues()) {
            Assert.assertEquals(
                    appPoManager.getAppInstrumentDetailsPage().getDetailValue(value, decimal),
                    appPoManager.getAppInstrumentDetailsPage().getValidationValue(value)
            );
        }
        appPoManager.getAppInstrumentDetailsPage().closeConfirmation();
    }

    @Then("the user sees the message {string} is displayed at the dialogue")
    public void the_user_sees_the_message_is_displayed_at_the_dialogue(String dialogueMsg) throws InterruptedException {
        Assert.assertEquals(appPoManager.getAppTradeView().getDialogueTextAos(dialogueMsg), dialogueMsg);
    }

    @And("the user edit price type {string} of the position on the instrument details page")
    public void the_user_edit_price_type_of_the_position_on_the_app_trade_view(String priceType) {
        appPoManager.getAppEditPositionPage().fillInTextField(
                priceType,
                AppTradeView.selectedDirection,
                tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol),
                25
        );
    }

    @Then("the user sees market order values are displayed correctly with the user input value on the position details page")
    public void the_user_sees_market_order_values_are_displayed_correctly_with_the_user_input_value_on_the_position_details_page() {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        appPoManager.getAppTradeView().waitForPositionDetails();
        for (String value : appPoManager.getAppTradeView().marketOrderConfirmationPageValues()) {
            String expected = appPoManager.getAppEditPositionPage().getValidationValue(value);
            if (expected == null) {
                expected = appPoManager.getAppInstrumentDetailsPage().getValidationValue(value);
            }
            Assert.assertEquals(
                    appPoManager.getAppTradeView().getPositionValueByLabel(value, decimal),
                    expected
            );
        }
        appPoManager.getAppTradeView().closePositionInDetails();
    }

    @And("the user edit price type {string} of the pending order on the instrument details page")
    public void the_user_edit_price_type_of_the_pending_order_on_the_app_trade_view(String priceType) {
        appPoManager.getAppInstrumentDetailsPage().editTextField(priceType, AppTradeView.selectedDirection, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol));
    }

    @Then("the user sees the value {string} is updated on the pending order details page")
    public void the_user_sees_the_value_is_updated_on_the_pending_order_details_page(String value) throws InterruptedException {
        Thread.sleep(500);
        Assert.assertEquals(appPoManager.getAppTradeView().getDetailValue(value), AppInstrumentDetailsPage.editPrice);
        appPoManager.getAppTradeView().cancelPendingOrderInDetail();
    }

    @Then("the user sees the pending order is disappeared on the pending order list")
    public void the_user_sees_the_pending_order_is_disappeared_on_the_pending_order_list() throws InterruptedException {
        if ("EGM".equalsIgnoreCase(BaseTest.productEntity)) {
            Assert.assertTrue(
                    appPoManager.getAppTradeView().createdPendingOrderDisappeared(),
                    "Created pending order was still visible on the pending order list"
            );
            return;
        }
        Assert.assertEquals(appPoManager.getAppTradeView().getNumberOfPendingOrders(),AppTradeView.pendingOrdersCount);
    }

    @And("the user places a pending order with direction {string} and order type {string} on the instrument details page")
    public void the_user_places_a_pending_order_with_direction_and_order_type_on_the_app_trade_view(String direction, String orderType) throws InterruptedException, IOException {
        tradeRecord.placePendingOrder(direction, orderType, tradeSymbolConfig);
    }

    @And("the user creates a {string} position on the instrument details page")
    public void the_user_creates_a_position_on_the_app_trade_view(String direction) throws IOException, InterruptedException {
        tradeRecord.createOpenPosition(direction);
    }

    @And("the user creates a {string} position of symbol {string} on the instrument details page")
    public void the_user_creates_a_position_of_symbol_on_the_app_trade_view(String direction, String symbol) throws IOException, InterruptedException {
        tradeRecord.createOpenPosition(direction, symbol);
    }

    @Then("the user sees the open position is disappeared on the position list")
    public void the_user_sees_the_open_position_is_disappeared_on_the_position_list() {
        Assert.assertFalse(appPoManager.getAppTradeView().getPosition());
    }

    @Then("the user sees expected default volume on the instrument details page")
    public void the_user_sees_expected_default_volume_on_the_instrument_details_page() {
        String actual = SymbolLotSizeStore.canonicalLotSize(
                appPoManager.getAppInstrumentDetailsPage().getInputFieldValue("Lots"));
        String expected = SymbolLotSizeStore.getOrDefault(
                BaseTest.productEntity,
                AppMarketsPage.tradeSymbol,
                tradeSymbolConfig.getDefaultLotSize(BaseTest.productEntity));
        Assert.assertEquals(actual, expected);
    }

    @And("the user toggles on pending order on the instrument details page")
    public void the_user_toggles_on_pending_order_on_the_instrument_details_page() {
        appPoManager.getAppInstrumentDetailsPage().toggleOnPendingOrder();
    }

    @And("the user fills in the text field {string} with the value less than minimum on the instrument details page")
    public void the_user_fills_in_the_text_field_with_the_value_less_than_minimum_on_the_instrument_details_page(String textFieldName) throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().setLotSize(
                offsetLotBound(tradeSymbolConfig.getMinLotSize(AppMarketsPage.tradeSymbol), new BigDecimal("-0.01")));
        appPoManager.getAppInstrumentDetailsPage().fillInTextField(textFieldName, AppTradeView.selectedDirection, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol));
    }

    @And("the user fills in the text field {string} with the value more than maximum on the instrument details page")
    public void the_user_fills_in_the_text_field_with_the_value_more_than_maximum_on_the_instrument_details_page(String textFieldName) throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().setLotSize(
                offsetLotBound(tradeSymbolConfig.getMaxLotSize(AppMarketsPage.tradeSymbol,BaseTest.productEntity), new BigDecimal("0.01")));
        appPoManager.getAppInstrumentDetailsPage().fillInTextField(textFieldName, AppTradeView.selectedDirection, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol));
    }

    // Two decimal places keep Android key entry off a binary double string such as 5.010000000000001.
    private String offsetLotBound(Double bound, BigDecimal delta) {
        return BigDecimal.valueOf(bound)
                .add(delta)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    @Then("the user sees an error message {string} is displayed on the instrument details page")
    public void the_user_sees_an_error_message_is_displayed_on_the_instrument_details_page(String text) {
        Assert.assertTrue(appPoManager.getAppInstrumentDetailsPage().getTextMessage(text));
    }

    @Then("the user sees the {string} value is displayed correctly on the instrument details page")
    public void the_user_sees_the_value_is_displayed_correctly_on_the_instrument_details_page(String label) {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        if ("Contract Value".equalsIgnoreCase(label)) {
            assertInstrumentDetailsContractValue(decimal);
            return;
        }
        String marginRate = ticketMarginRate(label);
        try {
            if (marginRate != null) {
                appPoManager.getAppInstrumentDetailsPage().expectEstimatedMarginFromTicketContractValue(marginRate);
            }
            Assert.assertEquals(appPoManager.getAppInstrumentDetailsPage().getValue(label, decimal),
                    appPoManager.getAppInstrumentDetailsPage().getValidationValue(label));
        } finally {
            if (marginRate != null) {
                appPoManager.getAppInstrumentDetailsPage().releaseTicketSnapshot();
            }
        }
    }

    // Expected contract value is the selected quote times the Lots field times the symbol contract size.
    private void assertInstrumentDetailsContractValue(String decimal) {
        try {
            appPoManager.getAppInstrumentDetailsPage().expectContractValue(
                    tradeSymbolConfig.getContractSize(AppMarketsPage.tradeSymbol));
            String displayed = appPoManager.getAppInstrumentDetailsPage().getValue("Contract Value", decimal);
            String expected = appPoManager.getAppInstrumentDetailsPage().getValidationValue("Contract Value");
            Assert.assertNotNull(displayed, "Displayed Contract Value was missing on the instrument details page");
            Assert.assertFalse(displayed.isBlank(), "Displayed Contract Value was blank on the instrument details page");
            Assert.assertNotNull(expected, "No expected Contract Value for the instrument details page");
            Assert.assertFalse(expected.isBlank(), "Expected Contract Value was blank");
            Assert.assertEquals(displayed, expected);
        } finally {
            appPoManager.getAppInstrumentDetailsPage().releaseTicketSnapshot();
        }
    }

    // EIEHK XAUUSD and XAGUSD margin follow the live contract value. Other symbols keep lot size times initial margin.
    private String ticketMarginRate(String label) {
        if (!"Est. Margin".equals(label) && !"Estimated Margin".equals(label)) {
            return null;
        }
        return tradeSymbolConfig.getConfirmationMarginRate(BaseTest.productEntity, AppMarketsPage.tradeSymbol);
    }

    @Then("the user sees that the Take Profit and Stop Loss toggles are turned {string} on the instrument details page")
    public void the_user_sees_that_the_Take_Profit_and_Stop_Loss_toggles_are_turned_on_the_instrument_details_page(String toggleState) {
        if (toggleState.equalsIgnoreCase("on")) {
            Assert.assertTrue(appPoManager.getAppInstrumentDetailsPage().getToggleStatus());
        } else {
            Assert.assertFalse(appPoManager.getAppInstrumentDetailsPage().getToggleStatus());
        }
    }

    @And("the user taps take profit and stop loss toggle on the instrument details page")
    public void the_user_taps_take_profit_and_stop_loss_toggle_on_the_instrument_details_page() throws InterruptedException {
        appPoManager.getAppInstrumentDetailsPage().tapProfitStopLossToggle();
    }

    @Then("the user sees the input field {string} is empty on the instrument details page")
    public void the_user_sees_the_input_field_is_empty_on_the_instrument_details_page(String inputField) throws InterruptedException {
        Thread.sleep(500);
        Assert.assertTrue(appPoManager.getAppInstrumentDetailsPage().getInputFieldValue(inputField).isEmpty());
    }

    @And("the user taps button {string} of the {string} input text field on the instrument details page")
    public void the_user_taps_button_of_the_input_text_field_on_the_instrument_details_page(String ctaBtn, String priceType) throws InterruptedException {
        Thread.sleep(2000);
        appPoManager.getAppInstrumentDetailsPage().adjustPrice(ctaBtn, priceType);
    }

    @Then("the user sees the {string} price is increased by {int} point on the instrument details page")
    public void the_user_sees_the_price_is_increased_by_point_on_the_instrument_details_page(String priceType, int point) {
        Assert.assertEquals(appPoManager.getAppInstrumentDetailsPage().getInputFieldValue(priceType),
                String.format("%." + tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol) + "f", Float.parseFloat(appPoManager.getAppInstrumentDetailsPage().getValidationValue(priceType)) +
                        point / Math.pow(10, Integer.parseInt(tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol)))));
    }

    @Then("the user sees the {string} price is decreased by {int} point on the instrument details page")
    public void the_user_sees_the_price_is_decreased_by_point_on_the_instrument_details_page(String priceType, int point) {
        Assert.assertEquals(appPoManager.getAppInstrumentDetailsPage().getInputFieldValue(priceType),
                String.format("%." + tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol) + "f", Float.parseFloat(appPoManager.getAppInstrumentDetailsPage().getValidationValue(priceType)) -
                        point / Math.pow(10, Integer.parseInt(tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol)))));
    }

    @And("the user fills in the text field {string} with direction {string} and the price is greater than current price minus BS point on the instrument details page")
    public void the_user_fills_in_the_text_field_and_the_price_is_greater_than_current_price_minus_BS_point_on_the_app_trade_view(String textFieldName, String direction) throws InterruptedException {
        fillInstrumentBoundaryPrice(textFieldName, direction, -10);
    }

    @And("the user fills in the text field {string} with direction {string} and the price is greater than current price plus BS point on the instrument details page")
    public void the_user_fills_in_the_text_field_and_the_price_is_greater_than_current_price_plus_BS_point_on_the_app_trade_view(String textFieldName, String direction) throws InterruptedException {
        fillInstrumentBoundaryPrice(textFieldName, direction, 10);
    }

    @Then("the user sees the {string} price is populate to the input field on the instrument details page")
    public void the_user_sees_the_price_is_populate_to_the_input_field_on_the_instrument_details_page(String priceType) {
        Assert.assertNotNull(appPoManager.getAppInstrumentDetailsPage().getInputFieldValue(priceType));
    }

    @And("the user fills in the text field {string} with direction {string} and the price is smaller than current price plus BS point on the instrument details page")
    public void the_user_fills_in_the_text_field_and_the_price_is_smaller_than_current_price_plus_BS_point_on_the_app_trade_view(String textFieldName, String direction) throws InterruptedException {
        fillInstrumentBoundaryPrice(textFieldName, direction, -10);
    }

    @And("the user fills in the text field {string} with direction {string} and the price is smaller than current price minus BS point on the instrument details page")
    public void the_user_fills_in_the_text_field_and_the_price_is_smaller_than_current_price_minus_BS_point_on_the_app_trade_view(String textFieldName, String direction) throws InterruptedException {
        fillInstrumentBoundaryPrice(textFieldName, direction, 10);
    }

    private void fillInstrumentBoundaryPrice(String textFieldName, String direction, int priceDifVal) {
        String decimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        if ("Price".equals(textFieldName)) {
            appPoManager.getAppInstrumentDetailsPage().fillInvalidPendingOrderPrice(direction, decimal, priceDifVal);
            return;
        }
        appPoManager.getAppInstrumentDetailsPage().fillInTextField(textFieldName, direction, decimal, priceDifVal);
    }

    @Then("the user sees the trade symbol underneath the product name on the edit position page")
    public void the_user_sees_the_trade_symbol_underneath_the_product_name_on_the_edit_position_page() {
        appPoManager.getAppEditPositionPage().assertTradeSymbolUnderProductName();
    }

    @Then("the user sees the value {string} is displayed correctly on the edit position page")
    public void the_user_sees_the_value_is_displayed_correctly_on_the_edit_position_page(String value) throws InterruptedException {
        Assert.assertEquals(appPoManager.getAppEditPositionPage().getDisplayedValue(value, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol)),
                appPoManager.getAppInstrumentDetailsPage().getValidationValue(value));
        appPoManager.getAppTradeView().closePosition();
    }

    @Then("the user sees the {string} input field is displayed empty by default on the edit position page")
    public void the_user_sees_the_input_field_is_displayed_empty_by_default_on_the_edit_position_page(String inputFieldName) {
        Assert.assertEquals(appPoManager.getAppEditPositionPage().getInputFieldValue(inputFieldName), "");
    }

    @And("the user taps button {string} of the {string} input text field on the edit position page")
    public void the_user_taps_button_of_the_input_text_field_on_the_edit_position_page(String ctaBtn, String inputField) {
        appPoManager.getAppEditPositionPage().adjustPrice(ctaBtn, inputField);
    }

    @Then("the user sees the {string} price is populate to the input field on the edit position page")
    public void the_user_sees_the_price_is_populate_to_the_input_field_on_the_edit_position_page(String inputField) {
        Assert.assertNotNull(appPoManager.getAppEditPositionPage().getInputFieldValue(inputField));
        appPoManager.getAppTradeView().closePosition();
    }

    @And("the user fills in the text field {string} with direction {string} on the edit position page")
    public void the_user_fills_in_the_text_field_with_direction_on_the_edit_position_page(String textFieldName, String direction) {
        appPoManager.getAppEditPositionPage().fillInTextField(textFieldName, direction, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol), 25);
    }

    @Then("the user sees the {string} price is decreased by {int} point on the edit position page")
    public void the_user_sees_the_price_is_decreased_by_point_on_the_edit_position_page(String priceType, int point) {
        Assert.assertEquals(appPoManager.getAppEditPositionPage().getInputFieldValue(priceType),
                String.format("%." + tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol) + "f", Float.parseFloat(appPoManager.getAppEditPositionPage().getValidationValue(priceType)) -
                        point / Math.pow(10, Integer.parseInt(tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol)))));
        appPoManager.getAppTradeView().closePosition();
    }

    @Then("the user sees the {string} price is increased by {int} point on the edit position page")
    public void the_user_sees_the_price_is_increased_by_point_on_the_edit_position_page(String priceType, int point) {
        Assert.assertEquals(appPoManager.getAppEditPositionPage().getInputFieldValue(priceType),
                String.format("%." + tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol) + "f", Float.parseFloat(appPoManager.getAppEditPositionPage().getValidationValue(priceType)) +
                        point / Math.pow(10, Integer.parseInt(tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol)))));
        appPoManager.getAppTradeView().closePosition();
    }

    @Then("the user sees the input field {string} is empty on the edit position page")
    public void the_user_sees_the_input_field_is_empty_on_the_edit_position_page(String inputField) throws InterruptedException {
        Thread.sleep(500);
        Assert.assertTrue(appPoManager.getAppEditPositionPage().getInputFieldValue(inputField).isEmpty());
        appPoManager.getAppTradeView().closePosition();
    }

    @And("the user taps button {string} on the edit position page")
    public void the_user_taps_button_on_the_edit_position_page(String buttonName) {
        appPoManager.getAppEditPositionPage().tapsButton(buttonName);
    }

    @Then("the user sees the value {string} is updated on the position details page")
    public void the_user_sees_the_value_is_updated_on_the_position_details_page(String value) throws InterruptedException {
        // Thread.sleep(500);
        Assert.assertEquals(appPoManager.getAppPositionDetailsPage().getDetailValue(value), appPoManager.getAppEditPositionPage().getValidationValue(value));
        appPoManager.getAppTradeView().closePositionInDetails();


    }

    @And("the user fills in the text field {string} with direction {string} and the price is greater than current price minus BS point on the edit position page")
    public void the_user_fills_in_the_text_field_and_the_price_is_greater_than_current_price_minus_BS_point_on_the_edit_position_page(String textFieldName, String direction) throws InterruptedException {
        appPoManager.getAppEditPositionPage().fillInTextField(textFieldName, direction, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol), -10);
    }

    @Then("the user sees an error message {string} is displayed on the edit position page")
    public void the_user_sees_an_error_message_is_displayed_on_the_edit_position_page(String errorMsg) {
        Assert.assertTrue(appPoManager.getAppEditPositionPage().getTextMessage(errorMsg));
        appPoManager.getAppTradeView().closePosition();
    }

    @And("the user fills in the text field {string} with direction {string} and the price is smaller than current price plus BS point on the edit position page")
    public void the_user_fills_in_the_text_field_and_the_price_is_smaller_than_current_price_plus_BS_point_on_the_edit_position_page(String textFieldName, String direction) throws InterruptedException {
        appPoManager.getAppEditPositionPage().fillInTextField(textFieldName, direction, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol), -10);
    }

    @When("the user taps button {string} on the portfolio page")
    public void the_user_taps_button_on_the_portfolio_page(String buttonText) {
        appPoManager.getAppPortfolioPage().clickButton(buttonText);
    }

    @And("the user taps back button on the deposit page")
    public void the_user_taps_back_button_on_the_deposit_page() {
        appPoManager.getAppDepositPage().tapBack();
    }

    @And("the user taps back button on the withdraw page")
    public void the_user_taps_back_button_on_the_withdraw_page() {
        appPoManager.getAppWithdrawPage().tapBack();
    }

    @Then("the user lands on app portfolio page")
    public void the_user_lands_on_app_portfolio_page() {
        appPoManager.getAppPortfolioPage().waitUntilDisplayed();
    }

    @Then("the user sees the portfolio filtering page with correct items displayed")
    public void the_user_sees_the_portfolio_filtering_page_with_correct_items_displayed() {
        System.out.println(appPoManager.getAppPortfolioPage().getTitleAos());
    }

    @Then("the user sees heading {string} on the portfolio filtering page")
    public void the_user_sees_heading_on_the_portfolio_filtering_page(String title) {
        Assert.assertEquals(appPoManager.getAppPortfolioPage().getTitleAos(), title);
    }

    @Then("the user sees the product {string} is selected on the portfolio filtering page")
    public void the_user_sees_the_product_is_selected_on_the_portfolio_filtering_page(String product) {
        Assert.assertEquals(appPoManager.getAppPortfolioPage().getCheckedProduct(), product);
    }

    @When("the user taps filtering button on the portfolio page")
    public void the_user_taps_filtering_button_on_the_portfolio_page() {
        appPoManager.getAppPortfolioPage().tapFilteringButton();
    }

    @Then("the user sees option {string} under {string} session on the filtering page")
    public void the_user_sees_option_under_session_on_the_filtering_page(String option, String section) {
        // The same step checks any displayed option. The section list is not required to contain only that option.
        ArrayList<String> displayedOptions = new ArrayList<>(
                appPoManager.getAppPortfolioPage().optionLabelsUnderSection(section));
        boolean found = false;
        for (String displayed : displayedOptions) {
            if (displayed != null && displayed.equals(option)) {
                found = true;
                break;
            }
        }
        Assert.assertTrue(found,
                "Expected [" + option + "] under " + section + " but saw " + displayedOptions);
    }

    @Then("the user sees option {string} is selected under {string} session on the filtering page")
    public void the_user_sees_option_is_selected_under_session_on_the_filtering_page(String option, String section) {
        String selected = appPoManager.getAppPortfolioPage().selectedOptionUnderSection(section);
        Assert.assertEquals(selected, option,
                "Expected selected option [" + option + "] under " + section + " but saw " + selected);
    }

    @And("the user taps back button on the portfolio filtering page")
    public void the_user_taps_back_button_on_the_portfolio_filtering_page() {
        appPoManager.getAppPortfolioPage().tapBack();
    }

    @And("the user taps option {string} under {string} session on the filtering page")
    public void the_user_taps_option_under_session_on_the_filtering_page(String option, String section) {
        appPoManager.getAppPortfolioPage().tapOptionUnderSection(section, option);
    }

    @And("the user taps button {string} on the filtering page")
    public void the_user_taps_button_on_the_filtering_page(String buttonName) {
        appPoManager.getAppPortfolioPage().tapFilteringButtonNamed(buttonName);
    }

    @Then("the user sees the transaction history matched with the selected option on the portfolio page")
    public void the_user_sees_the_transaction_history_matched_with_the_selected_option_on_the_portfolio_page() {
        appPoManager.getAppPortfolioPage().assertVisibleHistoryMatchesSelectedOption();
    }

    @And("the user taps filtering button on the portfolio pending order tab")
    public void the_user_taps_filtering_button_on_the_portfolio_pending_order_tab() {
        appPoManager.getAppPortfolioPage().tapFilteringButton();
    }

    @Then("the user sees the transaction history matched with the selected option on the portfolio pending order tab")
    public void the_user_sees_the_transaction_history_matched_with_the_selected_option_on_the_portfolio_pending_order_tab() {
        appPoManager.getAppPortfolioPage().assertVisiblePendingOrdersMatchSelectedOption();
        appPoManager.getAppPortfolioPage().cancelCreatedPendingOrder();
    }

    @Then("the user sees {string} tab is selected on the portfolio page")
    public void the_user_sees_tab_is_selected_on_the_portfolio_page(String tabName) {
        Assert.assertTrue(appPoManager.getAppPortfolioPage().tabIsSelected(tabName));
    }

    @Then("the user sees a full volume lot size on the app close position page")
    public void the_user_sees_a_full_volume_lot_size_on_the_app_close_position_page() {
        Assert.assertEquals(appPoManager.getAppClosePositionPage().getEditFieldVal(), appPoManager.getAppInstrumentDetailsPage().getValidationValue("Volume"));
        appPoManager.getAppTradeView().closePosition();
    }

    @When("the user taps button {string} on the close position page")
    public void the_user_taps_button_on_the_close_position_page(String btnName) {
        appPoManager.getAppClosePositionPage().clickBtn(btnName);
    }

    @Then("the user sees the lots value is decreased by default step size on the close position page")
    public void the_user_sees_the_lots_value_is_decreased_by_default_step_size_on_the_close_position_page() throws InterruptedException {
        Assert.assertEquals(appPoManager.getAppClosePositionPage().getEditFieldVal(),
                lotsAfterStep(AppClosePositionPage.lotsBeforeAdjust,
                        tradeSymbolConfig.getStepSize(), -1));
        appPoManager.getAppTradeView().closePosition();
    }

    @Then("the user sees the lots value is increased by default step size on the close position page")
    public void the_user_sees_the_lots_value_is_increased_by_default_step_size_on_the_close_position_page() throws InterruptedException {
        Assert.assertEquals(appPoManager.getAppClosePositionPage().getEditFieldVal(), appPoManager.getAppInstrumentDetailsPage().getValidationValue("Volume"));
        appPoManager.getAppTradeView().closePosition();
    }

    @And("the user edit the lot size which is smaller than the current lot size on the close position page")
    public void the_user_edit_the_lot_size_which_is_smaller_than_the_current_lot_size_on_the_close_position_page() {
        appPoManager.getAppClosePositionPage().editLotSizeSmallerThanCurrent(
                tradeSymbolConfig.getStepSize(productEntity),
                tradeSymbolConfig.getMinLotSize(AppMarketsPage.tradeSymbol));
        String displayed = appPoManager.getAppClosePositionPage().getEditFieldVal();
        String original = AppClosePositionPage.originalLots;
        String partial = AppClosePositionPage.partialCloseLots;
        Assert.assertNotNull(displayed, "Displayed close lots were missing");
        Assert.assertFalse(displayed.isBlank(), "Displayed close lots were blank");
        Assert.assertNotNull(original, "Original close lots were missing");
        Assert.assertFalse(original.isBlank(), "Original close lots were blank");
        Assert.assertNotNull(partial, "Partial close lots were missing");
        Assert.assertFalse(partial.isBlank(), "Partial close lots were blank");
        Assert.assertTrue(
                new BigDecimal(displayed.trim()).compareTo(new BigDecimal(original.trim())) < 0,
                "Displayed close lots " + displayed + " were not strictly smaller than " + original);
        Assert.assertTrue(
                new BigDecimal(displayed.trim()).compareTo(new BigDecimal(partial.trim())) == 0,
                "Displayed close lots " + displayed + " did not equal partial close lots " + partial);
    }

    @And("the user sees correct lot size of the partially closed position on the position tab of app trade view")
    public void the_user_sees_correct_lot_size_of_the_partially_closed_position_on_the_position_tab_of_app_trade_view() {
        String expected = appPoManager.getAppClosePositionPage().remainingOpenLots();
        String displayed = appPoManager.getAppTradeView().openPositionVolume(
                AppMarketsPage.tradeSymbol, AppTradeView.selectedDirection);
        Assert.assertNotNull(displayed, "Displayed remaining open lot was missing");
        Assert.assertFalse(displayed.isBlank(), "Displayed remaining open lot was blank");
        Assert.assertNotNull(expected, "Expected remaining open lot was missing");
        Assert.assertFalse(expected.isBlank(), "Expected remaining open lot was blank");
        Assert.assertEquals(displayed, expected);
        appPoManager.getAppTradeView().closePosition();
    }

    private String lotsAfterStep(String currentLots, String stepSize, int direction) {
        return new BigDecimal(currentLots.trim())
                .add(new BigDecimal(stepSize.trim()).multiply(BigDecimal.valueOf(direction)))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    @And("the user places a TPSL pending order with direction {string} and order type {string} on the instrument details page")
    public void the_user_places_a_TPSL_pending_order_with_direction_and_order_type_on_the_instrument_details_page(String direction, String orderType) throws IOException, InterruptedException {
        tradeRecord.placeTPSLPendingOrder(direction, orderType, tradeSymbolConfig);
    }

    @And("the user edit price type {string} of the pending order on the modify order page")
    public void the_user_edit_price_type_of_the_pending_order_on_the_modify_order_page(String priceType) {
        appPoManager.getAppModifyOrderPage().editTextField(priceType, AppTradeView.selectedDirection, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol), 10);
    }

    @And("the user taps button {string} on the modify order page")
    public void the_user_taps_button_on_the_modify_order_page(String buttonName) {
        appPoManager.getAppModifyOrderPage().tapsButton(buttonName);
    }

    @And("the user scrolls down the modify order page")
    public void the_user_scrolls_down_the_modify_order_page() {
        appPoManager.getAppModifyOrderPage().scrollDown();
    }

    @And("the user switches on take profit and stop loss on the modify order page")
    public void the_user_switches_on_take_profit_and_stop_loss_on_the_modify_order_page() {
        appPoManager.getAppModifyOrderPage().switchOnTakeProfitAndStopLoss();
    }

    @And("the user switches off take profit and stop loss on the modify order page")
    public void the_user_switches_off_take_profit_and_stop_loss_on_the_modify_order_page() {
        appPoManager.getAppModifyOrderPage().switchOffTakeProfitAndStopLoss();
    }

    @Then("the user sees that the Take Profit and Stop Loss toggles are turned {string} on the modify order page")
    public void the_user_sees_that_the_Take_Profit_and_Stop_Loss_toggles_are_turned_on_the_modify_order_page(String toggleState) {
        boolean turnedOn = appPoManager.getAppModifyOrderPage().isTakeProfitStopLossOn();
        if (toggleState.equalsIgnoreCase("on")) {
            Assert.assertTrue(turnedOn, "Take Profit and Stop Loss toggle was off on the modify order page");
        } else {
            Assert.assertFalse(turnedOn, "Take Profit and Stop Loss toggle was on on the modify order page");
        }
        appPoManager.getAppModifyOrderPage().tapBack();
        appPoManager.getAppTradeView().cancelOrder();
    }

    @Then("the user sees the value {string} is edited on the pending order details page")
    public void the_user_sees_the_value_is_edited_on_the_pending_order_details_page(String value) throws InterruptedException {
        Assert.assertEquals(appPoManager.getAppTradeView().getDetailValue(value,tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol)), AppModifyOrderPage.editPrice);
        appPoManager.getAppTradeView().cancelPendingOrderInDetail();
    }

    @And("the user edit price type {string} of the pending order without acceptable range on the modify order page")
    public void the_user_edit_price_type_of_the_pending_order_without_acceptable_range_on_the_modify_order_page(String priceType) {
        appPoManager.getAppModifyOrderPage().editTextField(priceType, AppTradeView.selectedDirection, tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol), -50);
    }

    @Then("the user sees an error message {string} is displayed on the modify order page")
    public void the_user_sees_an_error_message_is_displayed_on_the_modify_order_page(String errorMsg) throws InterruptedException {
        Assert.assertTrue(appPoManager.getAppModifyOrderPage().getTextMessage(errorMsg));
        appPoManager.getAppModifyOrderPage().tapBack();
        appPoManager.getAppTradeView().cancelOrder();
    }

    @When("the user selects tab {string} on the portfolio page")
    public void the_user_selects_tab_on_the_portfolio_page(String tabName) {
        appPoManager.getAppPortfolioPage().selectTab(tabName);
    }

    @And("the user taps {string} button of the record row on the portfolio page")
    public void the_user_taps_button_of_the_record_row_on_the_portfolio_page(String buttonName) throws InterruptedException {
        Thread.sleep(2000);
        appPoManager.getAppPortfolioPage().tapButtonOnRow(buttonName);
    }

    @Then("the user sees {string} checkbox is unchecked on the confirmation pop up")
    public void the_user_sees_checkbox_is_unchecked_on_the_confirmation_pop_up(String checkboxLabel) throws InterruptedException {
        //appPoManager.getAppInstrumentDetailsPage().tapsButton(AppTradeView.selectedDirection);
        Thread.sleep(500);
        Assert.assertFalse(appPoManager.getAppInstrumentDetailsPage().getCheckboxStatus(checkboxLabel));
        appPoManager.getAppInstrumentDetailsPage().closeConfirmation();
    }

    @And("the user toggles off trade confirmation on the app setting page")
    public void the_user_toggles_off_trade_confirmation_on_the_app_setting_page() {
        tradeRecord.tradeSettingToggleOff();
    }

    @And("the user toggles on trade confirmation on the app setting page")
    public void the_user_toggles_on_trade_confirmation_on_the_app_setting_page() {
        tradeRecord.tradeSettingToggleOn();
    }

    @Then("the user back to new order creation page")
    public void the_user_back_to_new_order_creation_page() {
        Assert.assertTrue(appPoManager.getAppInstrumentDetailsPage().getTpslToggleStatus());
    }

    @Then("the user sees close position page")
    public void the_user_sees_close_position_page() {
        Assert.assertTrue(appPoManager.getAppClosePositionPage().getHeader());
        appPoManager.getAppTradeView().closePosition();
    }

    @Then("the user sees edit position page")
    public void the_user_sees_edit_position_page() throws InterruptedException {
        Thread.sleep(500);
        Assert.assertTrue(appPoManager.getAppEditPositionPage().getHeader());
        appPoManager.getAppTradeView().closePosition();
    }

    @And("the user taps button {string} on the confirmation pop up of edit position page")
    public void the_user_taps_button_on_the_confirmation_pop_up_of_edit_position_page(String btnName) throws InterruptedException {
        // EGM edit confirmation has no Target row. Closing x dismisses the dialogue and does not submit Edit Position.
        if (btnName != null
                && (btnName.equalsIgnoreCase("x") || btnName.equalsIgnoreCase("Cross"))
                && "EGM".equalsIgnoreCase(BaseTest.productEntity)) {
            appPoManager.getAppInstrumentDetailsPage().closeConfirmation();
            return;
        }
        appPoManager.getAppInstrumentDetailsPage().getExecutedPrice();
        appPoManager.getAppEditPositionPage().tapButtonOnDialogue(btnName);
    }

    @And("the user taps button {string} on the confirmation pop up of modify order page")
    public void the_user_taps_button_on_the_confirmation_pop_up_of_modify_order_page(String btnName) {
        // EGM modify confirmation close is the header x. Closing it dismisses the dialogue and does not submit Modify Order.
        if (btnName != null
                && (btnName.equalsIgnoreCase("x") || btnName.equalsIgnoreCase("Cross"))
                && "EGM".equalsIgnoreCase(BaseTest.productEntity)) {
            appPoManager.getAppInstrumentDetailsPage().closeConfirmation();
            return;
        }
        appPoManager.getAppModifyOrderPage().tapButtonOnDialogue(btnName);
    }

    @Then("the user sees {string} page")
    public void the_user_sees_page(String pageName) {
        switch (pageName) {
            case "Edit Position" -> {
                Assert.assertTrue(appPoManager.getAppEditPositionPage().getHeader());
                appPoManager.getAppTradeView().closePosition();
            }
            case "Close Position" -> {
                Assert.assertTrue(appPoManager.getAppClosePositionPage().getHeader());
                appPoManager.getAppTradeView().closePosition();
            }
            case "Modify Order" -> {
                Assert.assertTrue(appPoManager.getAppModifyOrderPage().getHeader());
                appPoManager.getAppTradeView().cancelOrder();
            }
        }
    }

    @When("the user taps symbol {string} on the app markets page")
    public void the_user_taps_symbol_on_the_app_markets_page(String symbol) {
        appPoManager.getAppMarketsPage().tapSymbol(symbol);
    }

    @Then("the user sees correct value {string} on the confirmation pop up of close position page")
    public void the_user_sees_correct_value_on_the_confirmation_pop_up_of_close_position_page(String label) {
        Assert.assertEquals(appPoManager.getAppClosePositionPage().getDetailValue(label),
                appPoManager.getAppClosePositionPage().getFloatingPnL(tradeSymbolConfig.getContractSize(AppMarketsPage.tradeSymbol)));
        appPoManager.getAppClosePositionPage().confirmPositionClose();
    }

    @And("the initial margin is set to zero")
    public void the_initial_margin_is_set_to_zero() {
        TradeSymbolConfig.isInitialMarginZero = true;
    }

    @Then("the user sees correct value {string} on the position details page")
    public void the_user_sees_correct_value_on_the_position_details_page(String valueName) throws InterruptedException {
        if (valueName.equalsIgnoreCase("Contract Value")) {
            Assert.assertEquals(appPoManager.getAppPositionDetailsPage().getDetailValue(valueName),
                    appPoManager.getAppPositionDetailsPage().getContractValue(tradeSymbolConfig.getContractSize(AppMarketsPage.tradeSymbol)));
        } else if (valueName.equalsIgnoreCase("Initial Margin")) {
            assertPositionDetailsInitialMargin();
        } else {
            Assert.assertEquals(appPoManager.getAppPositionDetailsPage().getDetailValue(valueName),
                    appPoManager.getAppPositionDetailsPage().getValidationValue(valueName));
        }
        appPoManager.getAppTradeView().closePositionInDetails();
    }

    @Then("the user sees correct value {string} on the close position details page")
    public void the_user_sees_correct_value_on_the_close_position_details_page(String valueName) {
        String displayed = appPoManager.getAppPositionDetailsPage().getDetailValue(valueName);
        // Close history contract value is Close Price times volume times contract size.
        String expected = "Contract Value".equalsIgnoreCase(valueName)
                ? appPoManager.getAppPositionDetailsPage().getContractValue(
                        tradeSymbolConfig.getContractSize(AppMarketsPage.tradeSymbol))
                : appPoManager.getAppPositionDetailsPage().getCloseHistoryValidationValue(valueName);
        Assert.assertNotNull(displayed, "Displayed " + valueName + " was missing on the close position details page");
        Assert.assertFalse(displayed.isBlank(), "Displayed " + valueName + " was blank on the close position details page");
        Assert.assertNotNull(expected, "No expected " + valueName + " for the close position details page");
        Assert.assertFalse(expected.isBlank(), "Expected " + valueName + " was blank");
        Assert.assertEquals(displayed, expected);
    }

    // EIEHK XAUUSD and XAGUSD initial margin is a percentage of contract value.
    // Other entities, and EIEHK symbols without a rate, keep lot size times the configured initial margin.
    private void assertPositionDetailsInitialMargin() {
        String symbol = AppMarketsPage.tradeSymbol;
        if (productEntity != null && productEntity.equalsIgnoreCase("EIEHK")) {
            String contractValue = appPoManager.getAppPositionDetailsPage()
                    .getContractValue(tradeSymbolConfig.getContractSize(symbol));
            String expectedMargin = tradeSymbolConfig.calculateEiehkInitialMargin(symbol, contractValue);
            if (expectedMargin != null) {
                String displayedMargin = appPoManager.getAppPositionDetailsPage().getDetailValue("Initial Margin");
                System.out.println("EIEHK initial margin from contract value " + contractValue + ": " + expectedMargin);
                Assert.assertEquals(scaleAmount(displayedMargin), expectedMargin);
                return;
            }
        }
        Assert.assertEquals(appPoManager.getAppPositionDetailsPage().getDefaultInitialMargin(),
                String.format("%.2f", Float.parseFloat(String.valueOf(tradeSymbolConfig.getInitialMargin(symbol)))));
    }

    // EIEHK XAUUSD and XAGUSD estimated margin is a percentage of the pending-order contract value.
    // Other entities, and EIEHK symbols without a rate, keep lot size times the configured initial margin.
    private void assertPendingOrderEstimatedMargin() {
        String symbol = AppMarketsPage.tradeSymbol;
        if (productEntity != null && productEntity.equalsIgnoreCase("EIEHK")) {
            String contractValue = appPoManager.getAppPendingOrderDetailsPage()
                    .getContractValue(tradeSymbolConfig.getContractSize(symbol));
            String expectedMargin = tradeSymbolConfig.calculateEiehkInitialMargin(symbol, contractValue);
            if (expectedMargin != null) {
                String displayedMargin = appPoManager.getAppPendingOrderDetailsPage().getDetailValue("Estimated Margin");
                System.out.println("EIEHK estimated margin from contract value " + contractValue + ": " + expectedMargin);
                Assert.assertEquals(scaleAmount(displayedMargin), expectedMargin);
                return;
            }
        }
        Assert.assertEquals(appPoManager.getAppPendingOrderDetailsPage().getDetailValue("Estimated Margin"),
                String.format("%.2f", Float.parseFloat(appPoManager.getAppPendingOrderDetailsPage().getEstimatedMarin(
                        tradeSymbolConfig.getInitialMargin(symbol),
                        tradeSymbolConfig.getContractSize(symbol)))));
    }

    private void assertTakeProfitAndStopLossPrice(){
        Assert.assertEquals(appPoManager.getAppPendingOrderDetailsPage().getDetailValue("Stop Loss Price"),
                appPoManager.getAppPendingOrderDetailsPage().getValidationValue("Stop Loss Price"));
        Assert.assertEquals(appPoManager.getAppPendingOrderDetailsPage().getDetailValue("Take Profit Price"),
                appPoManager.getAppPendingOrderDetailsPage().getValidationValue("Take Profit Price"));
    }

    private String scaleAmount(String amount) {
        return new BigDecimal(amount.trim().replace(",", ""))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    @And("the user places a pending order with direction {string} and order type {string} symbol {string} on the instrument details page")
    public void the_user_places_a_pending_order_with_direction_and_order_type_symbol_on_the_instrument_details_page(String direction, String orderType, String symbol) throws IOException, InterruptedException {
        tradeRecord.placePendingOrder(direction, orderType, tradeSymbolConfig, symbol);
    }

    @Then("the user sees correct value {string} on the pending order details page")
    public void the_user_sees_correct_value_on_the_pending_order_details_page(String valueName) throws InterruptedException {
        if (valueName.equalsIgnoreCase("Contract Value")) {
            Assert.assertEquals(appPoManager.getAppPendingOrderDetailsPage().getDetailValue(valueName),
                    appPoManager.getAppPendingOrderDetailsPage().getContractValue(tradeSymbolConfig.getContractSize(AppMarketsPage.tradeSymbol)));
        } else if (valueName.equalsIgnoreCase("Initial Margin")) {
            Assert.assertEquals(appPoManager.getAppPositionDetailsPage().getDefaultInitialMargin(),
                    String.format("%.2f", Float.parseFloat(String.valueOf(tradeSymbolConfig.getInitialMargin(AppMarketsPage.tradeSymbol)))));
        } else if (valueName.equalsIgnoreCase("Estimated Margin")) {
            assertPendingOrderEstimatedMargin();
        } else if (valueName.equalsIgnoreCase("TP/SL")) {
            assertTakeProfitAndStopLossPrice();
        }
        else {
            Assert.assertEquals(appPoManager.getAppPendingOrderDetailsPage().getDetailValue(valueName),
                    appPoManager.getAppPendingOrderDetailsPage().getValidationValue(valueName));
        }
        appPoManager.getAppTradeView().cancelPendingOrderInDetail();
    }

    @Then("the user sees limit order values are displayed correctly with the user input value on the pending order details page")
    public void the_user_sees_limit_order_values_are_displayed_correctly_with_the_user_input_value_on_the_pending_order_details_page() {
        AppPendingOrderDetailsPage details = appPoManager.getAppPendingOrderDetailsPage();
        assertPendingOrderUserInput(details, "Direction", details.getValidationValue("Direction"));
        assertPendingOrderUserInput(details, "Order Type", details.getValidationValue("Order Type"));
        assertPendingOrderUserInput(details, "Volume", details.getValidationValue("Volume"));
        assertPendingOrderUserInput(details, "Target Price", details.getValidationValue("Target Price"));
        // placePendingOrder does not select a chip. The app default validity is Today.
        assertPendingOrderUserInput(details, "Validity", "Today");
        appPoManager.getAppTradeView().cancelPendingOrderInDetail();
    }

    private void assertPendingOrderUserInput(AppPendingOrderDetailsPage details, String label, String expected) {
        String displayed = details.getDetailValue(label);
        Assert.assertNotNull(displayed, label + " was missing on the pending order details page");
        Assert.assertFalse(displayed.isBlank(), label + " was blank on the pending order details page");
        Assert.assertNotNull(expected, label + " expected value was not captured from the order input");
        Assert.assertFalse(expected.isBlank(), label + " expected value was blank");
        String symbolDecimal = tradeSymbolConfig.getDecimalPlace(AppMarketsPage.tradeSymbol);
        Assert.assertEquals(
                details.comparableUserInput(label, displayed, symbolDecimal),
                details.comparableUserInput(label, expected, symbolDecimal),
                label + " on the pending order details page"
        );
    }

    @Then("the user sees the open position date is displayed as correct format on the open position tab")
    public void the_user_sees_the_open_position_date_is_displayed_as_correct_format_on_the_open_position_tab() throws InterruptedException {
        Assert.assertTrue(appPoManager.getAppTradeView().isOpenPositionDateValid());
        appPoManager.getAppTradeView().closePosition();
    }

    @And("the user taps back button on the app trade view")
    public void the_user_taps_back_button_on_the_app_trade_view() {
        appPoManager.getAppTradeView().leaveTradeView();
    }

    @When("the user taps {string} cta button of open position on the watchlist details page")
    public void the_user_taps_cta_button_of_open_position_on_the_watchlist_details_page(String buttonName) {
        appPoManager.getAppWatchlistDetailsPage().tapOpenPositionCta(buttonName);
    }

    @Then("the user sees confirmation dialogue on the portfolio page")
    public void the_user_sees_confirmation_dialogue_on_the_portfolio_page() {
        Assert.assertTrue(appPoManager.getAppPortfolioPage().confirmationDialogueIsDisplayed());
        appPoManager.getAppPortfolioPage().tapButtonOnPortfolioPage("Cancel Order");
    }

    @Then("the user sees the open position date is displayed as correct format on the position details page")
    public void the_user_sees_the_open_position_date_is_displayed_as_correct_format_on_the_position_details_page() throws InterruptedException {
        Assert.assertTrue(appPoManager.getAppPositionDetailsPage().isOpenPositionDateValid());
        appPoManager.getAppTradeView().closePositionInDetails();
    }

    @Then("the user sees the last update time is displayed as correct format on the portfolio page")
    public void the_user_sees_the_last_update_time_is_displayed_as_correct_format_on_the_portfolio_page() throws InterruptedException {
        Assert.assertTrue(appPoManager.getAppPortfolioPage().isPendingOrderDateValid());
        appPoManager.getAppPortfolioPage().cancelPendingOrder();
    }

    @Then("the user sees the value {string} is displayed correctly on the portfolio page")
    public void the_user_sees_the_value_is_displayed_correctly_on_the_portfolio_page(String value) {
        Assert.assertTrue(appPoManager.getAppPortfolioPage().isValueDisplayedCorrect(appPoManager.getAppPortfolioPage().getValidationValue(value)));
        appPoManager.getAppPortfolioPage().cancelPendingOrder();
    }

    @And("the user selects tab {string} on the app trade view")
    public void the_user_selects_tab_on_the_app_trade_view(String tabName) {
        appPoManager.getAppTradeView().selectTab(tabName);
    }

    @And("the total count of the positions is retrieved on the app trade view")
    public void the_total_count_of_the_positions_is_retrieved_on_the_app_trade_view() {
        AppTradeView.positionsCount = appPoManager.getAppTradeView().captureOpenPositionCount();
    }

    @And("the total count of the pending order is retrieved on the app trade view")
    public void the_total_count_of_the_pending_order_is_retrieved_on_the_app_trade_view() {
        AppTradeView.pendingOrdersCount = appPoManager.getAppTradeView().capturePendingOrderCount();
    }

    @And("the user selects list {string} on the app trade view")
    public void the_user_selects_list_pending_orders_on_the_app_trade_view(String listName) {
        appPoManager.getAppTradeView().selectList(listName);
    }

    @And("the user places a pending order with direction {string},validity {string} and order type {string} on the instrument details page")
    public void the_user_places_a_pending_order_with_direction_validity_and_order_type_on_the_instrument_details_page(String direction,String validity,String orderType) throws IOException, InterruptedException {
        tradeRecord.placePendingOrderWithValiditySelected(direction, orderType, tradeSymbolConfig,validity);
    }

    @Then("the user sees the lots value is decreased by default step size on the instrument details page")
    public void the_user_sees_the_lots_value_is_decreased_by_default_step_size_on_the_instrument_details_page() {
        assertLotSizeChangedByStep("Lots", -1);
    }

    @Then("the user sees the lots value is increased by default step size on the instrument details page")
    public void the_user_sees_the_lots_value_is_increased_by_default_step_size_on_the_instrument_details_page() {
        assertLotSizeChangedByStep("Lots", 1);
    }

    @Then("the user sees the value {string} is decreased by the step size on the instrument details page")
    public void the_user_sees_the_value_is_decreased_by_the_step_size_on_the_instrument_details_page(String fieldName) {
        assertLotSizeChangedByStep(fieldName, -1);
    }

    @Then("the user sees the value {string} is increased by the step size on the instrument details page")
    public void the_user_sees_the_value_is_increased_by_the_step_size_on_the_instrument_details_page(String fieldName) {
        assertLotSizeChangedByStep(fieldName, 1);
    }

    @Then("the user sees an open position record on the portfolio history list")
    public void the_user_sees_an_open_position_record_on_the_portfolio_history_list() {
        Assert.assertTrue(
                appPoManager.getAppPortfolioPage().historyPositionRecordVisible("Open"),
                "Open position history record was not shown for " + AppMarketsPage.tradeSymbol);
    }

    @And("the user sees a close position record on the portfolio history list")
    public void the_user_sees_a_close_position_record_on_the_portfolio_history_list() {
        Assert.assertTrue(
                appPoManager.getAppPortfolioPage().historyPositionRecordVisible("Close"),
                "Close position history record was not shown for " + AppMarketsPage.tradeSymbol);
    }

    @Then("the user sees transaction record item {string} on the portfolio history list")
    public void the_user_sees_transaction_record_item_on_the_portfolio_history_list(String item) {
        boolean shown = appPoManager.getAppPortfolioPage().historyTransactionItemDisplayed(item);
        String detail = appPoManager.getAppPortfolioPage().lastHistoryTransactionDetail();
        String message = item + " was not shown on the portfolio history record for " + AppMarketsPage.tradeSymbol;
        if (detail != null && !detail.isBlank()) {
            message = message + ". " + detail;
        }
        Assert.assertTrue(shown, message);
    }

    @Then("the user sees transaction record item {string} on the portfolio history list and closes the open position")
    public void the_user_sees_transaction_record_item_on_the_portfolio_history_list_and_closes_the_open_position(String item) {
        boolean shown = appPoManager.getAppPortfolioPage().historyTransactionItemDisplayed(item);
        String detail = appPoManager.getAppPortfolioPage().lastHistoryTransactionDetail();
        String message = item + " was not shown on the portfolio history record for " + AppMarketsPage.tradeSymbol;
        if (detail != null && !detail.isBlank()) {
            message = message + ". " + detail;
        }
        Assert.assertTrue(shown, message);
        AppPortfolioPage portfolio = appPoManager.getAppPortfolioPage();
        portfolio.selectTab("Open Positions");
        if (!openPositionsTabSelected(portfolio)) {
            portfolio.selectTab("Open Positions");
        }
        Assert.assertTrue(
                openPositionsTabSelected(portfolio),
                "Open Positions tab was not selected before closing the position for " + AppMarketsPage.tradeSymbol);
        appPoManager.getAppTradeView().closePosition();
    }

    // Portfolio stays on History after the direction check. Select Open Positions before close.
    private boolean openPositionsTabSelected(AppPortfolioPage portfolio) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> portfolio.tabIsSelected("Open Positions"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Then("the user sees transaction record item {string} is {string} on the portfolio history list")
    public void the_user_sees_transaction_record_item_is_on_the_portfolio_history_list(String item, String expected) {
        Assert.assertTrue(
                appPoManager.getAppPortfolioPage().historyTransactionItemEquals(item, expected),
                item + " was not '" + expected + "' on the portfolio history record for " + AppMarketsPage.tradeSymbol);
    }

    @Then("the user sees the transaction time format is correct on the portfolio history list")
    public void the_user_sees_the_transaction_time_format_is_correct_on_the_portfolio_history_list() {
        boolean valid = appPoManager.getAppPortfolioPage().historyTransactionTimeFormatValid();
        String detail = appPoManager.getAppPortfolioPage().lastHistoryTransactionDetail();
        String message = "Transaction time format was not correct on the portfolio history record for "
                + AppMarketsPage.tradeSymbol;
        if (detail != null && !detail.isBlank()) {
            message = message + ". " + detail;
        }
        Assert.assertTrue(valid, message);
    }

    @When("the user taps the search button on the markets page")
    public void the_user_taps_the_search_button_on_the_markets_page() {
        appPoManager.getAppMarketsPage().tapSearchButton();
    }

    @And("the user fills in the search field with value {string} on the markets page")
    public void the_user_fills_in_the_search_field_with_value_on_the_markets_page(String value) {
        appPoManager.getAppMarketsPage().fillSearchField(value);
    }

    @Then("the user sees the symbol {string} in the markets search results")
    public void the_user_sees_the_symbol_in_the_markets_search_results(String symbol) {
        Assert.assertEquals(appPoManager.getAppMarketsPage().searchFieldValue(), symbol);
        Assert.assertTrue(
                appPoManager.getAppMarketsPage().searchResultRowIsVisible(symbol),
                "Symbol row was not visible in the markets search results: " + symbol);
        Assert.assertFalse(
                appPoManager.getAppMarketsPage().instrumentTicketIsVisible(),
                "Search opened the instrument ticket instead of staying on the search results");
    }

    private void assertLotSizeChangedByStep(String fieldName, int direction) {
        String displayedValue = appPoManager.getAppInstrumentDetailsPage().getInputFieldValue(fieldName);
        String capturedValue = appPoManager.getAppInstrumentDetailsPage().getValidationValue(fieldName);
        Assert.assertNotNull(displayedValue, "Displayed " + fieldName + " was missing");
        Assert.assertFalse(displayedValue.isBlank(), "Displayed " + fieldName + " was blank");
        Assert.assertNotNull(capturedValue, "Captured " + fieldName + " was missing");
        Assert.assertFalse(capturedValue.isBlank(), "Captured " + fieldName + " was blank");
        Assert.assertEquals(
                displayedValue,
                lotsAfterStep(capturedValue, tradeSymbolConfig.getStepSize(), direction)
        );
    }
}
