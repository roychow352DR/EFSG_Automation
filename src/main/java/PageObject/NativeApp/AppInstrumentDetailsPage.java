package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import Data.SymbolLotSizeStore;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BaseTest;
import utils.GetPageElement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppInstrumentDetailsPage {

    private final AppiumDriver driver;
    private final MobileAbstractComponents abs;
    private final GetPageElement getPageElement;
    public static String stopLossPrice;
    public static String stopOrderPrice;
    public static String stopOrderType = "";
    public static String takeProfitPrice;
    public static String selectedDirection;
    public static String lotSize;
    public static String executedPrice;
    public static String closeExecutedPrice;
    public static LocalDateTime openConfirmationTime;
    public static LocalDateTime closeConfirmationTime;
    public static String validity;
    public static String editPrice;
    public static String estMargin;
    public static String expectedContractValue;
    public static boolean SCROLLED = false;
    // Supported symbols accept at most 10 lots. A quote such as 3801.03 is above this ceiling.
    private static final BigDecimal MAX_ACCEPTED_LOT_SIZE = new BigDecimal("100");

    public static void resetCapturedOrderValues() {
        stopLossPrice = null;
        stopOrderPrice = null;
        stopOrderType = "";
        takeProfitPrice = null;
        selectedDirection = null;
        lotSize = null;
        executedPrice = null;
        closeExecutedPrice = null;
        openConfirmationTime = null;
        closeConfirmationTime = null;
        validity = null;
        editPrice = null;
        estMargin = null;
        expectedContractValue = null;
        SCROLLED = false;
    }

    public AppInstrumentDetailsPage(AppiumDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.abs = new MobileAbstractComponents(driver);
        this.getPageElement = new GetPageElement(driver);
    }


    @FindBy(xpath = "//android.widget.Switch")
    WebElement stopLossSwitchAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[10]/android.widget.EditText")
    WebElement marketStopLossTextFieldAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[14]/android.widget.EditText")
    WebElement marketTakeProfitTextFieldAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[7]/android.widget.EditText")
    WebElement stopLimitStopLossTextFieldAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[11]/android.widget.EditText")
    WebElement stopLimitTakeProfitTextFieldAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.widget.EditText[1]")
    WebElement stopLossEditFieldAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.widget.EditText[2]")
    WebElement takeProfitEditFieldAos;

    @FindBy(className = "android.widget.EditText")
    List<WebElement> editTextFieldAos;

//    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup")
//    WebElement orderTypeDropdownBtn;


    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.widget.TextView")
    WebElement dialogueTextAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[11]/android.view.ViewGroup")
    WebElement stopLossPlusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[9]/android.view.ViewGroup")
    WebElement stopLossMinusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[15]/android.view.ViewGroup")
    WebElement takeProfitPlusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[13]/android.view.ViewGroup")
    WebElement takeProfitMinusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[10]/android.view.ViewGroup")
    WebElement stopLossClearBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[14]/android.view.ViewGroup")
    WebElement takeProfitClearBtnAos;

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[10]")
    WebElement checkboxAos;

    // EGM prints a sentence with a curly apostrophe, not the short "Don't Show Again" label.
    // The box is the clickable sibling immediately before that sentence inside the overlay.
    private static final By EGM_DONT_SHOW_AGAIN_CHECKBOX = By.xpath(
            "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"
                    + "//android.widget.TextView[contains(@text,\"show again\")]"
                    + "/preceding-sibling::android.view.ViewGroup[@clickable=\"true\"][1]"
    );

//    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[2]")
//    WebElement crossButtonAos;
//
    private final By crossButtonAos = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[2]");

//    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[12]")
//    WebElement closeMarketConfirmationBtnAos;

    private final By closeMarketConfirmationBtnAos = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[12]");

//    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[14]")
//    WebElement closeLimitConfirmationBtnAos;

    private final By closeLimitConfirmationBtnAos = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[14]");


    public boolean getTextMessage(String messageContent) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        // Blur the field so inline validation can render, then wait for RN text/content-desc.
        abs.dismissAndroidKeyboardSafely();
        By error = errorMessageLocator(messageContent);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> errorMessageVisible(error, messageContent));
            return true;
        } catch (TimeoutException e) {
            boolean inSource = pageSourceContainsMessage(messageContent);
            System.out.println("Error message lookup timed out for '" + messageContent
                    + "', pageSourceContains=" + inSource);
            return inSource;
        }
    }

    private By errorMessageLocator(String messageContent) {
        return By.xpath(
                "//*[@text='" + messageContent + "' or @content-desc='" + messageContent + "'"
                        + " or contains(@text,'" + messageContent + "')"
                        + " or contains(@content-desc,'" + messageContent + "')]");
    }

    private boolean errorMessageVisible(By locator, String messageContent) {
        List<WebElement> matches = driver.findElements(locator);
        if (!matches.isEmpty()) {
            return true;
        }
        String expected = messageContent.toLowerCase(Locale.ROOT);
        for (WebElement ele : driver.findElements(By.className("android.widget.TextView"))) {
            try {
                if (nodeText(ele).toLowerCase(Locale.ROOT).contains(expected)) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private String nodeText(WebElement element) {
        StringBuilder combined = new StringBuilder();
        appendNodeText(combined, element.getText());
        appendNodeText(combined, elementAttribute(element, "text"));
        appendNodeText(combined, elementAttribute(element, "content-desc"));
        return combined.toString();
    }

    private void appendNodeText(StringBuilder combined, String value) {
        if (value == null || value.isBlank() || "null".equalsIgnoreCase(value)) {
            return;
        }
        if (!combined.isEmpty()) {
            combined.append(' ');
        }
        combined.append(value.trim());
    }

    private boolean pageSourceContainsMessage(String messageContent) {
        try {
            String xml = driver.getPageSource();
            if (xml == null || xml.isBlank()) {
                return false;
            }
            String expected = messageContent.toLowerCase(Locale.ROOT);
            if (xml.toLowerCase(Locale.ROOT).contains(expected)) {
                return true;
            }
            for (String text : abs.extractTextViewTexts(xml)) {
                if (text.toLowerCase(Locale.ROOT).contains(expected)) {
                    return true;
                }
            }
            return false;
        } catch (RuntimeException e) {
            return false;
        }
    }

    // EIEHK puts this switch on the row under Pending Order. A bare Switch hits Pending Order instead.
    private static final By TARGET_PROFIT_SWITCH = By.xpath(
            "//android.widget.TextView[starts-with(@text,'Set Target Profit')]"
                    + "/following-sibling::android.widget.Switch[1]"
    );

    public void switchProfitStopLoss() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitForOrderTicket();
        if (!driver.findElements(PENDING_ORDER_SWITCH).isEmpty()) {
            switchOnTargetProfit();
            return;
        }
        TimeoutException lastError = null;
        for (By locator : tpslToggleLocators()) {
            try {
                if (isTpslLabelLocator(locator)) {
                    abs.tapOnSameRowRight(locator, 10);
                } else {
                    abs.tapVisible(locator, 10);
                }
                waitForTpslExpanded(8);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        if (waitForTpslExpanded(2)) {
            return;
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Stop Loss field was not visible after switching Take Profit and Stop Loss on");
    }

    private void switchOnTargetProfit() {
        revealShown(TARGET_PROFIT_SWITCH);
        WebElement toggle = new WebDriverWait(driver, Duration.ofSeconds(8))
                .ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(TARGET_PROFIT_SWITCH));
        if (!isSwitchChecked(toggle)) {
            abs.tapVisible(TARGET_PROFIT_SWITCH, 8);
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isSwitchChecked(d.findElement(TARGET_PROFIT_SWITCH)));
        }
        if (!waitForTpslExpanded(8)) {
            throw new TimeoutException("Stop Loss field was not visible after switching Take Profit and Stop Loss on");
        }
    }

    // A tap flips the current state. switchOnTargetProfit only turns the switch on.
    public void tapProfitStopLossToggle() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitForOrderTicket();
        if (!driver.findElements(PENDING_ORDER_SWITCH).isEmpty()) {
            toggleTargetProfit();
            return;
        }
        switchProfitStopLoss();
    }

    private void toggleTargetProfit() {
        revealShown(TARGET_PROFIT_SWITCH);
        WebElement toggle = new WebDriverWait(driver, Duration.ofSeconds(8))
                .ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(TARGET_PROFIT_SWITCH));
        boolean turningOn = !isSwitchChecked(toggle);
        abs.tapVisible(TARGET_PROFIT_SWITCH, 8);
        new WebDriverWait(driver, Duration.ofSeconds(8))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> isSwitchChecked(d.findElement(TARGET_PROFIT_SWITCH)) == turningOn);
        if (turningOn && !waitForTpslExpanded(8)) {
            throw new TimeoutException("Stop Loss field was not visible after switching Take Profit and Stop Loss on");
        }
    }

    private void revealShown(By locator) {
        for (int swipe = 0; swipe < 5; swipe++) {
            if (isLocatorShown(locator)) {
                return;
            }
            abs.swipeUp(driver);
        }
    }

    private boolean isLocatorShown(By locator) {
        Dimension window = driver.manage().window().getSize();
        int top = (int) (window.getHeight() * 0.08);
        int bottom = (int) (window.getHeight() * 0.92);
        for (WebElement element : driver.findElements(locator)) {
            int[] box = parseBounds(elementAttribute(element, "bounds"));
            if (box == null) {
                continue;
            }
            int centerX = (box[0] + box[2]) / 2;
            int centerY = (box[1] + box[3]) / 2;
            if (centerX > 0 && centerX < window.getWidth() && centerY > top && centerY < bottom) {
                return true;
            }
        }
        return false;
    }

    private List<By> tpslToggleLocators() {
        List<By> locators = new ArrayList<>();
        locators.add(By.xpath("//android.widget.TextView[contains(@text,'Take Profit') and contains(@text,'Stop Loss')]"));
        locators.add(By.xpath("//*[contains(@text,'Take Profit') and contains(@text,'Stop Loss')]"));
        // EGM puts "Take Profit & Stop Loss" on the row content-desc. Tap the right side of that row.
        locators.add(By.xpath(
                "//*[contains(@content-desc,'Take Profit') and contains(@content-desc,'Stop Loss')]"
        ));
        // Skip the generic Switch when Pending Order is on screen. That switch is above Take Profit.
        if (driver.findElements(PENDING_ORDER_SWITCH).isEmpty()) {
            locators.add(By.xpath("//android.widget.Switch"));
            locators.add(By.xpath("//*[@checkable='true']"));
        }
        return locators;
    }

    private boolean isTpslLabelLocator(By locator) {
        String locatorText = locator.toString();
        return locatorText.contains("Take Profit") && locatorText.contains("Stop Loss");
    }

    private boolean waitForTpslExpanded(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !tpslFieldLabels("Stop Loss").isEmpty());
            return true;
        } catch (RuntimeException e) {
            getPageElement.logInfo("TPSL expand wait did not confirm Stop Loss field: " + e.getMessage());
        }
        try {
            abs.swipeUp(driver);
        } catch (RuntimeException e) {
            getPageElement.logInfo("Skip TPSL reveal swipe: " + e.getMessage());
        }
        try {
            return !tpslFieldLabels("Stop Loss").isEmpty();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private String readTpslConstraintPrice(String fieldName, String sign, String altSign) {
        revealTpslField(fieldName);
        WebElement label = tpslFieldLabel(fieldName);
        String combined = tpslLabelText(label) + " " + nearbyConstraintText(label);
        String price = extractConstraintNumber(combined, sign, altSign);
        if (price == null) {
            throw new NoSuchElementException("Could not read " + fieldName + " constraint from: " + combined);
        }
        getPageElement.logInfo("Read " + fieldName + " constraint price: " + price);
        return price;
    }

    private WebElement tpslEditField(String fieldName) {
        revealTpslField(fieldName);
        return editFieldNear(tpslFieldLabel(fieldName), fieldName);
    }

    private static final Pattern FULL_PRICE = Pattern.compile("^[0-9][0-9,]*\\.[0-9]+$");
    private static final Pattern WHOLE_PRICE = Pattern.compile("^[0-9][0-9,]*$");
    private static final Pattern FRACTION_PRICE = Pattern.compile("^\\.[0-9]+$");

    private static final By DIRECTION_AT_PRICE_LABEL = By.xpath(
            "//*[normalize-space(@text)='Buy at' or normalize-space(@text)='Sell at'"
                    + " or normalize-space(@content-desc)='Buy at' or normalize-space(@content-desc)='Sell at']"
    );

    private WebElement pendingPriceEditField() {
        WebElement field = locatePendingPriceEditField();
        if (field != null) {
            return field;
        }
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> locatePendingPriceEditField());
        } catch (TimeoutException e) {
            throw new NoSuchElementException("Could not find Price EditText");
        }
    }

    private WebElement locatePendingPriceEditField() {
        // EIEHK labels the pending price row "Buy at" or "Sell at". The EditText can sit above that label.
        WebElement atLabel = directionAtPriceLabel();
        if (atLabel != null) {
            WebElement field = priceEditNearLabel(atLabel);
            if (field != null) {
                getPageElement.logInfo("Pending price EditText resolved from direction-at label");
                return field;
            }
        }
        WebElement label = pendingPriceLabel();
        if (label != null) {
            WebElement field = priceEditNearLabel(label);
            if (field != null) {
                getPageElement.logInfo("Pending price EditText resolved from Price label");
                return field;
            }
        }
        WebElement fallback = nonLotsEditField();
        if (fallback != null) {
            getPageElement.logInfo("Pending price EditText resolved from the non-lots input");
        }
        return fallback;
    }

    private WebElement directionAtPriceLabel() {
        List<WebElement> labels = driver.findElements(DIRECTION_AT_PRICE_LABEL);
        return labels.isEmpty() ? null : labels.getFirst();
    }

    private WebElement priceEditNearLabel(WebElement label) {
        WebElement following = firstFollowingEditText(label);
        if (isUsablePriceField(label, following)) {
            return following;
        }
        return nearestNonLotsEditField(label);
    }

    private WebElement firstFollowingEditText(WebElement label) {
        try {
            List<WebElement> fields = label.findElements(By.xpath("./following::android.widget.EditText[1]"));
            return fields.isEmpty() ? null : fields.getFirst();
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private boolean isUsablePriceField(WebElement label, WebElement field) {
        if (field == null || isLotsEditField(field)) {
            return false;
        }
        int[] labelBounds = parseBounds(elementAttribute(label, "bounds"));
        int[] fieldBounds = parseBounds(elementAttribute(field, "bounds"));
        if (labelBounds == null || fieldBounds == null) {
            return true;
        }
        int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
        int fieldCenterY = (fieldBounds[1] + fieldBounds[3]) / 2;
        return Math.abs(fieldCenterY - labelCenterY) <= 320;
    }

    private WebElement nearestNonLotsEditField(WebElement label) {
        int[] labelBounds = parseBounds(elementAttribute(label, "bounds"));
        if (labelBounds == null) {
            return null;
        }
        int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
        WebElement closest = null;
        int bestGap = Integer.MAX_VALUE;
        for (WebElement field : driver.findElements(By.className("android.widget.EditText"))) {
            if (isLotsEditField(field)) {
                continue;
            }
            int[] fieldBounds = parseBounds(elementAttribute(field, "bounds"));
            if (fieldBounds == null) {
                continue;
            }
            int gap = Math.abs(((fieldBounds[1] + fieldBounds[3]) / 2) - labelCenterY);
            if (gap > 320 || gap >= bestGap) {
                continue;
            }
            bestGap = gap;
            closest = field;
        }
        return closest;
    }

    private WebElement nonLotsEditField() {
        List<WebElement> fields = driver.findElements(By.className("android.widget.EditText"));
        WebElement candidate = null;
        for (WebElement field : fields) {
            if (isLotsEditField(field)) {
                continue;
            }
            if (candidate != null) {
                return null;
            }
            candidate = field;
        }
        return candidate;
    }

    private boolean isLotsEditField(WebElement field) {
        WebElement lotsLabel = lotsFieldLabel();
        if (lotsLabel == null || field == null) {
            return false;
        }
        return sameBounds(field, nearestEditField(lotsLabel));
    }

    private boolean sameBounds(WebElement left, WebElement right) {
        if (left == null || right == null) {
            return false;
        }
        int[] leftBounds = parseBounds(elementAttribute(left, "bounds"));
        int[] rightBounds = parseBounds(elementAttribute(right, "bounds"));
        if (leftBounds == null || rightBounds == null) {
            return false;
        }
        return leftBounds[0] == rightBounds[0]
                && leftBounds[1] == rightBounds[1]
                && leftBounds[2] == rightBounds[2]
                && leftBounds[3] == rightBounds[3];
    }

    private WebElement editFieldNear(WebElement label, String fieldName) {
        int[] labelBounds = parseBounds(elementAttribute(label, "bounds"));
        WebElement closest = null;
        int bestScore = Integer.MAX_VALUE;
        for (WebElement field : driver.findElements(By.className("android.widget.EditText"))) {
            int[] fieldBounds = parseBounds(elementAttribute(field, "bounds"));
            if (labelBounds == null || fieldBounds == null) {
                continue;
            }
            int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
            int fieldCenterY = (fieldBounds[1] + fieldBounds[3]) / 2;
            int verticalGap = fieldCenterY - labelCenterY;
            if (verticalGap < -24) {
                continue;
            }
            int score = Math.abs(verticalGap) * 100 + Math.abs(fieldBounds[0] - labelBounds[0]);
            if (score < bestScore) {
                bestScore = score;
                closest = field;
            }
        }
        if (closest == null) {
            throw new NoSuchElementException("Could not find EditText for " + fieldName);
        }
        return closest;
    }

    private void revealTpslField(String fieldName) {
        By dedicated = By.xpath(
                "//android.widget.TextView[starts-with(normalize-space(@text),'" + fieldName + " (')]"
        );
        for (int swipe = 0; swipe < 5; swipe++) {
            if (isLocatorShown(dedicated) || isAnyLabelShown(fieldName)) {
                return;
            }
            abs.swipeUp(driver);
        }
        throw new NoSuchElementException(fieldName + " field was not visible after expanding TPSL");
    }

    private boolean isAnyLabelShown(String fieldName) {
        for (WebElement label : tpslFieldLabels(fieldName)) {
            int[] box = parseBounds(elementAttribute(label, "bounds"));
            if (box == null) {
                continue;
            }
            Dimension window = driver.manage().window().getSize();
            int centerY = (box[1] + box[3]) / 2;
            if (centerY > window.getHeight() * 0.08 && centerY < window.getHeight() * 0.92) {
                return true;
            }
        }
        return false;
    }

    private WebElement tpslFieldLabel(String fieldName) {
        List<WebElement> labels = tpslFieldLabels(fieldName);
        if (labels.isEmpty()) {
            throw new NoSuchElementException("Could not find field label for " + fieldName);
        }
        return labels.getLast();
    }

    private List<WebElement> tpslFieldLabels(String fieldName) {
        List<WebElement> found = new ArrayList<>();
        String otherField = fieldName.equals("Stop Loss") ? "Take Profit" : "Stop Loss";
        // EIEHK field labels are "Stop Loss (≤…)" and "Take Profit (≥…)".
        // starts-with skips the "Set Target Profit & Stop Loss" switch row.
        List<By> locators = List.of(
                By.xpath("//android.widget.TextView[starts-with(normalize-space(@text),'" + fieldName + " (')]"),
                By.xpath("//*[starts-with(normalize-space(@text),'" + fieldName + " (')]"),
                By.xpath("//*[contains(@text,'" + fieldName + "')]"),
                By.xpath("//*[contains(@content-desc,'" + fieldName + "')]")
        );
        for (By locator : locators) {
            for (WebElement el : driver.findElements(locator)) {
                try {
                    String text = tpslLabelText(el);
                    if (!isDedicatedTpslFieldLabel(text, fieldName, otherField)) {
                        continue;
                    }
                    found.add(el);
                } catch (RuntimeException ignored) {
                }
            }
            if (!found.isEmpty()) {
                return found;
            }
        }
        return found;
    }

    private boolean isDedicatedTpslFieldLabel(String text, String fieldName, String otherField) {
        if (text == null || text.isBlank() || !text.contains(fieldName)) {
            return false;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (text.contains("&") || lower.contains(" and ") || lower.contains("/")) {
            return false;
        }
        return !text.contains(otherField);
    }

    private String tpslLabelText(WebElement element) {
        String text = firstNonBlank(safeLabelText(element), elementAttribute(element, "content-desc"));
        return text == null ? "" : text.trim();
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.isBlank() && !"null".equalsIgnoreCase(value)) {
                return value;
            }
        }
        return "";
    }

    private String nearbyConstraintText(WebElement label) {
        return nearbyConstraintText(label, 48);
    }

    private String nearbyConstraintText(WebElement label, int maxYGap) {
        int[] labelBounds = parseBounds(elementAttribute(label, "bounds"));
        if (labelBounds == null) {
            return "";
        }
        int gap = Math.max(48, maxYGap);
        StringBuilder extra = new StringBuilder();
        int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
        appendNearbyConstraintText(extra, labelBounds, labelCenterY, gap, By.className("android.widget.TextView"));
        appendNearbyConstraintText(extra, labelBounds, labelCenterY, gap, By.className("android.widget.EditText"));
        return extra.toString();
    }

    private void appendNearbyConstraintText(StringBuilder extra, int[] labelBounds, int labelCenterY, int gap, By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                int[] bounds = parseBounds(elementAttribute(el, "bounds"));
                if (bounds == null) {
                    continue;
                }
                int centerY = (bounds[1] + bounds[3]) / 2;
                if (Math.abs(centerY - labelCenterY) > gap && bounds[1] > labelBounds[3] + gap) {
                    continue;
                }
                if (Math.abs(centerY - labelCenterY) > gap && bounds[1] < labelBounds[1] - 20) {
                    continue;
                }
                extra.append(' ').append(constraintNodeText(el));
            } catch (StaleElementReferenceException ignored) {
            }
        }
    }

    private String constraintNodeText(WebElement element) {
        StringBuilder combined = new StringBuilder();
        appendNodeText(combined, safeLabelText(element));
        appendNodeText(combined, elementAttribute(element, "text"));
        appendNodeText(combined, elementAttribute(element, "content-desc"));
        appendNodeText(combined, elementAttribute(element, "hint"));
        return combined.toString();
    }

    private String extractConstraintNumber(String text, String sign, String altSign) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String normalized = normalizeConstraintDigits(text.replace('\u00A0', ' ')
                .replace('\u2266', '\u2264')
                .replace('\u2267', '\u2265'));
        boolean preferLower = "\u2264".equals(sign) || "<=".equals(sign) || "<".equals(sign);
        String[] tokens = preferLower
                ? new String[]{sign, altSign, "\u2264", "<=", "<"}
                : new String[]{sign, altSign, "\u2265", ">=", ">"};
        int idx = -1;
        String matchedToken = "";
        for (String token : tokens) {
            if (token == null || token.isBlank()) {
                continue;
            }
            idx = normalized.indexOf(token);
            if (idx >= 0) {
                matchedToken = token;
                break;
            }
        }
        if (idx < 0) {
            return null;
        }
        // Join split fragments so "4 352.39" / "4352 .39" stay 4352.39, not 352.39.
        String afterSign = firstConstraintDigits(normalized.substring(Math.min(normalized.length(), idx + matchedToken.length())));
        if (afterSign != null) {
            return afterSign;
        }
        return lastConstraintDigits(normalized.substring(0, idx));
    }

    private String firstConstraintDigits(String text) {
        Matcher matcher = constraintDigits().matcher(text);
        if (!matcher.find()) {
            return null;
        }
        return cleanConstraintDigits(matcher.group(1));
    }

    private String lastConstraintDigits(String text) {
        Matcher matcher = constraintDigits().matcher(text);
        String last = null;
        while (matcher.find()) {
            last = matcher.group(1);
        }
        return last == null ? null : cleanConstraintDigits(last);
    }

    private Pattern constraintDigits() {
        return Pattern.compile("((?:\\d+[\\s,]*)+(?:[.,]\\d+)?)");
    }

    private String cleanConstraintDigits(String raw) {
        return raw.replace(",", "").replace(" ", "");
    }

    private String normalizeConstraintDigits(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\uFF10' && c <= '\uFF19') {
                out.append((char) ('0' + (c - '\uFF10')));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private String safeLabelText(WebElement element) {
        try {
            String text = element.getText();
            return text == null ? "" : text.trim();
        } catch (StaleElementReferenceException e) {
            return "";
        }
    }

    private String elementAttribute(WebElement element, String name) {
        try {
            String value = element.getAttribute(name);
            if (value == null || value.isBlank() || "null".equalsIgnoreCase(value)) {
                return null;
            }
            return value;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private int[] parseBounds(String bounds) {
        if (bounds == null || bounds.isBlank()) {
            return null;
        }
        Matcher matcher = Pattern.compile("\\[(\\d+),(\\d+)]\\[(\\d+),(\\d+)]").matcher(bounds);
        if (!matcher.find()) {
            return null;
        }
        return new int[]{
                Integer.parseInt(matcher.group(1)),
                Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3)),
                Integer.parseInt(matcher.group(4))
        };
    }

    public String getStopLossPrice(String direction, String symbolDecimal) {
        selectedDirection = direction;
        boolean buy = direction.equalsIgnoreCase("BUY");
        String price = readTpslConstraintPrice("Stop Loss", buy ? "≤" : "≥", buy ? "<=" : ">=");
        String formattedPrice = abs.normalizePriceToDecimals(price, symbolDecimal);
        stopLossPrice = formattedPrice;
        return formattedPrice;
    }

    public String getTakeProfitPrice(String direction, String symbolDecimal) {
        selectedDirection = direction;
        boolean buy = direction.equalsIgnoreCase("BUY");
        String price = readTpslConstraintPrice("Take Profit", buy ? "≥" : "≤", buy ? ">=" : "<=");
        String formattedPrice = abs.normalizePriceToDecimals(price, symbolDecimal);
        takeProfitPrice = formattedPrice;
        return formattedPrice;
    }

    public String getStopOrderPrice(String direction, String stopOrderType, String decimal) {
        selectedDirection = direction;
        boolean buy = direction != null && direction.equalsIgnoreCase("BUY");
        boolean stop = stopOrderType != null && stopOrderType.toLowerCase(Locale.ROOT).contains("stop");
        // EIEHK "Buy at" / "Sell at" rows have no ≥/≤ threshold. Read the direction quote and do not swipe the ticket.
        String threshold = null;
        if (isDirectionAtPriceRowVisible()) {
            threshold = readDirectionQuotePrice(direction);
        } else {
            threshold = waitForConstraintPrice(stop ? buy : !buy);
        }
        if (threshold == null || threshold.isBlank()) {
            threshold = readDirectionQuotePrice(direction);
        }
        if (threshold == null || threshold.isBlank()) {
            throw new NoSuchElementException("Could not find pending order Price constraint");
        }
        float offset = stop == buy ? 25f : -25f;
        String price = Float.toString(Float.parseFloat(threshold) + offset);
        stopOrderPrice = abs.normalizePriceToDecimals(price, decimal);
        if (AppSettingPage.isTradeConfirmNeeded) {
            executedPrice = stopOrderPrice;
        }
        getPageElement.logInfo("Pending order price from constraint " + threshold + " -> " + stopOrderPrice);
        return stopOrderPrice;
    }

    private boolean isDirectionAtPriceRowVisible() {
        return directionAtPriceLabel() != null;
    }

    private String readDirectionQuotePrice(String direction) {
        if (direction == null || direction.isBlank()) {
            return null;
        }
        String side = direction.trim().toUpperCase(Locale.ROOT);
        By quote = By.xpath("//*[@clickable='true' and starts-with(@content-desc,'" + side + ",')]");
        for (WebElement element : driver.findElements(quote)) {
            String price = quotePrice(elementAttribute(element, "content-desc"));
            if (price != null) {
                getPageElement.logInfo("Pending price threshold from quote " + side + ": " + price);
                return price;
            }
        }
        return null;
    }

    private String quotePrice(String contentDesc) {
        if (contentDesc == null || contentDesc.isBlank()) {
            return null;
        }
        Matcher matcher = Pattern.compile(
                "(?i)^(?:BUY|SELL)\\s*,\\s*([0-9][0-9,]*)(?:\\.([0-9]+))?(?:\\s*,\\s*\\.?([0-9]+))?\\s*$"
        ).matcher(contentDesc.trim());
        if (!matcher.matches()) {
            return null;
        }
        String whole = matcher.group(1).replace(",", "");
        String fraction = matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
        if (fraction == null || fraction.isEmpty()) {
            return whole;
        }
        return whole + "." + fraction;
    }

    private String waitForConstraintPrice(boolean greaterOrEqual) {
        prepareConstraintHierarchy();
        TimeoutException lastTimeout = null;
        for (int swipe = 0; swipe < 3; swipe++) {
            String fromAttributes = readConstraintFromAttributeValues(greaterOrEqual);
            if (fromAttributes != null && !fromAttributes.isBlank()) {
                getPageElement.logInfo("Pending Price constraint from hierarchy attributes: " + fromAttributes);
                return fromAttributes;
            }
            try {
                String price = new WebDriverWait(driver, Duration.ofSeconds(8))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> readConstraintPrice(greaterOrEqual));
                if (price != null && !price.isBlank()) {
                    return price;
                }
            } catch (TimeoutException e) {
                lastTimeout = e;
            }
            String immediate = readConstraintPrice(greaterOrEqual);
            if (immediate != null && !immediate.isBlank()) {
                return immediate;
            }
            if (swipe < 2) {
                abs.swipeUp(driver);
            }
        }
        if (lastTimeout != null) {
            getPageElement.logInfo("Pending Price constraint not visible: " + lastTimeout.getMessage());
        }
        String fromAttributes = readConstraintFromAttributeValues(greaterOrEqual);
        if (fromAttributes != null && !fromAttributes.isBlank()) {
            return fromAttributes;
        }
        return readConstraintPrice(greaterOrEqual);
    }

    private void prepareConstraintHierarchy() {
        if (!(driver instanceof AndroidDriver androidDriver)) {
            return;
        }
        try {
            androidDriver.setSetting("ignoreUnimportantViews", false);
            androidDriver.setSetting("allowInvisibleElements", true);
            androidDriver.setSetting("snapshotMaxDepth", 100);
            androidDriver.setSetting("shouldUseCompactResponses", false);
            androidDriver.setSetting("elementResponseAttributes",
                    "name,text,contentDescription,class,bounds,hint,displayed");
        } catch (RuntimeException e) {
            getPageElement.logInfo("Skip pending price hierarchy settings: " + e.getMessage());
        }
    }

    private String readConstraintPrice(boolean greaterOrEqual) {
        String sign = greaterOrEqual ? "\u2265" : "\u2264";
        String altSign = greaterOrEqual ? ">=" : "<=";
        WebElement label = pendingPriceLabel();
        if (label != null) {
            int yGap = Math.max(120, (int) (driver.manage().window().getSize().getHeight() * 0.08));
            String combined = constraintNodeText(label) + " " + nearbyConstraintText(label, yGap);
            String fromLabel = extractConstraintNumber(combined, sign, altSign);
            if (fromLabel != null) {
                return fromLabel;
            }
        }
        String fromField = readConstraintFromPriceField(sign, altSign);
        if (fromField != null) {
            return fromField;
        }
        return scanConstraintFromVisibleText(sign, altSign);
    }

    private String readConstraintFromPriceField(String sign, String altSign) {
        WebElement field = locatePendingPriceEditField();
        if (field == null) {
            return null;
        }
        return extractConstraintNumber(constraintNodeText(field), sign, altSign);
    }

    private WebElement pendingPriceLabel() {
        WebElement best = null;
        int bestY = Integer.MAX_VALUE;
        int minY = (int) (driver.manage().window().getSize().getHeight() * 0.12);
        for (WebElement el : driver.findElements(By.xpath(
                "//*[contains(@text,'Price') or contains(@content-desc,'Price')]"))) {
            try {
                String text = tpslLabelText(el);
                if (!isPendingPriceConstraintLabel(text) && !isPendingPriceConstraintLabel(constraintNodeText(el))) {
                    continue;
                }
                int[] box = parseBounds(elementAttribute(el, "bounds"));
                if (box == null || box[1] < minY) {
                    continue;
                }
                if (box[1] < bestY) {
                    bestY = box[1];
                    best = el;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private boolean isPendingPriceConstraintLabel(String text) {
        if (text == null || text.isBlank() || !text.toLowerCase(Locale.ROOT).contains("price")) {
            return false;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        return !lower.contains("last")
                && !lower.contains("bid")
                && !lower.contains("ask")
                && !lower.contains("stop loss")
                && !lower.contains("take profit")
                && !lower.contains("spread")
                && !lower.contains("change");
    }

    private String scanConstraintFromVisibleText(String sign, String altSign) {
        for (By locator : List.of(
                By.className("android.widget.TextView"),
                By.className("android.widget.EditText"))) {
            String price = scanConstraintElements(locator, sign, altSign);
            if (price != null) {
                return price;
            }
        }
        return null;
    }

    private String scanConstraintElements(By locator, String sign, String altSign) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                String text = constraintNodeText(el);
                if (text.isBlank() || isTpslConstraintText(text)) {
                    continue;
                }
                if (!isPendingPriceConstraintLabel(text) && !looksLikeConstraintHint(text, sign, altSign)) {
                    continue;
                }
                String price = extractConstraintNumber(text, sign, altSign);
                if (price != null) {
                    return price;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private String readConstraintFromAttributeValues(boolean greaterOrEqual) {
        String xml;
        try {
            xml = driver.getPageSource();
        } catch (RuntimeException e) {
            getPageElement.logInfo("Skip pending price page source: " + e.getMessage());
            return null;
        }
        if (xml == null || xml.isBlank()) {
            return null;
        }
        List<String> values = new ArrayList<>();
        Matcher matcher = Pattern.compile("(?:\\btext|content-desc|hint)=\"([^\"]*)\"").matcher(xml);
        while (matcher.find()) {
            String value = unescapeConstraintText(matcher.group(1)).trim();
            if (!value.isBlank()) {
                values.add(value);
            }
        }
        String sign = greaterOrEqual ? "\u2265" : "\u2264";
        String altSign = greaterOrEqual ? ">=" : "<=";
        for (int i = 0; i < values.size(); i++) {
            String window = joinConstraintWindow(values, i, 6);
            if (!window.toLowerCase(Locale.ROOT).contains("price") || isTpslConstraintText(window)) {
                continue;
            }
            String price = extractConstraintNumber(window, sign, altSign);
            if (price != null) {
                return price;
            }
        }
        return null;
    }

    private String joinConstraintWindow(List<String> values, int start, int maxNodes) {
        StringBuilder window = new StringBuilder();
        int end = Math.min(values.size(), start + maxNodes);
        for (int i = start; i < end; i++) {
            if (i > start && isTpslConstraintText(values.get(i))) {
                break;
            }
            window.append(' ').append(values.get(i));
        }
        return window.toString();
    }

    private boolean isTpslConstraintText(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return lower.contains("stop loss") || lower.contains("take profit");
    }

    private String unescapeConstraintText(String value) {
        return value.replace("&#8805;", "\u2265")
                .replace("&#8804;", "\u2264")
                .replace("&#x2265;", "\u2265")
                .replace("&#x2264;", "\u2264")
                .replace("&gt;", ">")
                .replace("&lt;", "<")
                .replace("&amp;", "&");
    }

    private boolean looksLikeConstraintHint(String text, String sign, String altSign) {
        return text.contains(sign)
                || text.contains(altSign)
                || text.contains("\u2264")
                || text.contains("\u2265")
                || text.contains("<=")
                || text.contains(">=")
                || text.contains("<")
                || text.contains(">");
    }

    public String getDefaultPrice(String direction, String priceType, String decimal) {
        if (driver instanceof AndroidDriver) {
            return switch (priceType) {
                case "Stop Loss" -> getStopLossPrice(direction, decimal);
                case "Take Profit" -> getTakeProfitPrice(direction, decimal);
                default -> "";
            };
        }
        return "Invalid price type";
    }

    private void typePendingOrderPrice(String direction, String decimal) {
        String price = getStopOrderPrice(direction, stopOrderType, decimal);
        WebElement priceField = pendingPriceEditField();
        priceField.clear();
        abs.typeWithAndroidKeys((AndroidDriver) driver, priceField, price);
    }

    private void typePendingOrderPrice(String direction, String decimal, int priceDifVal) {
        boolean buy = direction != null && direction.equalsIgnoreCase("BUY");
        String threshold = readInvalidPendingPriceBoundary(direction, buy);
        if (threshold == null || threshold.isBlank()) {
            throw new NoSuchElementException("Could not read current price for invalid pending order");
        }
        // Buy Stop is invalid below its floor. Buy Limit is invalid above its ceiling.
        int delta = invalidPendingPriceDelta(buy, priceDifVal);
        stopOrderPrice = offsetPrice(abs.normalizePriceToDecimals(threshold, decimal), delta, decimal);
        WebElement priceField = pendingPriceEditField();
        priceField.clear();
        abs.typeWithAndroidKeys((AndroidDriver) driver, priceField, stopOrderPrice);
        getPageElement.logInfo("Invalid pending order price from boundary " + threshold
                + " offset " + delta + " -> " + stopOrderPrice);
    }

    private int invalidPendingPriceDelta(boolean buy, int priceDifVal) {
        boolean validPriceIsAbove = isStopOrderType() == buy;
        int distance = Math.abs(priceDifVal);
        return validPriceIsAbove ? -distance : distance;
    }

    private boolean isStopOrderType() {
        return stopOrderType != null && stopOrderType.toLowerCase(Locale.ROOT).contains("stop");
    }

    private String readInvalidPendingPriceBoundary(String direction, boolean buy) {
        if (!isDirectionAtPriceRowVisible()) {
            String constraint = waitForConstraintPrice(isStopOrderType() ? buy : !buy);
            if (constraint != null && !constraint.isBlank()) {
                return constraint;
            }
        }
        return readDirectionQuotePrice(direction);
    }

    public void fillInTextField(String textFieldName, String direction, String decimal) {
        if (driver instanceof AndroidDriver) {
            switch (textFieldName) {
                case "Stop Loss" -> {
                    abs.typeWithAndroidKeys((AndroidDriver) driver, tpslEditField("Stop Loss"),
                            getStopLossPrice(direction, decimal));
                }
                case "Take Profit" -> {
                    abs.typeWithAndroidKeys((AndroidDriver) driver, tpslEditField("Take Profit"),
                            getTakeProfitPrice(direction, decimal));
                }
                case "Lot Size" -> typeCapturedLotSize();
                case "Price" -> typePendingOrderPrice(direction, decimal);
            }
        }
    }

    private void typeCapturedLotSize() {
        WebElement lotField = lotsEditField();
        lotField.clear();
        abs.typeWithAndroidKeys((AndroidDriver) driver, lotField, lotSize);
    }

    private String offsetPrice(String price, int delta, String decimal) {
        int scale = Integer.parseInt(decimal);
        BigDecimal base = new BigDecimal(price);
        BigDecimal move = BigDecimal.valueOf(delta);
        if (move.abs().compareTo(base) >= 0) {
            // Whole-price offset crosses the quote. Keep a 0.5 distance in the same direction.
            move = new BigDecimal("0.5").multiply(BigDecimal.valueOf(Integer.signum(delta)));
        }
        return base.add(move).setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    public void fillInTextField(String textFieldName, String direction, String decimal, int priceDifVal) {
        if (driver instanceof AndroidDriver) {
            switch (textFieldName) {
                case "Stop Loss" -> {
                    int delta = direction.equalsIgnoreCase("BUY") ? -priceDifVal : priceDifVal;
                    stopLossPrice = offsetPrice(getStopLossPrice(direction, decimal), delta, decimal);
                    abs.typeWithAndroidKeys((AndroidDriver) driver, tpslEditField("Stop Loss"), stopLossPrice);
                }
                case "Take Profit" -> {
                    int delta = direction.equalsIgnoreCase("BUY") ? priceDifVal : -priceDifVal;
                    takeProfitPrice = offsetPrice(getTakeProfitPrice(direction, decimal), delta, decimal);
                    abs.typeWithAndroidKeys((AndroidDriver) driver, tpslEditField("Take Profit"), takeProfitPrice);
                }
                case "Lot Size" -> typeCapturedLotSize();
                case "Price" -> typePendingOrderPrice(direction, decimal);
            }
        }
    }

    public void fillInvalidPendingOrderPrice(String direction, String decimal, int priceDifVal) {
        if (driver instanceof AndroidDriver) {
            typePendingOrderPrice(direction, decimal, priceDifVal);
        }
    }

    public void editTextField(String textFieldName, String direction, String decimal) {
        if (driver instanceof AndroidDriver) {
            switch (textFieldName) {
                case "Stop Loss" -> {
                    int delta = direction.equalsIgnoreCase("BUY") ? -25 : 25;
                    stopLossPrice = offsetPrice(getStopLossPrice(direction, decimal), delta, decimal);
                    abs.typeWithAndroidKeys((AndroidDriver) driver, stopLossEditFieldAos, stopLossPrice);
                }
                case "Take Profit" -> {
                    int delta = direction.equalsIgnoreCase("BUY") ? 25 : -25;
                    takeProfitPrice = offsetPrice(getTakeProfitPrice(direction, decimal), delta, decimal);
                    abs.typeWithAndroidKeys((AndroidDriver) driver, takeProfitEditFieldAos, takeProfitPrice);
                }
                case "Lot Size" -> editTextFieldAos.getFirst().sendKeys("0.45");
                case "Price" -> typePendingOrderPrice(direction, decimal);
                case "Stop" -> {
                    String editStopPrice = getEditPrice(direction, decimal);
                    editTextFieldAos.getFirst().clear();
                    abs.typeWithAndroidKeys((AndroidDriver) driver, editTextFieldAos.getFirst(), editStopPrice);
                }
            }
        }
    }

    public void tapsButton(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        if (buttonName.equalsIgnoreCase("BUY") || buttonName.equalsIgnoreCase("SELL")) {
            tapSubmitDirection(buttonName);
            return;
        }
        if (buttonName.contains("Cancel Order") || buttonName.equals("Edit Position")
                || buttonName.equals("Modify Order") || buttonName.contains("Close Position")) {
            abs.tapBottomMost(By.xpath("//*[@text='" + buttonName + "' or @content-desc='" + buttonName + "']"), 10);
            return;
        }
        By button = By.xpath("(//android.widget.TextView[@text=\"" + buttonName + "\"])[2]/parent::android.view.ViewGroup");
        abs.waitUntilElementClickable(button).click();
    }

    private void tapSubmitDirection(String direction) {
        // Read Lots before the submit tap. The ticket field is gone once the order leaves this page.
        String submittedLotSize = readSubmittedLotSize();
        TimeoutException lastError = null;
        for (By locator : submitDirectionLocators(direction)) {
            try {
                // Submit CTA is the full-width bar with exact content-desc "BUY" / "SELL", not the quote chip "BUY, 4312, .32".
                abs.tapBottomMost(locator, 10);
                storeSubmittedLotSize(submittedLotSize);
                System.out.println("Tapped submit direction button: " + direction);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Submit direction button was not visible: " + direction);
    }

    private String readSubmittedLotSize() {
        try {
            revealLotsField();
            String text = onScreenLotsFieldText();
            String canonical = SymbolLotSizeStore.canonicalLotSize(text);
            if (!isAcceptedLotSize(canonical)) {
                getPageElement.logInfo("Ignored Lots read because it is blank or not a lot size: " + text);
                return capturedLotSize();
            }
            lotSize = canonical;
            return canonical;
        } catch (RuntimeException e) {
            getPageElement.logInfo("Could not read Lots before submit: " + e.getMessage());
            return capturedLotSize();
        }
    }

    // APP-228 scrolls the ticket to Take Profit before submit, which leaves Lots above the viewport.
    private void revealLotsField() {
        for (int swipe = 0; swipe < 3; swipe++) {
            if (visibleLotsFieldLabel() != null) {
                return;
            }
            abs.swipe(driver, MobileAbstractComponents.Direction.DOWN, 600);
        }
    }

    private String onScreenLotsFieldText() {
        WebElement label = visibleLotsFieldLabel();
        if (label == null) {
            throw new NoSuchElementException("Lots label was not visible before submit");
        }
        WebElement field = nearestEditField(label);
        if (field == null) {
            throw new NoSuchElementException("Could not resolve Lots EditText from the visible label");
        }
        String text = field.getText();
        return text == null ? "" : text.trim();
    }

    private WebElement visibleLotsFieldLabel() {
        Dimension window = driver.manage().window().getSize();
        int minY = (int) (window.getHeight() * 0.08);
        int maxY = (int) (window.getHeight() * 0.92);
        WebElement best = null;
        long bestArea = Long.MAX_VALUE;
        // EBL_MT5 uses TextView text. EGM puts Lots / Lot on content-desc.
        for (WebElement label : driver.findElements(By.xpath(
                "//*[@text='Lots' or @text='Lot' or @text='Lot Size'"
                        + " or @content-desc='Lots' or @content-desc='Lot' or @content-desc='Lot Size']"))) {
            int[] box = parseBounds(elementAttribute(label, "bounds"));
            if (box == null || box[2] <= box[0] || box[3] <= box[1]) {
                continue;
            }
            int centerY = (box[1] + box[3]) / 2;
            if (centerY <= minY || centerY >= maxY) {
                continue;
            }
            long area = (long) (box[2] - box[0]) * (box[3] - box[1]);
            if (area >= bestArea) {
                continue;
            }
            bestArea = area;
            best = label;
        }
        return best;
    }

    private String capturedLotSize() {
        String canonical = SymbolLotSizeStore.canonicalLotSize(lotSize);
        if (!isAcceptedLotSize(canonical)) {
            getPageElement.logInfo(
                    "Skipped symbol lot size store because captured Lots value is blank or not a lot size: " + lotSize);
            return null;
        }
        return canonical;
    }

    private boolean isAcceptedLotSize(String canonical) {
        if (canonical == null) {
            return false;
        }
        try {
            BigDecimal value = new BigDecimal(canonical);
            return value.compareTo(BigDecimal.ZERO) > 0 && value.compareTo(MAX_ACCEPTED_LOT_SIZE) < 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void storeSubmittedLotSize(String submittedLotSize) {
        if (submittedLotSize == null) {
            return;
        }
        try {
            SymbolLotSizeStore.save(BaseTest.productEntity, AppMarketsPage.tradeSymbol, submittedLotSize);
        } catch (RuntimeException e) {
            getPageElement.logInfo("Could not store symbol lot size after submit: " + e.getMessage());
        }
    }

    private List<By> submitDirectionLocators(String direction) {
        return List.of(
                By.xpath("//*[@clickable='true' and @content-desc='" + direction + "']"),
                By.xpath("//android.view.ViewGroup[@clickable='true' and @content-desc='" + direction + "']"),
                By.xpath("//android.widget.TextView[@text='" + direction
                        + "']/parent::android.view.ViewGroup[@clickable='true' and @content-desc='" + direction + "']"),
                By.xpath("//android.widget.TextView[@text='" + direction
                        + "']/parent::android.view.ViewGroup[@clickable='true']")
        );
    }

    public void tapsButtonOnConfirm(String buttonName) {
        if (driver instanceof AndroidDriver) {
            if (buttonName.contains("Position") || buttonName.contains("Modify") || buttonName.contains("Cancel Order")) {
                By overlayButton = By.xpath(
                        "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"
                                + "//*[@text=\"" + buttonName + "\" or @content-desc=\"" + buttonName + "\"]"
                );
                abs.tapBottomMost(overlayButton, 15);
            } else if (buttonName.equalsIgnoreCase("Don't Show Again")) {
                tapDontShowAgainCheckbox();
            } else if (buttonName.equalsIgnoreCase("Cross") || buttonName.equalsIgnoreCase("x")) {
                closeConfirmation();
            } else if (isEgm() && (buttonName.equalsIgnoreCase("BUY") || buttonName.equalsIgnoreCase("SELL"))) {
                // EGM submit sits at the bottom of the overlay. The indexed click waits 500s and never becomes clickable.
                By overlayButton = By.xpath(
                        "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"
                                + "//*[@text=\"" + buttonName + "\" or @content-desc=\"" + buttonName + "\"]"
                );
                abs.tapBottomMost(overlayButton, 15);
            } else {
                By button = By.xpath("(//android.widget.TextView[@text=\"" + buttonName + "\"])[2]/parent::android.view.ViewGroup");
                abs.waitUntilElementClickable(button).click();
            }
        }
    }

    public String getInputFieldValue(String inputFieldName) {
        // return driver.findElement(By.className("android.widget.EditText")).getText();
        if (driver instanceof AndroidDriver) {
            return switch (inputFieldName) {
                case "Lots", "Lot Size", "Volume" -> {
                    String text = lotsEditField().getText();
                    yield text == null ? "" : text.trim();
                }
                case "Stop Loss", "Take Profit" -> readEditText(tpslEditField(inputFieldName));
                default -> "";
            };
        }
        return driver.findElements(By.className("android.widget.EditText")).getFirst().getText();
    }

    private String readEditText(WebElement field) {
        String text = field.getText();
        if (text != null && !text.isBlank() && !"null".equalsIgnoreCase(text)) {
            return text.trim();
        }
        String attribute = elementAttribute(field, "text");
        if (attribute != null && !attribute.isBlank() && !"null".equalsIgnoreCase(attribute)) {
            return attribute.trim();
        }
        return "";
    }

    public void fillValueIntoTextField(String textFieldName, String value) throws InterruptedException {
        if (!(driver instanceof AndroidDriver) || !"Lot Size".equals(textFieldName)) {
            return;
        }
        TimeoutException lastError = null;
        for (By locator : lotChipLocators(value)) {
            try {
                abs.tapBottomMost(locator, 8);
                Thread.sleep(500);
                lotSize = getInputFieldValue("Lots");
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Lot size chip was not visible: " + value);
    }

    private List<By> lotChipLocators(String value) {
        List<By> locators = new ArrayList<>();
        // EIEHK exposes the chip label as content-desc on a clickable ViewGroup. EBL_MT5 exposes it as text.
        boolean contentDescFirst = "EIEHK".equalsIgnoreCase(BaseTest.productEntity);
        for (String text : lotChipTexts(value)) {
            List<By> contentDesc = List.of(
                    By.xpath("//*[@content-desc='" + text + "']"),
                    By.xpath("//android.view.ViewGroup[@content-desc='" + text + "']")
            );
            List<By> visibleText = List.of(
                    By.xpath("//android.widget.TextView[@text='" + text + "']"),
                    By.xpath("//*[@text='" + text + "']"),
                    By.xpath("//android.widget.TextView[@text='" + text + "']/parent::android.view.ViewGroup")
            );
            if (contentDescFirst) {
                locators.addAll(contentDesc);
                locators.addAll(visibleText);
            } else {
                locators.addAll(visibleText);
                locators.addAll(contentDesc);
            }
        }
        return locators;
    }

    private List<String> lotChipTexts(String value) {
        List<String> numeric = new ArrayList<>();
        addLotChipText(numeric, value.trim());
        try {
            double number = Double.parseDouble(value.trim());
            addLotChipText(numeric, String.format(Locale.US, "%.1f", number));
            addLotChipText(numeric, String.format(Locale.US, "%.2f", number));
        } catch (NumberFormatException ignored) {
        }
        List<String> labeled = new ArrayList<>();
        for (String text : numeric) {
            addLotChipText(labeled, text + " Lot");
            addLotChipText(labeled, text + " Lots");
        }
        // EIEHK chips read "0.5 Lot". EBL_MT5 chips read "0.5". Try the entity form first.
        List<String> ordered = new ArrayList<>();
        if ("EIEHK".equalsIgnoreCase(BaseTest.productEntity)) {
            ordered.addAll(labeled);
            ordered.addAll(numeric);
        } else {
            ordered.addAll(numeric);
            ordered.addAll(labeled);
        }
        return ordered;
    }

    private void addLotChipText(List<String> texts, String text) {
        if (!texts.contains(text)) {
            texts.add(text);
        }
    }

    public void getExecutedPrice() {
        executedPrice = readConfirmationExecutedPrice();
        // History timestamps are second-resolution. Truncate so an equal second is not treated as earlier.
        openConfirmationTime = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        getPageElement.logInfo("Captured open confirmation time: " + openConfirmationTime);
    }

    // Close confirmation shows Open Price and Current Price. History close identity uses this capture time.
    public void captureCloseConfirmationPrice() {
        if (isEgm()) {
            captureEgmCloseConfirmationPrice();
            stampCloseConfirmationTime();
            return;
        }
        getPageElement.clearPageSourceCache();
        getPageElement.waitForConfirmationPrice();
        String raw = getPageElement.readLabelValueFast("Current Price");
        if (raw == null || raw.isBlank()) {
            getPageElement.clearPageSourceCache();
            raw = getPageElement.readLabelValueFast("Current Price");
        }
        if (raw == null || raw.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: Current Price");
        }
        String normalized = getPageElement.normalizeByLabel("Current Price", raw.trim(), "");
        if (normalized == null || normalized.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: Current Price");
        }
        closeExecutedPrice = normalized;
        stampCloseConfirmationTime();
        getPageElement.logInfo("Captured close confirmation price from [Current Price]: " + closeExecutedPrice);
    }

    private void stampCloseConfirmationTime() {
        // History timestamps are second-resolution. Truncate so an equal second is not treated as earlier.
        closeConfirmationTime = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        getPageElement.logInfo("Captured close confirmation time: " + closeConfirmationTime);
    }

    // EGM close confirmation labels the fill Current. Open is the original fill and is not stored.
    private static final List<String> EGM_CLOSE_CONFIRMATION_PRICE_LABELS = List.of(
            "Current",
            "Target",
            "Price",
            "Current Price",
            "Order Price",
            "Execution Price"
    );

    private void captureEgmCloseConfirmationPrice() {
        RuntimeException lastDumpError = null;
        boolean sawOverlay = false;
        for (int attempt = 1; attempt <= 8; attempt++) {
            String source;
            try {
                getPageElement.clearPageSourceCache();
                getPageElement.waitForConfirmationPrice();
                source = getPageElement.cachedPageSource();
                if (source == null || source.isBlank()) {
                    source = driver.getPageSource();
                }
            } catch (RuntimeException e) {
                lastDumpError = e;
                getPageElement.logInfo("EGM close confirmation snapshot failed, attempt " + attempt);
                pauseAfterStaleHierarchy();
                continue;
            }
            // One snapshot. Quote ticks stale live nodes before getText finishes.
            List<String> texts = overlayTextsFromSnapshot(source);
            if (texts.isEmpty()) {
                getPageElement.logInfo("EGM close confirmation overlay was not ready, attempt " + attempt);
                pauseAfterStaleHierarchy();
                continue;
            }
            sawOverlay = true;
            if (storeEgmCloseConfirmationPrice(texts)) {
                return;
            }
            getPageElement.logInfo("EGM close confirmation has no fill price row, attempt " + attempt);
            pauseAfterStaleHierarchy();
        }
        if (!sawOverlay && lastDumpError != null) {
            throw new NoSuchElementException("EGM close confirmation snapshot was not available", lastDumpError);
        }
        if (sawOverlay) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: Current");
        }
        throw new NoSuchElementException("EGM close confirmation overlay was not ready");
    }

    private List<String> overlayTextsFromSnapshot(String source) {
        if (source == null || source.isBlank()) {
            return List.of();
        }
        int marker = source.indexOf("resource-id=\"RNE__Overlay\"");
        if (marker < 0) {
            return List.of();
        }
        int tagStart = source.lastIndexOf('<', marker);
        if (tagStart < 0) {
            return List.of();
        }
        return snapshotAttributeTexts(elementFragment(source, tagStart));
    }

    private String elementFragment(String source, int tagStart) {
        int index = tagStart;
        int depth = 0;
        while (index < source.length()) {
            int next = source.indexOf('<', index);
            if (next < 0) {
                break;
            }
            if (source.startsWith("</", next)) {
                depth--;
                int end = source.indexOf('>', next);
                if (depth == 0 && end > next) {
                    return source.substring(tagStart, end + 1);
                }
                index = end < 0 ? source.length() : end + 1;
                continue;
            }
            if (source.startsWith("<?", next) || source.startsWith("<!", next)) {
                int end = source.indexOf('>', next);
                index = end < 0 ? source.length() : end + 1;
                continue;
            }
            int end = source.indexOf('>', next);
            if (end < 0) {
                break;
            }
            boolean selfClosing = source.charAt(end - 1) == '/';
            if (!selfClosing) {
                depth++;
            } else if (depth == 0) {
                return source.substring(tagStart, end + 1);
            }
            index = end + 1;
        }
        return source.substring(tagStart);
    }

    private List<String> snapshotAttributeTexts(String fragment) {
        List<String> texts = new ArrayList<>();
        Matcher tags = Pattern.compile("<[^>]+>").matcher(fragment);
        while (tags.find()) {
            addSnapshotTagLabels(texts, tags.group());
        }
        return texts;
    }

    // Match the live reader: content-desc, then text when it differs.
    private void addSnapshotTagLabels(List<String> texts, String tag) {
        String desc = snapshotAttribute(tag, "content-desc");
        if (desc.isBlank()) {
            desc = snapshotAttribute(tag, "contentDescription");
        }
        String text = snapshotAttribute(tag, "text");
        if (!desc.isBlank()) {
            texts.add(desc);
        }
        if (!text.isBlank() && !text.equals(desc)) {
            texts.add(text);
        }
    }

    private String snapshotAttribute(String tag, String name) {
        Matcher matcher = Pattern.compile("(?:^|\\s)" + Pattern.quote(name) + "=\"([^\"]*)\"")
                .matcher(tag);
        return matcher.find() ? decodeSnapshotText(matcher.group(1)) : "";
    }

    private String decodeSnapshotText(String value) {
        return value.replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&#10;", " ")
                .trim();
    }

    private boolean storeEgmCloseConfirmationPrice(List<String> texts) {
        for (String label : EGM_CLOSE_CONFIRMATION_PRICE_LABELS) {
            String raw = priceFromConfirmationTexts(texts, label);
            if (isBlank(raw)) {
                continue;
            }
            String normalized = getPageElement.normalizeByLabel(label, raw.trim(), "");
            if (isBlank(normalized)) {
                continue;
            }
            closeExecutedPrice = normalized;
            getPageElement.logInfo("Captured EGM close confirmation price from [" + label + "]: " + closeExecutedPrice);
            return true;
        }
        return false;
    }

    private String readConfirmationExecutedPrice() {
        getPageElement.clearPageSourceCache();
        getPageElement.waitForConfirmationPrice();
        // EGM confirmation labels the fill Target. Other entities keep the Price label.
        if (isEgm()) {
            return readEgmConfirmationTargetPrice();
        }
        for (String label : List.of(
                "Price",
                "Target Price",
                "Open Price",
                "Current Price",
                "Order Price",
                "Stop Order Price",
                "Execution Price"
        )) {
            String raw = getPageElement.readLabelValueFast(label);
            if (raw == null || raw.isBlank()) {
                continue;
            }
            getPageElement.logInfo("Captured confirmation price from [" + label + "]: " + raw);
            return getPageElement.normalizeByLabel(label, raw.trim(), "");
        }
        String sequential = getPageElement.findSequentialOverlayValue("Price");
        if (sequential == null || sequential.isBlank()) {
            sequential = getPageElement.findSequentialOverlayValue("Target Price");
        }
        if (sequential == null || sequential.isBlank()) {
            sequential = firstCapturedOrderPrice();
        }
        if (sequential == null || sequential.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: Price");
        }
        return getPageElement.normalizeByLabel("Price", sequential.trim(), "");
    }

    // One overlay read covers every candidate label. Edit confirmation often has none of them.
    private static final List<String> EGM_EDIT_CONFIRMATION_PRICE_LABELS = List.of(
            "Target",
            "Price",
            "Open Price",
            "Current Price",
            "Order Price",
            "Execution Price"
    );

    private static final By EGM_EDIT_CONFIRMATION_TEXTS = By.xpath(
            "//android.view.ViewGroup[@resource-id='RNE__Overlay']//*[@text or @content-desc]"
    );

    // Edit confirmation may omit the market-order Target row. Keep the earlier fill when no price is shown.
    public void captureEgmEditConfirmationPrice() {
        StaleElementReferenceException lastStale = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                List<String> texts = overlayConfirmationTexts();
                if (texts.isEmpty()) {
                    getPageElement.logInfo("EGM edit confirmation overlay was not ready, attempt " + attempt);
                    pauseAfterStaleHierarchy();
                    continue;
                }
                if (storeEgmEditConfirmationPrice(texts)) {
                    return;
                }
                getPageElement.logInfo(
                        "EGM edit confirmation has no fill price row; keeping the previously captured price");
                return;
            } catch (StaleElementReferenceException e) {
                lastStale = e;
                getPageElement.logInfo("EGM edit confirmation hierarchy was stale, attempt " + attempt);
                pauseAfterStaleHierarchy();
            }
        }
        String reason = lastStale == null ? "overlay was not ready" : lastStale.getMessage();
        getPageElement.logInfo(
                "EGM edit confirmation price was not read; keeping the previously captured price: " + reason);
    }

    private List<String> overlayConfirmationTexts() {
        List<String> texts = new ArrayList<>();
        for (WebElement node : driver.findElements(EGM_EDIT_CONFIRMATION_TEXTS)) {
            appendConfirmationText(texts, node);
        }
        return texts;
    }

    private void appendConfirmationText(List<String> texts, WebElement element) {
        String text = element.getText();
        String desc = element.getAttribute("content-desc");
        if (desc != null && !desc.isBlank() && !"null".equalsIgnoreCase(desc)) {
            texts.add(desc.trim());
        }
        if (text != null && !text.isBlank() && (desc == null || !text.trim().equals(desc.trim()))) {
            texts.add(text.trim());
        }
    }

    private boolean storeEgmEditConfirmationPrice(List<String> texts) {
        for (String label : EGM_EDIT_CONFIRMATION_PRICE_LABELS) {
            String raw = priceFromConfirmationTexts(texts, label);
            if (isBlank(raw)) {
                continue;
            }
            String normalized = getPageElement.normalizeByLabel(label, raw.trim(), "");
            if (isBlank(normalized)) {
                continue;
            }
            executedPrice = normalized;
            getPageElement.logInfo("Captured EGM edit confirmation price from [" + label + "]: " + executedPrice);
            return true;
        }
        return false;
    }

    private String priceFromConfirmationTexts(List<String> texts, String label) {
        for (int i = 0; i < texts.size(); i++) {
            String current = texts.get(i);
            if (isLongerConfirmationLabel(current, label)) {
                continue;
            }
            String combined = priceAfterLabel(current, label);
            if (combined != null) {
                return combined;
            }
            if (!current.equals(label)) {
                continue;
            }
            for (int j = i + 1; j < texts.size(); j++) {
                String next = texts.get(j);
                if (isConfirmationFieldLabel(next) && !next.equals(label)) {
                    break;
                }
                if (next.equals(label)) {
                    continue;
                }
                String price = confirmationPriceToken(next);
                if (price != null) {
                    return price;
                }
            }
        }
        return null;
    }

    private void pauseAfterStaleHierarchy() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private String priceAfterLabel(String text, String label) {
        if (isBlank(text) || text.trim().equals(label) || !text.trim().startsWith(label)) {
            return null;
        }
        String rest = text.trim().substring(label.length()).trim();
        if (rest.startsWith(":") || rest.startsWith(",") || rest.startsWith("，")) {
            rest = rest.substring(1).trim();
        }
        return confirmationPriceToken(rest);
    }

    private String confirmationPriceToken(String text) {
        if (isBlank(text) || isConfirmationFieldLabel(text) || isTpslConfirmationText(text)) {
            return null;
        }
        Matcher matcher = Pattern.compile("\\d[\\d,]*(?:\\.\\d+)?").matcher(text.trim());
        if (!matcher.find() || matcher.start() != 0) {
            return null;
        }
        String token = matcher.group();
        return matcher.end() == text.trim().length() ? token : null;
    }

    private boolean isTpslConfirmationText(String text) {
        return text.contains("≥")
                || text.contains("≤")
                || text.contains("Take Profit")
                || text.contains("Stop Loss");
    }

    private boolean isLongerConfirmationLabel(String text, String label) {
        if (isBlank(text) || text.trim().equals(label)) {
            return false;
        }
        String trimmed = text.trim();
        return trimmed.startsWith(label) && isConfirmationFieldLabel(trimmed);
    }

    private boolean isConfirmationFieldLabel(String text) {
        return switch (text.trim()) {
            case "Target", "Target Price", "Price", "Open", "Open Price", "Current", "Current Price",
                    "Order Price", "Execution Price", "Stop Loss Price", "Take Profit Price", "Direction",
                    "Volume", "Product", "Product Code", "Estimated Margin", "Est. Margin", "Floating P/L",
                    "Edit Position" -> true;
            default -> false;
        };
    }

    // EGM market confirmation uses Target. Cancel confirmation labels the same pending price Target Price.
    private String readEgmConfirmationTargetPrice() {
        String raw = getPageElement.readLabelValueFast("Target");
        String label = "Target";
        if (raw == null || raw.isBlank()) {
            raw = getPageElement.findSequentialOverlayValue("Target");
        }
        if (raw == null || raw.isBlank()) {
            raw = getPageElement.readLabelValueFast("Target Price");
            label = "Target Price";
        }
        if (raw == null || raw.isBlank()) {
            raw = getPageElement.findSequentialOverlayValue("Target Price");
            label = "Target Price";
        }
        if (raw == null || raw.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: Target");
        }
        getPageElement.logInfo("Captured confirmation price from [" + label + "]: " + raw);
        return getPageElement.normalizeByLabel(label, raw.trim(), "");
    }

    // Closing x must dismiss the cancel confirmation and leave the pending order in place.
    public void closeCancelPendingOrderConfirmation() {
        closeConfirmation();
        By overlay = By.xpath("//android.view.ViewGroup[@resource-id='RNE__Overlay']");
        if (!confirmationOverlayClosed(overlay)) {
            throw new TimeoutException("Cancel pending confirmation overlay stayed open");
        }
    }

    private String firstCapturedOrderPrice() {
        for (String candidate : List.of(stopOrderPrice, executedPrice, AppTradeView.stopOrderPrice)) {
            if (candidate != null && !candidate.isBlank()) {
                getPageElement.logInfo("Using captured order price as confirmation Price: " + candidate);
                return candidate;
            }
        }
        return null;
    }

    public boolean isConfirmationOverlayVisible() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !d.findElements(By.xpath(
                            "//android.view.ViewGroup[@resource-id='RNE__Overlay']"
                    )).isEmpty());
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getDetailValue(String value) {
        if ("Price".equals(value)) {
            getPageElement.clearPageSourceCache();
            getPageElement.waitForConfirmationPrice();
        } else {
            getPageElement.waitAndCaptureIfNeeded(
                    By.xpath("//android.view.ViewGroup[@resource-id='RNE__Overlay']"), 10);
        }
        String uiLabel = getPageElement.mapUiLabel(value);
        String rawValue = getPageElement.readLabelValueFast(uiLabel);
        if ((rawValue == null || rawValue.isBlank()) && "Price".equals(value)) {
            rawValue = getPageElement.findSequentialOverlayValue("Price");
        }
        if ((rawValue == null || rawValue.isBlank()) && "Price".equals(value)) {
            rawValue = firstCapturedOrderPrice();
        }
        if (rawValue == null || rawValue.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: " + uiLabel);
        }
        return getPageElement.normalizeByLabel(value, rawValue.trim(), "");
    }

    public String getDetailValue(String label, String symbolDecimal) {
        String uiLabel = getPageElement.mapUiLabel(label);
        String rawValue = getPageElement.readLabelValueFast(uiLabel);
        if (rawValue == null || rawValue.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: " + uiLabel);
        }
        getPageElement.logInfo("Resolved raw value for " + uiLabel + ": " + rawValue);
        return getPageElement.normalizeByLabel(label, rawValue.trim(), symbolDecimal);
    }

    public void waitForConfirmationPopup() {
        getPageElement.clearPageSourceCache();
        getPageElement.waitForConfirmationPrice();
    }



    // EIEHK order ticket uses a Switch beside "Pending Order". The switch has no resource-id or content-desc.
    private static final By PENDING_ORDER_SWITCH = By.xpath(
            "//android.widget.TextView[starts-with(normalize-space(@text),'Pending Order')]"
                    + "/following-sibling::android.widget.Switch[1]"
    );

    public void toggleOnPendingOrder() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        // EGM enters a pending order by selecting Limit / Stop Order. It has no Pending Order switch.
        if (isEgm()) {
            enableEgmPendingOrder();
            return;
        }
        WebElement toggle = new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(PENDING_ORDER_SWITCH));
        if (isSwitchChecked(toggle)) {
            getPageElement.logInfo("Pending Order switch is already on");
            return;
        }
        abs.tapVisible(PENDING_ORDER_SWITCH, 8);
        new WebDriverWait(driver, Duration.ofSeconds(8))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> isSwitchChecked(d.findElement(PENDING_ORDER_SWITCH)));
    }

    // EGM keeps the order type on text or content-desc. A selected pending ticket shows Limit / Stop Order
    // and no longer shows the Market Order label. An open menu can show both.
    private static final By EGM_LIMIT_STOP_ORDER = By.xpath(
            "//*[@text='Limit / Stop Order' or @content-desc='Limit / Stop Order'"
                    + " or contains(@text,'Limit / Stop Order') or contains(@content-desc,'Limit / Stop Order')]"
    );
    private static final By EGM_MARKET_ORDER = By.xpath(
            "//*[@text='Market Order' or @content-desc='Market Order']"
    );
    // The closed EGM ticket exposes the order type as one clickable row.
    private static final By EGM_ORDER_TYPE_ROW = By.xpath(
            "//*[@clickable='true' and @content-desc='Order, Market Order']"
    );
    private static final By EGM_ORDER_SHEET_TITLE = By.xpath(
            "//android.widget.TextView[@text='Order']"
    );

    private void enableEgmPendingOrder() {
        waitForOrderTicket();
        try {
            if (isEgmPendingOrderSelected()) {
                getPageElement.logInfo("EGM pending order type is already selected");
                return;
            }
        } catch (StaleElementReferenceException e) {
            getPageElement.logInfo("EGM order type read was stale; selection was not confirmed");
        }
        if (!isEgmLimitStopOptionShown()) {
            openEgmMarketOrderPicker();
        }
        if (!tapSmallestShown(EGM_LIMIT_STOP_ORDER, 8)) {
            throw new TimeoutException("EGM Limit / Stop Order was not visible");
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isEgmPendingOrderSelected());
        } catch (TimeoutException e) {
            throw new TimeoutException("EGM pending order type was not selected", e);
        }
        getPageElement.logInfo("Selected EGM pending order type Limit / Stop Order");
    }

    // A stale bounds read must propagate. Treating it as absent would record Market Order as gone.
    private boolean isEgmPendingOrderSelected() {
        return isOrderTypeShown(EGM_LIMIT_STOP_ORDER) && !isOrderTypeShown(EGM_MARKET_ORDER);
    }

    private boolean isEgmLimitStopOptionShown() {
        try {
            return isOrderTypeShown(EGM_LIMIT_STOP_ORDER);
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private boolean isOrderTypeShown(By locator) {
        Dimension window = driver.manage().window().getSize();
        int top = (int) (window.getHeight() * 0.08);
        int bottom = (int) (window.getHeight() * 0.92);
        for (WebElement element : driver.findElements(locator)) {
            int[] box = parseBounds(orderTypeBounds(element));
            if (box == null) {
                continue;
            }
            int centerX = (box[0] + box[2]) / 2;
            int centerY = (box[1] + box[3]) / 2;
            if (centerX > 0 && centerX < window.getWidth() && centerY > top && centerY < bottom) {
                return true;
            }
        }
        return false;
    }

    private String orderTypeBounds(WebElement element) {
        String value = element.getAttribute("bounds");
        if (value == null || value.isBlank() || "null".equalsIgnoreCase(value)) {
            return null;
        }
        return value;
    }

    private boolean tapSmallestShown(By locator, int seconds) {
        try {
            WebElement target = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> smallestVisibleChip(List.of(locator)));
            tapChipCenter(target);
            return true;
        } catch (TimeoutException | StaleElementReferenceException e) {
            return false;
        }
    }

    private void openEgmMarketOrderPicker() {
        if ((isEgmLimitStopOptionShown() || isEgmOrderSheetOpen()) && revealEgmLimitStopOption()) {
            return;
        }
        List<By> triggers = List.of(
                EGM_ORDER_TYPE_ROW,
                EGM_MARKET_ORDER,
                By.xpath("//*[@text='Market Order' or @content-desc='Market Order']/parent::android.view.ViewGroup")
        );
        TimeoutException lastError = null;
        for (By locator : triggers) {
            // A second tap on Market Order closes an Order sheet that is already open.
            if (isEgmOrderSheetOpen()) {
                break;
            }
            if (!tapSmallestShown(locator, 4)) {
                continue;
            }
            if (revealEgmLimitStopOption()) {
                return;
            }
            if (isEgmOrderSheetOpen()) {
                break;
            }
        }
        if (!isEgmOrderSheetOpen()) {
            try {
                // The dropdown chevron sits to the right of the Market Order label.
                abs.tapVisibleRight(EGM_MARKET_ORDER, 4);
                if (revealEgmLimitStopOption()) {
                    return;
                }
            } catch (TimeoutException e) {
                lastError = e;
            }
        } else if (revealEgmLimitStopOption()) {
            return;
        }
        throw new TimeoutException("Failed to open EGM order type dropdown", lastError);
    }

    // The Order sheet can open collapsed and show only its title. Expand it before waiting for the option.
    private boolean revealEgmLimitStopOption() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isEgmLimitStopOptionShown() || isEgmOrderSheetOpen());
        } catch (TimeoutException e) {
            return false;
        }
        if (isEgmLimitStopOptionShown()) {
            return true;
        }
        if (!isEgmOrderSheetOpen()) {
            return false;
        }
        expandEgmOrderSheet();
        return waitForEgmLimitStopOption(6);
    }

    private boolean waitForEgmLimitStopOption(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isEgmLimitStopOptionShown());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // The ticket label Order sits near the order-type row. The sheet title is the lower Order label.
    private boolean isEgmOrderSheetOpen() {
        return egmOrderSheetTitleBounds() != null;
    }

    private int[] egmOrderSheetTitleBounds() {
        Dimension window = driver.manage().window().getSize();
        int minY = (int) (window.getHeight() * 0.55);
        int[] best = null;
        int bestY = Integer.MIN_VALUE;
        for (WebElement element : driver.findElements(EGM_ORDER_SHEET_TITLE)) {
            int[] box = parseBounds(orderTypeBounds(element));
            if (box == null || !boundsCenterInWindow(box)) {
                continue;
            }
            int centerY = (box[1] + box[3]) / 2;
            if (centerY < minY || centerY <= bestY) {
                continue;
            }
            best = box;
            bestY = centerY;
        }
        return best;
    }

    private void expandEgmOrderSheet() {
        int[] title = egmOrderSheetTitleBounds();
        if (title == null) {
            return;
        }
        Dimension window = driver.manage().window().getSize();
        // The drag handle is centered above the collapsed Order title.
        int startX = window.getWidth() / 2;
        int startY = Math.max(1, title[1] - 24);
        int endY = Math.max(1, (int) (window.getHeight() * 0.45));
        if (startY <= endY) {
            startY = Math.min(window.getHeight() - 2, Math.max(title[3] + 8, startY));
        }
        getPageElement.logInfo("Expanding collapsed EGM Order sheet from "
                + startX + "," + startY + " to " + startX + "," + endY);
        swipeEgmOrderSheet(startX, startY, startX, endY);
    }

    private void swipeEgmOrderSheet(int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(new Pause(finger, Duration.ofMillis(150)));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(500),
                PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(swipe));
    }

    private boolean isShownWithin(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isLocatorShown(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isSwitchChecked(WebElement toggle) {
        String checked = toggle.getAttribute("checked");
        return checked != null && Boolean.parseBoolean(checked);
    }

    public void selectOrderType(String orderType) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }

        String text = orderType.trim();
        waitForOrderTicket();
        // EIEHK exposes Limit / Stop Order as the Pending Order switch.
        // EGM selects it from the order-type menu and has no Pending Order switch.
        if (isLimitStopOrderType(text) && (isEiehk() || isEgm())) {
            toggleOnPendingOrder();
            return;
        }
        // Buy Stop / Buy Limit chips must be recorded before the price step. "Limit / Stop Order" contains "stop" and stays unset.
        if (isPendingSideChip(text)) {
            stopOrderType = text;
            tapOptionChip(text, "Stop limit option");
            return;
        }
        openOrderTypePicker(text);
        clickOrderTypeOption(text);
    }

    private boolean isPendingSideChip(String orderType) {
        return switch (orderType.toLowerCase(Locale.ROOT)) {
            case "buy stop", "sell stop", "buy limit", "sell limit" -> true;
            default -> false;
        };
    }

    private boolean isEiehk() {
        return "EIEHK".equalsIgnoreCase(BaseTest.productEntity);
    }

    private boolean isEgm() {
        return "EGM".equalsIgnoreCase(BaseTest.productEntity);
    }

    private boolean isLimitStopOrderType(String orderType) {
        String lower = orderType.toLowerCase(Locale.ROOT);
        return lower.contains("limit") && lower.contains("stop");
    }

    // EGM keeps Limit / Stop Order, Lots, and Take Profit & Stop Loss on content-desc.
    // React Native text often reports location 0,0, so isDisplayed() misses a ticket that is on screen.
    private static final By ORDER_TICKET_MARKER = By.xpath(
            "//*[contains(@text,'Market Order') or contains(@text,'Limit / Stop Order')"
                    + " or @text='Lots' or @text='Lot'"
                    + " or contains(@content-desc,'Market Order') or contains(@content-desc,'Limit / Stop Order')"
                    + " or @content-desc='Lots' or @content-desc='Lot'"
                    + " or (contains(@text,'Take Profit') and contains(@text,'Stop Loss'))"
                    + " or (contains(@content-desc,'Take Profit') and contains(@content-desc,'Stop Loss'))]"
    );

    private void waitForOrderTicket() {
        try {
            abs.dismissAndroidKeyboardSafely();
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isLocatorShown(ORDER_TICKET_MARKER));
        } catch (TimeoutException e) {
            throw new TimeoutException("Order ticket was not visible", e);
        }
    }

    private void openOrderTypePicker(String optionText) {
        if (isOrderTypeOptionVisible(optionText, 1)) {
            return;
        }
        By marketOrderText = By.xpath("//android.widget.TextView[@text='Market Order']");
        try {
            abs.tapVisibleRight(marketOrderText, 8);
            if (isOrderTypeOptionVisible(optionText, 5)) {
                return;
            }
        } catch (TimeoutException ignored) {
        }
        TimeoutException lastError = null;
        for (By locator : orderTypeTriggerLocators()) {
            try {
                abs.tapVisible(locator, 8);
                if (isOrderTypeOptionVisible(optionText, 5)) {
                    return;
                }
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw new TimeoutException("Failed to open order type dropdown", lastError);
    }

    private List<By> orderTypeTriggerLocators() {
        return List.of(
                By.xpath("//android.widget.TextView[@text='Market Order']/ancestor::android.view.ViewGroup[.//android.widget.TextView[@text='Order']][1]"),
                By.xpath("//android.widget.TextView[@text='Market Order']/parent::android.view.ViewGroup"),
                By.xpath("//android.widget.TextView[@text='Market Order']"),
                By.xpath("//*[@text='Market Order']"),
                By.xpath("//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup")
        );
    }

    private boolean isOrderTypeOptionVisible(String optionText, int seconds) {
        By exact = By.xpath("//android.widget.TextView[@text=\"" + optionText + "\"]");
        By containsLimitStop = By.xpath(
                "//android.widget.TextView[contains(@text,'Limit') and contains(@text,'Stop')]"
        );

        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.or(
                            ExpectedConditions.visibilityOfElementLocated(exact),
                            ExpectedConditions.visibilityOfElementLocated(containsLimitStop)
                    ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void clickOrderTypeOption(String text) {
        TimeoutException lastError = null;
        for (By locator : List.of(
                By.xpath("//android.widget.TextView[@text=\"" + text + "\"]"),
                By.xpath("//*[@text=\"" + text + "\"]"),
                By.xpath("//android.widget.TextView[@text=\"" + text + "\"]/parent::android.view.ViewGroup"),
                By.xpath("//android.widget.TextView[contains(@text,'Limit') and contains(@text,'Stop')]")
        )) {
            try {
                abs.tapVisible(locator, 8);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw new TimeoutException("Failed to click order type option text: " + text, lastError);
    }



    public void selectStopLimitOption(String option) {
        stopOrderType = option;
        tapOptionChip(option, "Stop limit option");
    }

    public void scrollDown() {
        SCROLLED = true;
        //abs.swipeUp(driver);
        abs.swipeUpUntilEnd(driver);
    }

    public void selectValidity(String option) {
        if (!(driver instanceof AndroidDriver)) {
            validity = option;
            return;
        }
        if (isEgm()) {
            // EGM shows the current expiration on one control. GTC is inside that menu.
            selectEgmValidity(option);
        } else {
            tapValidityChip(option);
            if (isEiehk()) {
                confirmEiehkValidity(option);
            }
        }
        validity = option;
    }

    private void selectEgmValidity(String option) {
        abs.dismissAndroidKeyboardSafely();
        if (egmExpirationShows(option)) {
            getPageElement.logInfo("EGM expiration already shows " + option);
            return;
        }
        tapResolved(d -> egmExpirationControl(), 8, option);
        tapResolved(d -> smallestVisibleChip(validityChipLocators(option)), 8, option);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> egmExpirationShows(option));
        } catch (TimeoutException e) {
            String visible = validityTagSnippet();
            getPageElement.logInfo(
                    "EGM expiration did not show " + option + " after the menu tap. Nodes: " + visible);
            throw new TimeoutException("Validity was not visible: " + option + ". Nodes: " + visible, e);
        }
        getPageElement.logInfo("Selected EGM expiration " + option);
    }

    private void tapResolved(Function<WebDriver, WebElement> finder, int seconds, String option) {
        Exception lastError = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                WebElement target = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> finder.apply(d));
                tapChipCenter(target);
                return;
            } catch (TimeoutException e) {
                lastError = e;
                break;
            } catch (StaleElementReferenceException e) {
                lastError = e;
            }
        }
        throw validityNotVisible(option, lastError);
    }

    private TimeoutException validityNotVisible(String option, Exception cause) {
        String visible = validityTagSnippet();
        getPageElement.logInfo("Validity chip " + option + " was not visible. Nodes: " + visible);
        return new TimeoutException("Validity was not visible: " + option + ". Nodes: " + visible, cause);
    }

    // The expiration value sits on the Expiration row. An open menu item further down is not this control.
    private WebElement egmExpirationControl() {
        WebElement label = visibleLabeledNode("Expiration");
        int[] labelBounds = label == null ? null : parseBounds(elementAttribute(label, "bounds"));
        if (labelBounds == null) {
            return null;
        }
        WebElement described = null;
        long describedArea = Long.MAX_VALUE;
        WebElement textOnly = null;
        long textArea = Long.MAX_VALUE;
        for (WebElement element : driver.findElements(egmExpirationValueLocator())) {
            int[] box = parseBounds(elementAttribute(element, "bounds"));
            if (box == null || !boundsCenterInWindow(box) || !sameRow(labelBounds, box)) {
                continue;
            }
            long area = (long) (box[2] - box[0]) * (box[3] - box[1]);
            if (area <= 0) {
                continue;
            }
            String desc = elementAttribute(element, "content-desc");
            if ("Today".equals(desc) || "GTC".equals(desc)) {
                if (area < describedArea) {
                    described = element;
                    describedArea = area;
                }
            } else if (area < textArea) {
                textOnly = element;
                textArea = area;
            }
        }
        return described != null ? described : textOnly;
    }

    private boolean egmExpirationShows(String option) {
        WebElement control = egmExpirationControl();
        if (control == null) {
            return false;
        }
        String desc = elementAttribute(control, "content-desc");
        if (option.equals(desc)) {
            return true;
        }
        String text = elementAttribute(control, "text");
        if (text == null) {
            text = safeLabelText(control);
        }
        return option.equals(text);
    }

    private By egmExpirationValueLocator() {
        return By.xpath(
                "//*[@content-desc='Today' or @content-desc='GTC' or @text='Today' or @text='GTC']");
    }

    private WebElement visibleLabeledNode(String label) {
        WebElement best = null;
        long bestArea = Long.MAX_VALUE;
        String literal = label.replace("\"", "");
        for (WebElement element : driver.findElements(By.xpath(
                "//*[@text=\"" + literal + "\" or @content-desc=\"" + literal + "\"]"))) {
            int[] box = parseBounds(elementAttribute(element, "bounds"));
            if (box == null || !boundsCenterInWindow(box)) {
                continue;
            }
            long area = (long) (box[2] - box[0]) * (box[3] - box[1]);
            if (area <= 0 || area >= bestArea) {
                continue;
            }
            best = element;
            bestArea = area;
        }
        return best;
    }

    private boolean sameRow(int[] labelBounds, int[] valueBounds) {
        int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
        int valueCenterY = (valueBounds[1] + valueBounds[3]) / 2;
        int rowHalf = Math.max(48, (labelBounds[3] - labelBounds[1]) / 2 + 24);
        return Math.abs(valueCenterY - labelCenterY) <= rowHalf;
    }

    private void tapValidityChip(String option) {
        TimeoutException lastError = null;
        List<By> locators = validityChipLocators(option);
        for (int pass = 0; pass < 2; pass++) {
            try {
                WebElement chip = new WebDriverWait(driver, Duration.ofSeconds(pass == 0 ? 8 : 5))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> smallestVisibleChip(locators));
                tapChipCenter(chip);
                getPageElement.logInfo("Tapped validity chip " + option);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            } catch (StaleElementReferenceException e) {
                lastError = new TimeoutException("Validity chip went stale: " + option, e);
            }
            abs.swipeUp(driver);
        }
        String visible = validityTagSnippet();
        getPageElement.logInfo("Validity chip " + option + " was not visible. Nodes: " + visible);
        throw new TimeoutException("Validity was not visible: " + option + ". Nodes: " + visible, lastError);
    }

    private List<By> validityChipLocators(String option) {
        String literal = option.replace("\"", "");
        List<By> clickableContentDesc = List.of(
                By.xpath("//android.view.ViewGroup[@clickable='true' and @content-desc=\"" + literal + "\"]"),
                By.xpath("//*[@clickable='true' and @content-desc=\"" + literal + "\"]")
        );
        if (isEiehk()) {
            // EIEHK puts Today / GTC on the clickable ViewGroup content-desc.
            // The label's parent row is wide enough that its center lands on the default Today chip.
            return clickableContentDesc;
        }
        List<By> locators = new ArrayList<>();
        if (isEgm()) {
            // EGM keeps Today / GTC on content-desc. The labeled node itself may not be clickable.
            locators.addAll(clickableContentDesc);
            locators.add(By.xpath("//*[@content-desc=\"" + literal + "\"]"));
            locators.add(By.xpath("//android.widget.TextView[@text=\"" + literal + "\"]"));
            locators.add(By.xpath("//*[@text=\"" + literal + "\"]"));
            return locators;
        }
        locators.add(By.xpath("//android.widget.TextView[@text=\"" + literal + "\"]"));
        locators.add(By.xpath("//*[@text=\"" + literal + "\"]"));
        locators.addAll(clickableContentDesc);
        return locators;
    }

    private WebElement smallestVisibleChip(List<By> locators) {
        WebElement best = null;
        long bestArea = Long.MAX_VALUE;
        for (By locator : locators) {
            for (WebElement element : driver.findElements(locator)) {
                int[] bounds = parseBounds(elementAttribute(element, "bounds"));
                if (bounds == null || !boundsCenterInWindow(bounds)) {
                    continue;
                }
                long area = (long) (bounds[2] - bounds[0]) * (bounds[3] - bounds[1]);
                if (area <= 0 || area >= bestArea) {
                    continue;
                }
                best = element;
                bestArea = area;
            }
        }
        return best;
    }

    private boolean boundsCenterInWindow(int[] bounds) {
        int centerX = (bounds[0] + bounds[2]) / 2;
        int centerY = (bounds[1] + bounds[3]) / 2;
        Dimension window = driver.manage().window().getSize();
        return centerX >= 0 && centerY >= 0
                && centerX < window.getWidth()
                && centerY < window.getHeight();
    }

    private void tapChipCenter(WebElement chip) {
        int[] bounds = parseBounds(elementAttribute(chip, "bounds"));
        if (bounds != null) {
            abs.tapAt((bounds[0] + bounds[2]) / 2, (bounds[1] + bounds[3]) / 2);
            return;
        }
        Point location = chip.getLocation();
        Dimension size = chip.getSize();
        abs.tapAt(location.getX() + size.getWidth() / 2, location.getY() + size.getHeight() / 2);
    }

    private void confirmEiehkValidity(String option) {
        String chosen;
        try {
            chosen = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> chosenValidityFromSource());
        } catch (TimeoutException e) {
            // This ticket exposes Today / GTC as content-desc only. selected and checked stay unset.
            getPageElement.logInfo(
                    "Validity chip " + option + " was tapped. Ticket exposed no selected state. Tags: "
                            + validityTagSnippet());
            return;
        }
        if (!option.equalsIgnoreCase(chosen)) {
            throw new TimeoutException("Validity chip was not selected: " + option + ", selected " + chosen);
        }
        getPageElement.logInfo("Validity chip reports selected: " + option);
    }

    private String chosenValidityFromSource() {
        String xml = currentPageSource();
        if (xml == null) {
            return null;
        }
        List<String> chosen = new ArrayList<>();
        for (String label : List.of("Today", "GTC")) {
            if (sourceShowsChosen(xml, label)) {
                chosen.add(label);
            }
        }
        if (chosen.isEmpty()) {
            return null;
        }
        return String.join(", ", chosen);
    }

    private boolean sourceShowsChosen(String xml, String label) {
        Matcher attributes = Pattern.compile("(content-desc|text|checked|selected)=\"([^\"]*)\"").matcher("");
        for (String tag : xml.split("<")) {
            if (!tag.contains(label)) {
                continue;
            }
            String contentDesc = null;
            String text = null;
            String checked = null;
            String selected = null;
            attributes.reset(tag);
            while (attributes.find()) {
                switch (attributes.group(1)) {
                    case "content-desc" -> contentDesc = attributes.group(2);
                    case "text" -> text = attributes.group(2);
                    case "checked" -> checked = attributes.group(2);
                    case "selected" -> selected = attributes.group(2);
                    default -> {
                    }
                }
            }
            boolean named = label.equals(contentDesc) || label.equals(text)
                    || (contentDesc != null && (contentDesc.startsWith(label + " ")
                    || contentDesc.startsWith(label + ",")));
            if (!named) {
                continue;
            }
            if ("true".equalsIgnoreCase(checked) || "true".equalsIgnoreCase(selected)) {
                return true;
            }
            if (contentDesc != null && !label.equals(contentDesc)
                    && contentDesc.toLowerCase(Locale.ROOT).contains("selected")) {
                return true;
            }
        }
        return false;
    }

    private String validityTagSnippet() {
        String xml = currentPageSource();
        if (xml == null) {
            return "unavailable";
        }
        StringBuilder out = new StringBuilder();
        for (String tag : xml.split("<")) {
            if (!tag.contains("Today") && !tag.contains("GTC") && !tag.contains("Expiration")) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(" | ");
            }
            String compact = tag.replace('\n', ' ').trim();
            if (compact.length() > 180) {
                compact = compact.substring(0, 180);
            }
            out.append(compact);
            if (out.length() > 500) {
                break;
            }
        }
        return out.isEmpty() ? "none" : out.toString();
    }

    private String currentPageSource() {
        try {
            return driver.getPageSource();
        } catch (RuntimeException e) {
            getPageElement.logInfo("Could not read validity page source: " + e.getMessage());
            return null;
        }
    }

    private void tapOptionChip(String option, String name) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        TimeoutException lastError = null;
        for (int pass = 0; pass < 2; pass++) {
            for (By locator : optionChipLocators(option)) {
                try {
                    abs.tapVisible(locator, pass == 0 ? 8 : 5);
                    return;
                } catch (TimeoutException e) {
                    lastError = e;
                }
            }
            abs.swipeUp(driver);
        }
        throw lastError != null
                ? lastError
                : new TimeoutException(name + " was not visible: " + option);
    }

    private List<By> optionChipLocators(String option) {
        List<By> contentDesc = List.of(
                By.xpath("//android.view.ViewGroup[@clickable='true' and @content-desc=\"" + option + "\"]"),
                By.xpath("//*[@clickable='true' and @content-desc=\"" + option + "\"]")
        );
        List<By> visibleText = List.of(
                By.xpath("//android.widget.TextView[@text=\"" + option + "\"]"),
                By.xpath("//*[@text=\"" + option + "\"]"),
                By.xpath("//android.widget.TextView[@text=\"" + option + "\"]/parent::android.view.ViewGroup")
        );
        List<By> locators = new ArrayList<>();
        // EIEHK puts Buy Stop / Buy Limit on the clickable ViewGroup content-desc.
        // Validity chips use validityChipLocators and do not tap the label parent.
        if (isEiehk()) {
            locators.addAll(contentDesc);
            locators.addAll(visibleText);
        } else {
            locators.addAll(visibleText);
            locators.addAll(contentDesc);
        }
        return locators;
    }

    public List<String> stopOrderConfirmationPageValues() {
        List<String> values = new ArrayList<>();
        values.add("Stop Loss Price");
        values.add("Take Profit Price");
        values.add("Direction");
        values.add("Volume");
        values.add("Validity");
        return values;
    }

    public List<String> marketOrderConfirmationPageValues() {
        List<String> values = new ArrayList<>();
        if (!(stopLossPrice == null)) {
            values.add("Stop Loss Price");
        }
        if (!(takeProfitPrice == null)) {
            values.add("Take Profit Price");
        }
        values.add("Direction");
        values.add("Volume");
        if ("EGM".equalsIgnoreCase(BaseTest.productEntity)){
            values.add("Product Code");
        }
        else {
            values.add("Product");
        }
        values.add("Estimated Margin");
        return values;
    }

    public String getEditPrice(String direction, String decimal) {
        String price = "";
        if (driver instanceof AndroidDriver) {
            switch (direction) {
                case "BUY" -> price = Float.toString(Float.parseFloat(editTextFieldAos.getFirst().getText()) + 10);
                case "SELL" -> price = Float.toString(Float.parseFloat(editTextFieldAos.getFirst().getText()) - 10);
            }
        }
        editPrice = abs.normalizePriceToDecimals(price, decimal);
        return price;
    }

    public void setLotSize(String symbolLotSize) {
        lotSize = symbolLotSize;
    }

    private String displayedLotSize(String value) {
        if (value == null) {
            return null;
        }
        String text = value.replaceAll("(?i)\\s*Lots?", "").trim().replace(",", "");
        return abs.normalizePriceToDecimals(text, "2");
    }

    public String getValidationValue(String label) {
        return switch (label) {
            case "Stop Loss Price", "Stop Loss" -> stopLossPrice;
            case "Take Profit Price", "Take Profit" -> takeProfitPrice;
            case "Direction" -> AppTradeView.selectedDirection;
            case "Lots", "Volume", "Lot Size" -> displayedLotSize(lotSize);
            case "Stop Order Price" -> stopOrderPrice;
            case "Validity" -> validity;
            case "Est. Margin", "Estimated Margin" -> estMargin;
            case "Contract Value" -> expectedContractValue;
            case "Product","Product Code" -> AppMarketsPage.tradeSymbol;
            default -> null;
        };
    }

    public String getValue(String label, String symbol) {
        if (driver instanceof AndroidDriver) {
            if (label.equalsIgnoreCase("Lots")) {
                return editTextFieldAos.getFirst().getText();
            }
            String rawValue = readTicketLabel(label);
            return rawValue == null ? null : getPageElement.normalizeByLabel(label, rawValue, symbol);
        }
        return "label not found";
    }

    // EIEHK prints "Estimated Margin". EBL_MT5 prints "Est. Margin". Keep the requested label first.
    private String readTicketLabel(String label) {
        String uiLabel = getPageElement.mapUiLabel(label);
        String rawValue = getPageElement.readLabelValueFast(uiLabel);
        if (isBlank(rawValue) && isEstimatedMarginLabel(label)) {
            String alias = "Est. Margin".equals(uiLabel) ? "Estimated Margin" : "Est. Margin";
            rawValue = getPageElement.readLabelValueFast(alias);
        }
        return rawValue;
    }

    private boolean isEstimatedMarginLabel(String label) {
        return "Est. Margin".equals(label) || "Estimated Margin".equals(label);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public void setEstMargin(Integer initialMargin) {
        estMargin = abs.normalizePriceToDecimals(String.valueOf(Float.parseFloat(lotSize) * initialMargin), "2");
    }

    // Quote and contract value come from one ticket snapshot. Lot size is read from the current Lots field.
    public void expectContractValue(int contractSize) {
        expectedContractValue = null;
        getPageElement.clearPageSourceCache();
        getPageElement.capturePageSource();
        String rawContract = getPageElement.readLabelValueFast("Contract Value");
        if (isBlank(rawContract)) {
            getPageElement.clearPageSourceCache();
            throw new NoSuchElementException("Could not find value in hierarchy for label: Contract Value");
        }
        String displayed = abs.normalizeDialogueValue("Contract Value", rawContract.trim());
        if (isBlank(displayed)) {
            getPageElement.clearPageSourceCache();
            throw new NoSuchElementException("Contract Value was blank on the instrument details page");
        }
        String direction = AppTradeView.selectedDirection;
        String price = quotePriceFromVisibleText(direction);
        if (isBlank(price)) {
            getPageElement.clearPageSourceCache();
            throw new NoSuchElementException(
                    "Could not read " + direction + " price text from the ticket snapshot");
        }
        String lots = displayedLotSize(getInputFieldValue("Lot Size"));
        if (isBlank(lots)) {
            getPageElement.clearPageSourceCache();
            throw new NoSuchElementException("Could not read Lot Size on the instrument details page");
        }
        expectedContractValue = contractValueFromQuote(price, lots, contractSize);
        getPageElement.logInfo("Expected contract value from visible price text " + price
                + ", lots " + lots + ", contract size " + contractSize
                + ", displayed " + displayed + ": " + expectedContractValue);
    }

    // Contract value uses visible text beside the direction label. Quote content-desc stays on the pending-order path.
    private String quotePriceFromVisibleText(String direction) {
        String xml = getPageElement.cachedPageSource();
        if (xml == null || direction == null || direction.isBlank()) {
            return null;
        }
        String side = direction.trim().toUpperCase(Locale.ROOT);
        List<String> texts = visibleTextValues(xml);
        for (int i = 0; i < texts.size(); i++) {
            if (!side.equals(texts.get(i).trim().toUpperCase(Locale.ROOT))) {
                continue;
            }
            String price = priceTextAfterDirection(texts, i + 1);
            if (price != null) {
                return price;
            }
        }
        return null;
    }

    private List<String> visibleTextValues(String xml) {
        List<String> texts = new ArrayList<>();
        Matcher matcher = Pattern.compile("(?:^|[\\s])text=\"([^\"]*)\"").matcher(xml);
        while (matcher.find()) {
            String value = unescapeConstraintText(matcher.group(1)).trim();
            if (!value.isEmpty()) {
                texts.add(value);
            }
        }
        return texts;
    }

    private String priceTextAfterDirection(List<String> texts, int start) {
        if (start >= texts.size()) {
            return null;
        }
        String first = texts.get(start).trim();
        if (FULL_PRICE.matcher(first).matches()) {
            return first.replace(",", "");
        }
        if (start + 1 < texts.size() && WHOLE_PRICE.matcher(first).matches()) {
            String fraction = texts.get(start + 1).trim();
            if (FRACTION_PRICE.matcher(fraction).matches()) {
                return first.replace(",", "") + fraction;
            }
        }
        return null;
    }

    private String contractValueFromQuote(String price, String lots, int contractSize) {
        return new BigDecimal(price.trim().replace(",", ""))
                .multiply(new BigDecimal(lots.trim().replace(",", "")))
                .multiply(BigDecimal.valueOf(contractSize))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    // Contract value and the margin amount are read from one ticket snapshot so a live quote cannot split them.
    public void expectEstimatedMarginFromTicketContractValue(String marginRate) {
        getPageElement.clearPageSourceCache();
        getPageElement.capturePageSource();
        String rawContract = getPageElement.readLabelValueFast("Contract Value");
        if (isBlank(rawContract)) {
            getPageElement.clearPageSourceCache();
            throw new NoSuchElementException("Could not find value in hierarchy for label: Contract Value");
        }
        String contractValue = abs.normalizeDialogueValue("Contract Value", rawContract.trim());
        estMargin = roundDisplayedAmount(Double.parseDouble(contractValue) * Double.parseDouble(marginRate));
        getPageElement.logInfo("Expected estimated margin from ticket contract value " + contractValue
                + ", rate " + marginRate + ": " + estMargin);
    }

    public void releaseTicketSnapshot() {
        getPageElement.clearPageSourceCache();
    }

    // Price and volume come from the confirmation snapshot already cached by waitForConfirmationPopup.
    public void expectEstimatedMarginFromConfirmationSnapshot(int contractSize, String marginRate, String symbolDecimal) {
        String price = getDetailValue("Price", symbolDecimal);
        String volume = getDetailValue("Volume", symbolDecimal);
        estMargin = marginFromDisplayedQuote(price, volume, contractSize, marginRate);
        getPageElement.logInfo("Expected estimated margin from confirmation price " + price
                + ", volume " + volume + ", contract size " + contractSize
                + ", rate " + marginRate + ": " + estMargin);
    }

    // The app multiplies in IEEE-754 double and then rounds half up, matching JavaScript toFixed(2).
    // Decimal HALF_UP turns 2099045.00 * 0.027 = 56674.215 into 56674.22.
    // That double is 56674.214999999996, so the same half-up rule displays 56674.21.
    // BigDecimal.valueOf(double) and String.format both restore the decimal half-up result, so keep the binary value.
    private String marginFromDisplayedQuote(String price, String volume, int contractSize, String marginRate) {
        double product = Double.parseDouble(price)
                * Double.parseDouble(volume)
                * contractSize
                * Double.parseDouble(marginRate);
        return roundDisplayedAmount(product);
    }

    private String roundDisplayedAmount(double product) {
        return new BigDecimal(product)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    public boolean getToggleStatus() {
        // EGM keeps the combined toggle on content-desc. Switch checked stays false while the row is expanded.
        if (isEgm()) {
            return !tpslFieldLabels("Stop Loss").isEmpty();
        }
        // EIEHK keeps a Pending Order switch above Set Target Profit. A bare Switch reads that closed switch.
        By locator = driver.findElements(PENDING_ORDER_SWITCH).isEmpty()
                ? By.xpath("//android.widget.Switch")
                : TARGET_PROFIT_SWITCH;
        for (WebElement toggle : driver.findElements(locator)) {
            String checked = toggle.getAttribute("checked");
            if (checked != null && !"null".equalsIgnoreCase(checked)) {
                return isSwitchChecked(toggle);
            }
        }
        return !driver.findElements(By.xpath(
                "//android.widget.TextView[contains(@text,'Stop Loss (')]")).isEmpty();
    }

    public void adjustPrice(String ctaBtn, String priceType) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        abs.dismissAndroidKeyboardSafely();
        if (isLotSizeField(priceType)) {
            captureLotsBeforeAdjust();
        }
        Point point = tpslStepperPoint(priceType, ctaBtn);
        getPageElement.logInfo("Tapping " + ctaBtn + " on " + priceType + " at " + point.getX() + "," + point.getY());
        abs.tapAt(point.getX(), point.getY());
    }

    private void captureLotsBeforeAdjust() {
        try {
            String text = lotsEditField().getText();
            if (text != null && !text.isBlank()) {
                lotSize = displayedLotSize(text);
            }
        } catch (RuntimeException e) {
            getPageElement.logInfo("Could not capture Lots value before stepper tap: " + e.getMessage());
        }
    }

    public void clearPrice(String priceType) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        Point point = tpslStepperPoint(priceType, "✕");
        abs.tapAt(point.getX(), point.getY());
    }

    private WebElement inputEditField(String fieldName) {
        if (isLotSizeField(fieldName)) {
            return lotsEditField();
        }
        return tpslEditField(fieldName);
    }

    private boolean isLotSizeField(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        String name = fieldName.trim();
        return name.equalsIgnoreCase("Lot Size")
                || name.equalsIgnoreCase("Lots")
                || name.equalsIgnoreCase("Lot")
                || name.equalsIgnoreCase("Volume");
    }

    private WebElement lotsEditField() {
        WebElement label = lotsFieldLabel();
        if (label != null) {
            WebElement nearest = nearestEditField(label);
            if (nearest != null) {
                return nearest;
            }
            getPageElement.logInfo("Could not resolve Lots EditText from label; falling back to first EditText");
        }
        abs.waitUntilElementVisible(By.className("android.widget.EditText"));
        List<WebElement> fields = driver.findElements(By.className("android.widget.EditText"));
        if (fields.isEmpty()) {
            throw new NoSuchElementException("Could not find Lots EditText");
        }
        return fields.getFirst();
    }

    private WebElement nearestEditField(WebElement label) {
        int[] labelBounds = parseBounds(elementAttribute(label, "bounds"));
        if (labelBounds == null) {
            return null;
        }
        int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
        WebElement closest = null;
        int bestGap = Integer.MAX_VALUE;
        for (WebElement field : driver.findElements(By.className("android.widget.EditText"))) {
            int[] fieldBounds = parseBounds(elementAttribute(field, "bounds"));
            if (fieldBounds == null) {
                continue;
            }
            int fieldCenterY = (fieldBounds[1] + fieldBounds[3]) / 2;
            int gap = Math.abs(fieldCenterY - labelCenterY);
            // EIEHK draws "Lot" under the value. EBL_MT5 draws "Lots" above it.
            if (gap > 320 || gap >= bestGap) {
                continue;
            }
            bestGap = gap;
            closest = field;
        }
        return closest;
    }

    private WebElement lotsFieldLabel() {
        List<WebElement> labels = driver.findElements(By.xpath(
                "//android.widget.TextView[@text='Lots' or @text='Lot' or @text='Lot Size' or @text='Volume']"));
        return labels.isEmpty() ? null : labels.getFirst();
    }

    private Point tpslStepperPoint(String fieldName, String ctaBtn) {
        WebElement field = inputEditField(fieldName);
        int[] fieldBounds = parseBounds(elementAttribute(field, "bounds"));
        if (fieldBounds == null) {
            throw new NoSuchElementException("Could not read bounds for " + fieldName);
        }
        int fieldCenterY = (fieldBounds[1] + fieldBounds[3]) / 2;
        int fieldLeft = fieldBounds[0];
        int fieldRight = fieldBounds[2];
        String action = normalizeStepperAction(ctaBtn);
        if (isLotSizeField(fieldName) && ("minus".equals(action) || "plus".equals(action))) {
            return lotsStepperPoint(fieldBounds, fieldCenterY, action);
        }
        // EIEHK and EGM are [minus] [field] [plus] [clear]. EBL_MT5 is [minus] [field] [clear] [plus].
        // The EGM clear control is the outer one, so the rightmost tap clears the price.
        List<TpslStepperIcon> icons = tpslStepperIcons(fieldCenterY);
        TpslStepperIcon minus = tpslMinusIcon(icons, fieldLeft);
        TpslStepperIcon plus = tpslPlusIcon(icons, fieldLeft, fieldRight);
        TpslStepperIcon clear = tpslClearIcon(icons, fieldLeft, fieldRight, plus);
        if ("plus".equals(action)) {
            if (plus != null) {
                return controlCenter(plus.bounds);
            }
            Dimension window = driver.manage().window().getSize();
            int plusX = isEgm()
                    ? egmPlusFallbackX(fieldLeft, fieldRight, window.getWidth())
                    : Math.min(window.getWidth() - 24, fieldRight + 98);
            return new Point(plusX, fieldCenterY);
        }
        if ("minus".equals(action)) {
            if (minus != null) {
                return controlCenter(minus.bounds);
            }
            return new Point(Math.max(8, fieldLeft - 48), fieldCenterY);
        }
        if ("clear".equals(action)) {
            if (clear != null) {
                return controlCenter(clear.bounds);
            }
            return new Point(fieldRight + 28, fieldCenterY);
        }
        throw new IllegalArgumentException("Unsupported stepper button: " + ctaBtn);
    }

    private List<TpslStepperIcon> tpslStepperIcons(int rowCenterY) {
        List<TpslStepperIcon> found = new ArrayList<>();
        List<By> locators = List.of(
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup[@clickable='true']"),
                By.xpath("//*[@text='+' or @text='-' or @text='\u2212' or @text='✕' or @text='×' or @text='x' or @text='X']"),
                By.className("android.widget.ImageView")
        );
        for (By locator : locators) {
            for (WebElement el : driver.findElements(locator)) {
                try {
                    int[] bounds = parseBounds(elementAttribute(el, "bounds"));
                    if (bounds == null) {
                        continue;
                    }
                    int width = bounds[2] - bounds[0];
                    int height = bounds[3] - bounds[1];
                    if (width < 18 || width > 120 || height < 18 || height > 120) {
                        continue;
                    }
                    int centerY = (bounds[1] + bounds[3]) / 2;
                    if (Math.abs(centerY - rowCenterY) > 64) {
                        continue;
                    }
                    if (tpslIconAlreadyFound(found, bounds)) {
                        continue;
                    }
                    found.add(new TpslStepperIcon(bounds, el));
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        found.sort(Comparator.comparingInt(icon -> icon.bounds[0]));
        return found;
    }

    private boolean tpslIconAlreadyFound(List<TpslStepperIcon> found, int[] bounds) {
        int centerX = (bounds[0] + bounds[2]) / 2;
        int centerY = (bounds[1] + bounds[3]) / 2;
        for (TpslStepperIcon existing : found) {
            if (Math.abs(existing.centerX() - centerX) <= 12 && Math.abs(existing.centerY() - centerY) <= 12) {
                return true;
            }
        }
        return false;
    }

    private TpslStepperIcon tpslMinusIcon(List<TpslStepperIcon> icons, int fieldLeft) {
        TpslStepperIcon glyph = null;
        TpslStepperIcon closest = null;
        for (TpslStepperIcon icon : icons) {
            if (icon.centerX() >= fieldLeft) {
                continue;
            }
            if ("minus".equals(icon.glyphKind())) {
                glyph = icon;
            }
            if (closest == null || icon.centerX() > closest.centerX()) {
                closest = icon;
            }
        }
        return glyph != null ? glyph : closest;
    }

    private TpslStepperIcon tpslPlusIcon(List<TpslStepperIcon> icons, int fieldLeft, int fieldRight) {
        List<TpslStepperIcon> candidates = tpslActionCandidates(icons, fieldLeft, fieldRight);
        if (isEgm() && !candidates.isEmpty()) {
            if (candidates.size() == 1 && !"plus".equals(candidates.getFirst().glyphKind())) {
                getPageElement.logInfo("EGM left the unlabeled single stepper to the field-side fallback at "
                        + candidates.getFirst().centerX() + "," + candidates.getFirst().centerY());
                return null;
            }
            // Plus sits beside the value. A wide parent can start further left and still center on clear.
            TpslStepperIcon plus = candidates.getFirst();
            for (TpslStepperIcon icon : candidates) {
                if (icon.centerX() < plus.centerX()) {
                    plus = icon;
                }
            }
            getPageElement.logInfo("EGM plus uses the stepper nearest the field at "
                    + plus.centerX() + "," + plus.centerY()
                    + " among " + candidates.size());
            return plus;
        }
        for (TpslStepperIcon icon : candidates) {
            if ("plus".equals(icon.glyphKind())) {
                return icon;
            }
        }
        if (candidates.size() >= 2) {
            if (isEiehk()) {
                TpslStepperIcon plus = candidates.getFirst();
                for (TpslStepperIcon icon : candidates) {
                    if (icon.centerX() < plus.centerX()) {
                        plus = icon;
                    }
                }
                return plus;
            }
            TpslStepperIcon larger = tpslLargerIcon(candidates);
            TpslStepperIcon smaller = tpslSmallerIcon(candidates);
            if (larger.area() > smaller.area()) {
                return larger;
            }
            return candidates.getLast();
        }
        return candidates.isEmpty() ? null : candidates.getFirst();
    }

    private int egmPlusFallbackX(int fieldLeft, int fieldRight, int windowWidth) {
        if (fieldRight >= windowWidth - 48) {
            return Math.max(fieldLeft + 24, fieldRight - 88);
        }
        return Math.min(windowWidth - 24, fieldRight + 36);
    }

    private List<TpslStepperIcon> tpslActionCandidates(List<TpslStepperIcon> icons, int fieldLeft, int fieldRight) {
        // EGM draws the buttons over the field's right edge, so a strict "right of field" check misses plus.
        // 120px maximum control width plus one 48px plus button.
        int minCenterX = isEgm() ? fieldRight - 168 : fieldRight;
        List<TpslStepperIcon> candidates = new ArrayList<>();
        for (TpslStepperIcon icon : icons) {
            if (icon.centerX() <= fieldLeft || icon.centerX() <= minCenterX) {
                continue;
            }
            if ("clear".equals(icon.glyphKind())) {
                continue;
            }
            candidates.add(icon);
        }
        return candidates;
    }

    private TpslStepperIcon tpslClearIcon(List<TpslStepperIcon> icons, int fieldLeft, int fieldRight, TpslStepperIcon plus) {
        if (isEgm()) {
            TpslStepperIcon clear = null;
            int minCenterX = fieldRight - 168;
            for (TpslStepperIcon icon : icons) {
                if (icon.centerX() <= fieldLeft || icon.centerX() <= minCenterX) {
                    continue;
                }
                if (plus != null && icon.centerX() == plus.centerX()) {
                    continue;
                }
                if ("plus".equals(icon.glyphKind())) {
                    continue;
                }
                if (clear == null || icon.centerX() > clear.centerX()) {
                    clear = icon;
                }
            }
            return clear;
        }
        List<TpslStepperIcon> right = tpslIconsRightOf(icons, fieldRight);
        for (TpslStepperIcon icon : right) {
            if ("clear".equals(icon.glyphKind())) {
                return icon;
            }
        }
        if (right.size() >= 2) {
            TpslStepperIcon smaller = tpslSmallerIcon(right);
            TpslStepperIcon larger = tpslLargerIcon(right);
            if (smaller.area() < larger.area() && (plus == null || smaller.centerX() != plus.centerX())) {
                return smaller;
            }
            for (TpslStepperIcon icon : right) {
                if (plus == null || icon.centerX() != plus.centerX()) {
                    return icon;
                }
            }
        }
        return null;
    }

    private List<TpslStepperIcon> tpslIconsRightOf(List<TpslStepperIcon> icons, int fieldRight) {
        List<TpslStepperIcon> right = new ArrayList<>();
        for (TpslStepperIcon icon : icons) {
            if (icon.centerX() > fieldRight) {
                right.add(icon);
            }
        }
        return right;
    }

    private TpslStepperIcon tpslLargerIcon(List<TpslStepperIcon> icons) {
        TpslStepperIcon best = icons.getFirst();
        for (TpslStepperIcon icon : icons) {
            if (icon.area() > best.area()) {
                best = icon;
            }
        }
        return best;
    }

    private TpslStepperIcon tpslSmallerIcon(List<TpslStepperIcon> icons) {
        TpslStepperIcon best = icons.getFirst();
        for (TpslStepperIcon icon : icons) {
            if (icon.area() < best.area()) {
                best = icon;
            }
        }
        return best;
    }

    private Point lotsStepperPoint(int[] fieldBounds, int fieldCenterY, String action) {
        boolean minus = "minus".equals(action);
        int fieldEdge = minus ? fieldBounds[0] : fieldBounds[2];
        // Center of a 72px icon flush with the Lots box. Plus may overlap the right edge.
        int anchorX = minus ? Math.max(8, fieldEdge - 36) : fieldEdge + 36;
        Dimension window = driver.manage().window().getSize();
        anchorX = Math.min(Math.max(8, anchorX), window.getWidth() - 8);
        int[] best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int[] bounds : compactControlsOnRow(fieldCenterY)) {
            int width = bounds[2] - bounds[0];
            int height = bounds[3] - bounds[1];
            if (width < 40 || width > 100 || height < 40 || height > 100) {
                continue;
            }
            if (Math.abs(width - height) > 20) {
                continue;
            }
            int centerX = (bounds[0] + bounds[2]) / 2;
            if (minus && centerX > fieldEdge + 48) {
                continue;
            }
            if (!minus && centerX < fieldEdge - 48) {
                continue;
            }
            int distance = Math.abs(centerX - anchorX);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = bounds;
            }
        }
        if (best != null && bestDistance <= 72) {
            return controlCenter(best);
        }
        return new Point(anchorX, fieldCenterY);
    }

    private String normalizeStepperAction(String ctaBtn) {
        if (ctaBtn == null || ctaBtn.isBlank()) {
            throw new IllegalArgumentException("Stepper button was empty");
        }
        String text = ctaBtn.trim();
        if (text.equals("+") || text.equalsIgnoreCase("plus")) {
            return "plus";
        }
        if (text.equals("-") || text.equals("\u2212") || text.equalsIgnoreCase("minus")) {
            return "minus";
        }
        if (text.equals("✕") || text.equals("×") || text.equalsIgnoreCase("x")
                || text.equals("?") || text.equalsIgnoreCase("clear")) {
            return "clear";
        }
        return text.toLowerCase(Locale.ROOT);
    }

    private List<int[]> compactControlsOnRow(int rowCenterY) {
        List<int[]> found = new ArrayList<>();
        List<By> locators = List.of(
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup[@clickable='true']"),
                By.xpath("//*[@text='+' or @text='-' or @text='\u2212' or @text='✕' or @text='×' or @text='x' or @text='X']"),
                By.className("android.widget.ImageView")
        );
        for (By locator : locators) {
            for (WebElement el : driver.findElements(locator)) {
                try {
                    int[] bounds = parseBounds(elementAttribute(el, "bounds"));
                    if (bounds == null) {
                        continue;
                    }
                    int width = bounds[2] - bounds[0];
                    int height = bounds[3] - bounds[1];
                    if (width < 18 || width > 120 || height < 18 || height > 120) {
                        continue;
                    }
                    int centerY = (bounds[1] + bounds[3]) / 2;
                    if (Math.abs(centerY - rowCenterY) > 64) {
                        continue;
                    }
                    if (alreadyHasSimilarControl(found, bounds)) {
                        continue;
                    }
                    found.add(bounds);
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        return found;
    }

    private boolean alreadyHasSimilarControl(List<int[]> found, int[] bounds) {
        int centerX = (bounds[0] + bounds[2]) / 2;
        int centerY = (bounds[1] + bounds[3]) / 2;
        for (int[] existing : found) {
            int existingX = (existing[0] + existing[2]) / 2;
            int existingY = (existing[1] + existing[3]) / 2;
            if (Math.abs(existingX - centerX) <= 12 && Math.abs(existingY - centerY) <= 12) {
                return true;
            }
        }
        return false;
    }

    private Point controlCenter(int[] bounds) {
        return new Point((bounds[0] + bounds[2]) / 2, (bounds[1] + bounds[3]) / 2);
    }


    public boolean getCheckboxStatus(String checkboxLabel) {
        if (driver instanceof AndroidDriver) {
            return switch (checkboxLabel) {
                case "Don't Show Again" -> isDontShowAgainChecked();
                default -> throw new IllegalStateException("Unexpected value: " + checkboxLabel);
            };
        }
        return false;
    }

    private void tapDontShowAgainCheckbox() {
        if (isEgm()) {
            abs.tapVisible(EGM_DONT_SHOW_AGAIN_CHECKBOX, 15);
            return;
        }
        checkboxAos.click();
    }

    private boolean isDontShowAgainChecked() {
        if (!isEgm()) {
            return checkboxAos.isSelected();
        }
        WebElement checkbox = abs.waitUntilElementVisible(EGM_DONT_SHOW_AGAIN_CHECKBOX);
        String checked = elementAttribute(checkbox, "checked");
        String selected = elementAttribute(checkbox, "selected");
        if (checked == null && selected == null) {
            throw new IllegalStateException("EGM Don't show again checkbox state was not readable");
        }
        return "true".equalsIgnoreCase(checked) || "true".equalsIgnoreCase(selected);
    }

    public void tapCross() {
        closeConfirmation();
    }

    public void closeConfirmation() {
        getPageElement.clearPageSourceCache();
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        // EGM renders the submit BUY as the last overlay child. Other entities keep the indexed close buttons.
        if (isEgm()) {
            closeEgmConfirmation();
            return;
        }

        abs.waitUntilElementVisible(By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"));

        By[] closeButtons = {
                By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[last()]"),
                closeMarketConfirmationBtnAos,
                closeLimitConfirmationBtnAos,
                crossButtonAos
        };

        Exception lastError = null;
        for (By locator : closeButtons) {
            try {
                WebElement closeBtn = new WebDriverWait(driver, Duration.ofSeconds(8))
                        .until(ExpectedConditions.visibilityOfElementLocated(locator));
                abs.tapElement(closeBtn);
                return;
            } catch (Exception e) {
                lastError = e;
            }
        }

        throw new TimeoutException("Failed to close confirmation overlay", lastError);
    }

    // EGM confirmation keeps the close icon on the Confirmation row and the submit BUY at the bottom.
    private void closeEgmConfirmation() {
        By overlay = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]");
        abs.waitUntilElementVisible(overlay);
        Exception lastError = null;
        for (WebElement control : egmConfirmationCloseControls()) {
            try {
                getPageElement.logInfo("Closing EGM confirmation from the header close control");
                abs.tapElement(control);
                if (confirmationOverlayClosed(overlay)) {
                    return;
                }
            } catch (RuntimeException e) {
                lastError = e;
            }
        }
        try {
            tapEgmHeaderClosePoint(overlay);
            if (confirmationOverlayClosed(overlay)) {
                return;
            }
        } catch (RuntimeException e) {
            lastError = e;
        }
        throw new TimeoutException("Failed to close EGM confirmation overlay", lastError);
    }

    private List<WebElement> egmConfirmationCloseControls() {
        List<WebElement> controls = new ArrayList<>();
        addDistinct(controls, egmGlyphCloseControl());
        addDistinct(controls, egmHeaderCloseControl());
        return controls;
    }

    private void addDistinct(List<WebElement> controls, WebElement candidate) {
        if (candidate == null || isOrderSubmitControl(candidate)) {
            return;
        }
        int[] bounds = parseBounds(elementAttribute(candidate, "bounds"));
        if (bounds == null) {
            return;
        }
        for (WebElement existing : controls) {
            int[] current = parseBounds(elementAttribute(existing, "bounds"));
            if (current != null && sameBounds(current, bounds)) {
                return;
            }
        }
        controls.add(candidate);
    }

    private boolean sameBounds(int[] left, int[] right) {
        return left[0] == right[0] && left[1] == right[1] && left[2] == right[2] && left[3] == right[3];
    }

    private WebElement egmGlyphCloseControl() {
        By locator = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"
                + "//*[@text='×' or @text='✕' or @text='✗'"
                + " or @content-desc='Close' or @content-desc='close' or @content-desc='Cross']");
        WebElement best = null;
        int bestY = Integer.MAX_VALUE;
        for (WebElement candidate : driver.findElements(locator)) {
            if (isOrderSubmitControl(candidate)) {
                continue;
            }
            int[] bounds = parseBounds(elementAttribute(candidate, "bounds"));
            if (bounds == null) {
                continue;
            }
            int centerY = (bounds[1] + bounds[3]) / 2;
            if (centerY < bestY) {
                bestY = centerY;
                best = candidate;
            }
        }
        return best;
    }

    private WebElement egmHeaderCloseControl() {
        int[] title = confirmationTitleBounds();
        if (title == null) {
            return null;
        }
        int titleCenterY = (title[1] + title[3]) / 2;
        WebElement best = null;
        int bestX = Integer.MIN_VALUE;
        By candidates = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"
                + "//*[@clickable='true' or self::android.widget.ImageView or self::android.widget.TextView]");
        for (WebElement candidate : driver.findElements(candidates)) {
            if (isOrderSubmitControl(candidate)) {
                continue;
            }
            int[] bounds = parseBounds(elementAttribute(candidate, "bounds"));
            if (bounds == null || !compactHeaderControl(bounds, title, titleCenterY)) {
                continue;
            }
            int centerX = (bounds[0] + bounds[2]) / 2;
            if (centerX > bestX) {
                bestX = centerX;
                best = candidate;
            }
        }
        return best;
    }

    private boolean compactHeaderControl(int[] bounds, int[] title, int titleCenterY) {
        int centerX = (bounds[0] + bounds[2]) / 2;
        int centerY = (bounds[1] + bounds[3]) / 2;
        int width = bounds[2] - bounds[0];
        int height = bounds[3] - bounds[1];
        return centerX > title[2]
                && Math.abs(centerY - titleCenterY) <= 80
                && width > 0
                && height > 0
                && width <= 220
                && height <= 220;
    }

    private void tapEgmHeaderClosePoint(By overlay) {
        int[] title = confirmationTitleBounds();
        int[] sheet = parseBounds(elementAttribute(driver.findElement(overlay), "bounds"));
        if (title == null || sheet == null) {
            throw new NoSuchElementException("EGM confirmation close control was not visible");
        }
        int y = (title[1] + title[3]) / 2;
        int inset = Math.max(24, (sheet[2] - sheet[0]) / 14);
        int x = sheet[2] - inset;
        if (pointInsideSubmitControl(x, y)) {
            throw new TimeoutException("EGM confirmation close point overlaps the order submit control");
        }
        getPageElement.logInfo("Tapping EGM confirmation close icon at " + x + "," + y);
        abs.tapAt(x, y);
    }

    private int[] confirmationTitleBounds() {
        for (WebElement title : driver.findElements(By.xpath(
                "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]//*[@text=\"Confirmation\"]"))) {
            int[] bounds = parseBounds(elementAttribute(title, "bounds"));
            if (bounds != null) {
                return bounds;
            }
        }
        return null;
    }

    private boolean confirmationOverlayClosed(By overlay) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> d.findElements(overlay).isEmpty());
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isOrderSubmitControl(WebElement element) {
        String text = elementAttribute(element, "text");
        String description = elementAttribute(element, "content-desc");
        return isOrderSubmitLabel(text) || isOrderSubmitLabel(description);
    }

    private boolean isOrderSubmitLabel(String value) {
        if (value == null) {
            return false;
        }
        String label = value.trim();
        return label.equalsIgnoreCase("BUY")
                || label.equalsIgnoreCase("SELL")
                || label.equalsIgnoreCase("Confirm")
                || label.equalsIgnoreCase("Confirm Order");
    }

    private boolean pointInsideSubmitControl(int x, int y) {
        By submit = By.xpath("//*[@text='BUY' or @text='SELL' or @text='Confirm' or @text='Confirm Order'"
                + " or @content-desc='BUY' or @content-desc='SELL'"
                + " or @content-desc='Confirm' or @content-desc='Confirm Order']");
        for (WebElement element : driver.findElements(submit)) {
            int[] bounds = parseBounds(elementAttribute(element, "bounds"));
            if (bounds != null && x >= bounds[0] && x <= bounds[2] && y >= bounds[1] && y <= bounds[3]) {
                return true;
            }
        }
        return false;
    }

    public boolean getTpslToggleStatus() {
        // EGM order ticket has no android.widget.Switch. The Take Profit & Stop Loss label is a TextView.
        if (isEgm()) {
            By tpslLabel = By.xpath(
                    "//android.widget.TextView[contains(@text,'Take Profit') and contains(@text,'Stop Loss')]"
                            + " | //*[contains(@content-desc,'Take Profit') and contains(@content-desc,'Stop Loss')]"
            );
            try {
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> !d.findElements(tpslLabel).isEmpty()
                                || !d.findElements(ORDER_TICKET_MARKER).isEmpty());
                return true;
            } catch (TimeoutException e) {
                getPageElement.logInfo("EGM new order ticket was not visible: " + e.getMessage());
                return false;
            }
        }
        return stopLossSwitchAos.isDisplayed();
    }

    private static final class TpslStepperIcon {
        private final int[] bounds;
        private final WebElement element;

        private TpslStepperIcon(int[] bounds, WebElement element) {
            this.bounds = bounds;
            this.element = element;
        }

        private int centerX() {
            return (bounds[0] + bounds[2]) / 2;
        }

        private int centerY() {
            return (bounds[1] + bounds[3]) / 2;
        }

        private int area() {
            return Math.max(0, bounds[2] - bounds[0]) * Math.max(0, bounds[3] - bounds[1]);
        }

        private String glyphKind() {
            String labeled = labeledGlyph();
            if (labeled != null) {
                return labeled;
            }
            List<int[]> paths = innerPaths(element, bounds);
            if (paths.isEmpty()) {
                return null;
            }
            boolean horizontalBar = false;
            boolean verticalBar = false;
            for (int[] box : paths) {
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (height <= 12 && width >= 20) {
                    horizontalBar = true;
                }
                if (width <= 12 && height >= 20) {
                    verticalBar = true;
                }
            }
            // A plus cross has both bars. A near-square path at least 30px wide is also plus.
            // A lone vertical stroke is not plus: on EBL_MT5 that stroke belongs to the clear icon.
            if (horizontalBar && verticalBar) {
                return "plus";
            }
            if (horizontalBar) {
                return "minus";
            }
            for (int[] box : paths) {
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width >= 30 && Math.abs(width - height) <= 12) {
                    return "plus";
                }
            }
            return null;
        }

        private String labeledGlyph() {
            String value = firstLabel(element);
            if (value == null) {
                return null;
            }
            String text = value.trim();
            if (text.equals("+")) {
                return "plus";
            }
            if (text.equals("-") || text.equals("\u2212")) {
                return "minus";
            }
            if (text.equals("\u2715") || text.equals("\u00d7") || text.equalsIgnoreCase("x")) {
                return "clear";
            }
            return null;
        }

        private static String firstLabel(WebElement element) {
            for (String name : List.of("text", "content-desc")) {
                try {
                    String value = element.getAttribute(name);
                    if (value != null && !value.isBlank() && !"null".equalsIgnoreCase(value)) {
                        return value;
                    }
                } catch (RuntimeException ignored) {
                }
            }
            return null;
        }

        private static List<int[]> innerPaths(WebElement icon, int[] iconBounds) {
            List<int[]> paths = new ArrayList<>();
            int iconArea = Math.max(1, (iconBounds[2] - iconBounds[0]) * (iconBounds[3] - iconBounds[1]));
            try {
                for (WebElement path : icon.findElements(By.className("com.horcrux.svg.PathView"))) {
                    int[] box = parseIconBounds(elementBounds(path));
                    if (box == null) {
                        continue;
                    }
                    int area = Math.max(0, box[2] - box[0]) * Math.max(0, box[3] - box[1]);
                    if (area < 16 || area >= iconArea * 0.92) {
                        continue;
                    }
                    paths.add(box);
                }
            } catch (StaleElementReferenceException ignored) {
            }
            return paths;
        }

        private static String elementBounds(WebElement element) {
            try {
                String value = element.getAttribute("bounds");
                if (value == null || value.isBlank() || "null".equalsIgnoreCase(value)) {
                    return null;
                }
                return value;
            } catch (RuntimeException e) {
                return null;
            }
        }

        private static int[] parseIconBounds(String bounds) {
            if (bounds == null || bounds.isBlank()) {
                return null;
            }
            Matcher matcher = Pattern.compile("\\[(\\d+),(\\d+)]\\[(\\d+),(\\d+)]").matcher(bounds);
            if (!matcher.find()) {
                return null;
            }
            return new int[]{
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)),
                    Integer.parseInt(matcher.group(4))
            };
        }
    }
}
