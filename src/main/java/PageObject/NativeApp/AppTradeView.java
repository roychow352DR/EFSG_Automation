package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BaseTest;
import utils.GetPageElement;

import java.time.Duration;
import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppTradeView {

    private final AppiumDriver driver;
    private final MobileAbstractComponents abs;
    private final GetPageElement getPageElement;
    private Integer egmOpenCardsBeforeClose;
    public static String stopLossPrice;
    public static String stopOrderPrice;
    public static String stopOrderType;
    public static String takeProfitPrice;
    public static String selectedDirection;
    public static String lotSize;
    public static String executedPrice;
    public static String openPositionOpenPrice;
    public static String openOrderTargetPrice;
    public static String validity;
    public static String editPrice;
    public static int positionsCount = 0;
    public static int pendingOrdersCount = 0;
    public static String firstPositionRowText = "";
    public static String firstPendingOrderRowText = "";

    public static void resetCapturedOrderValues() {
        stopLossPrice = null;
        stopOrderPrice = null;
        stopOrderType = null;
        takeProfitPrice = null;
        selectedDirection = null;
        lotSize = null;
        executedPrice = null;
        openPositionOpenPrice = null;
        openOrderTargetPrice = null;
        validity = null;
        editPrice = null;
        positionsCount = 0;
        pendingOrdersCount = 0;
        firstPositionRowText = "";
        firstPendingOrderRowText = "";
    }

    public AppTradeView(AppiumDriver driver) {
        this.driver = driver;
        abs = new MobileAbstractComponents(driver);
        PageFactory.initElements(driver, this);
        this.getPageElement = new GetPageElement(driver);

    }



    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup")
    List<WebElement> rowsOnPositionTabAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.widget.TextView")
    List<WebElement> rowsOnPendingOrdersTabAos;

//    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[3]/android.view.ViewGroup")
//    WebElement detailsButton;

    private final By detailsButton = By.xpath("//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[3]/android.view.ViewGroup");

//    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[1]")
//    WebElement crossButtonAos;

    private final By crossButtonAos = By.xpath("//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[1]");

//    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[14]")
//    WebElement cancelOrderButtonAos;

    private final By cancelOrderButtonAos = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[14]");

    @FindBy(xpath = "(//android.widget.TextView[@text=\"Close Position\"])[2]/parent::android.view.ViewGroup")
    WebElement closePositionAos;

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[11]")
    WebElement confirmClosePositionBtnAos;

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.widget.TextView")
    List<WebElement> dialogueTextAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup")
    WebElement editPositionButtonAos;

    @FindBy(xpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]" +
            "/android.widget.FrameLayout/android.view.ViewGroup/android.view.ViewGroup[3]/android.view.ViewGroup/" +
            "android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup/android.view.ViewGroup[2]")
    WebElement closePositionBtnInDetailsAos;

    @FindBy(xpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout" +
            "/android.view.ViewGroup/android.view.ViewGroup[3]/android.view.ViewGroup/android.view.ViewGroup" +
            "/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup")
    WebElement closePositionBtnWithLotsAos;


    private final By backBtnAos = By.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout" +
            "/android.view.ViewGroup/android.view.ViewGroup[3]/android.view.ViewGroup/android.view.ViewGroup" +
            "/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]");

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[15]")
    WebElement closeDialogueBtnAos;

    private final By positionsTabAos = By.xpath("//android.widget.HorizontalScrollView/android.view.ViewGroup/android.view.View[2]");



    public void selectDirection(String direction) {
        selectedDirection = direction;
        resetLeftoverTpslValues();
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        TimeoutException lastError = null;
        boolean ticketOpen = isOrderTicketVisible();
        for (By locator : directionLocators(direction)) {
            try {
                // Quote chips use content-desc "BUY, 4312, .32". Submit CTA is exact "BUY" and must not be used here.
                if (ticketOpen) {
                    abs.tapVisible(locator, 15);
                } else {
                    abs.tapBottomMost(locator, 15);
                }
                System.out.println("Tapped direction quote: " + direction + " ticketOpen=" + ticketOpen);
                requireTradingAppStillForeground(direction);
                waitForOrderTicket();
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Direction was not visible: " + direction);
    }

    // A tap on the system navigation bar brings the previous app forward. Fail before another locator runs there.
    private void requireTradingAppStillForeground(String direction) {
        if (!(driver instanceof AndroidDriver androidDriver)) {
            return;
        }
        String expected = expectedAndroidPackage(androidDriver);
        if (expected == null || expected.isBlank()) {
            return;
        }
        String current = foregroundPackage(androidDriver);
        if (expected.equals(current)) {
            // The previous app can take the foreground a frame after the tap.
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            current = foregroundPackage(androidDriver);
        }
        if (!expected.equals(current)) {
            throw new IllegalStateException("Direction tap left the app. direction=" + direction
                    + " currentPackage=" + current + " expectedPackage=" + expected);
        }
    }

    private String foregroundPackage(AndroidDriver androidDriver) {
        try {
            return androidDriver.getCurrentPackage();
        } catch (RuntimeException e) {
            throw new IllegalStateException("Direction tap could not read the foreground package", e);
        }
    }

    private String expectedAndroidPackage(AndroidDriver androidDriver) {
        if (BaseTest.appConfig != null) {
            try {
                String configured = BaseTest.appConfig.getAndroidPackage();
                if (configured != null && !configured.isBlank()) {
                    return configured;
                }
            } catch (RuntimeException ignored) {
                // Fall back to the session capability when the entity has no package mapping.
            }
        }
        Object capability = androidDriver.getCapabilities().getCapability("appium:appPackage");
        if (!(capability instanceof String)) {
            capability = androidDriver.getCapabilities().getCapability("appPackage");
        }
        return capability instanceof String value ? value : null;
    }

    public void tapDirectionQuote(String direction) {
        if (!(driver instanceof AndroidDriver)) {
            tapIosDirectionQuote(direction);
            return;
        }
        selectedDirection = direction;
        resetLeftoverTpslValues();
        TimeoutException lastError = null;
        boolean ticketOpen = isOrderTicketVisible();
        for (By locator : directionLocators(direction)) {
            try {
                // Quote chips use content-desc "BUY, 4312, .32". Submit CTA is exact "BUY" and must not be used here.
                if (ticketOpen) {
                    abs.tapVisible(locator, 15);
                } else {
                    abs.tapBottomMost(locator, 15);
                }
                System.out.println("Tapped direction quote without waiting for the order ticket: " + direction
                        + " ticketOpen=" + ticketOpen);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        throw new TimeoutException("Direction quote was not visible: " + direction);
    }

    public String getVisiblePageContent(String expectedContent) {
        if (!(driver instanceof AndroidDriver)) {
            return new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> observedExactIosContent(expectedContent));
        }
        return new WebDriverWait(driver, Duration.ofSeconds(20))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> observedExactContent(expectedContent));
    }

    public void dismissVisibleGate(String expectedContent) {
        if (!(driver instanceof AndroidDriver)) {
            dismissIosVisibleGate(expectedContent);
            return;
        }
        // Close the gate before teardown so the next cold start does not reopen this overlay.
        pressAndroidBack();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> observedExactContent(expectedContent) == null);
        } catch (TimeoutException e) {
            throw new TimeoutException("Registration gate was still visible after back: " + expectedContent, e);
        }
    }

    private void tapIosDirectionQuote(String direction) {
        if (direction == null || direction.isBlank()) {
            throw new IllegalArgumentException("Direction was blank");
        }
        selectedDirection = direction;
        resetLeftoverTpslValues();
        String prefix = iosPredicateLiteral(direction + " ");
        By locator = AppiumBy.iOSNsPredicateString(
                "name BEGINSWITH " + prefix + " OR label BEGINSWITH " + prefix);
        WebElement quote = new WebDriverWait(driver, Duration.ofSeconds(15))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> bottomMostIosElementOnScreen(locator));
        tapIosElement(quote);
        System.out.println("Tapped iOS direction quote without waiting for the order ticket: " + direction);
    }

    private String observedExactIosContent(String expectedContent) {
        String literal = xpathLiteral(expectedContent);
        By locator = By.xpath(
                "//XCUIElementTypeStaticText[@name=" + literal
                        + " or @label=" + literal
                        + " or @value=" + literal + "]");
        for (WebElement element : driver.findElements(locator)) {
            try {
                if (!iosElementOnScreen(element)) {
                    continue;
                }
                String name = elementAttribute(element, "name");
                if (expectedContent.equals(name)) {
                    return name;
                }
                String label = elementAttribute(element, "label");
                if (expectedContent.equals(label)) {
                    return label;
                }
                String value = elementAttribute(element, "value");
                if (expectedContent.equals(value)) {
                    return value;
                }
            } catch (StaleElementReferenceException ignored) {
                // Hierarchy can refresh while the registration gate is opening.
            }
        }
        return null;
    }

    private void dismissIosVisibleGate(String expectedContent) {
        tapIosGateBack();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> observedExactIosContent(expectedContent) == null);
        } catch (TimeoutException e) {
            throw new TimeoutException("Registration gate was still visible after iOS back: " + expectedContent, e);
        }
    }

    private void tapIosGateBack() {
        By namedBack = AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeButton' AND (name == 'Back' OR label == 'Back')");
        WebElement back = firstIosElementOnScreen(namedBack);
        if (back == null) {
            // EBL iOS registration gate exposes an unnamed header chevron at the observed bounds.
            back = firstIosHeaderBackControl();
        }
        if (back == null) {
            throw new TimeoutException("iOS registration gate back control was not visible");
        }
        tapIosElement(back);
    }

    private WebElement firstIosHeaderBackControl() {
        Dimension window = driver.manage().window().getSize();
        for (WebElement element : driver.findElements(By.xpath("//XCUIElementTypeOther"))) {
            try {
                String name = elementAttribute(element, "name");
                if (name != null) {
                    continue;
                }
                Point location = element.getLocation();
                Dimension size = element.getSize();
                if (size.getWidth() < 20 || size.getWidth() > 40
                        || size.getHeight() < 40 || size.getHeight() > 60) {
                    continue;
                }
                if (location.getX() < 0 || location.getX() > 40) {
                    continue;
                }
                if (location.getY() < 40 || location.getY() > Math.min(120, window.getHeight() / 5)) {
                    continue;
                }
                return element;
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private WebElement bottomMostIosElementOnScreen(By locator) {
        WebElement best = null;
        int maxY = Integer.MIN_VALUE;
        for (WebElement element : driver.findElements(locator)) {
            if (!iosElementOnScreen(element)) {
                continue;
            }
            int centerY = element.getLocation().getY() + element.getSize().getHeight() / 2;
            if (centerY >= maxY) {
                maxY = centerY;
                best = element;
            }
        }
        return best;
    }

    private WebElement firstIosElementOnScreen(By locator) {
        for (WebElement element : driver.findElements(locator)) {
            if (iosElementOnScreen(element)) {
                return element;
            }
        }
        return null;
    }

    private boolean iosElementOnScreen(WebElement element) {
        try {
            Point location = element.getLocation();
            Dimension size = element.getSize();
            if (size.getWidth() <= 0 || size.getHeight() <= 0) {
                return false;
            }
            Dimension window = driver.manage().window().getSize();
            int centerX = location.getX() + size.getWidth() / 2;
            int centerY = location.getY() + size.getHeight() / 2;
            return centerX >= 0 && centerX < window.getWidth()
                    && centerY >= 0 && centerY < window.getHeight();
        } catch (StaleElementReferenceException e) {
            throw e;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private void tapIosElement(WebElement element) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        abs.tapAt(
                location.getX() + Math.max(1, size.getWidth() / 2),
                location.getY() + Math.max(1, size.getHeight() / 2)
        );
    }

    private String iosPredicateLiteral(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    private String observedExactContent(String expectedContent) {
        String literal = xpathLiteral(expectedContent);
        By locator = By.xpath("//*[@text=" + literal + " or @content-desc=" + literal + "]");
        for (WebElement element : driver.findElements(locator)) {
            try {
                if (!isDisplayedOnScreen(element)) {
                    continue;
                }
                String text = observedText(element);
                if (expectedContent.equals(text)) {
                    return text;
                }
                String contentDesc = elementAttribute(element, "content-desc");
                if (expectedContent.equals(contentDesc)) {
                    return contentDesc;
                }
            } catch (StaleElementReferenceException ignored) {
                // Hierarchy can refresh while the registration gate is opening.
            }
        }
        return null;
    }

    private String observedText(WebElement element) {
        String text = elementAttribute(element, "text");
        if (text != null) {
            return text;
        }
        try {
            String raw = element.getText();
            if (raw == null || raw.isBlank() || "null".equalsIgnoreCase(raw)) {
                return null;
            }
            return raw;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private boolean isDisplayedOnScreen(WebElement element) {
        try {
            if (element.isDisplayed()) {
                return true;
            }
        } catch (StaleElementReferenceException e) {
            throw e;
        } catch (RuntimeException ignored) {
            // React Native nodes often report isDisplayed false while bounds are on screen.
        }
        int[] box = visibleBox(element);
        if (box == null) {
            return false;
        }
        Dimension window = driver.manage().window().getSize();
        return box[0] < window.getWidth()
                && box[1] < window.getHeight()
                && box[2] > 0
                && box[3] > 0;
    }

    private String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        StringBuilder literal = new StringBuilder("concat(");
        String[] parts = value.split("'", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                literal.append(", \"'\", ");
            }
            literal.append("'").append(parts[i]).append("'");
        }
        literal.append(')');
        return literal.toString();
    }

    private void waitForOrderTicket() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                        "//android.widget.TextView[@text='Market Order' or @text='Limit / Stop Order' or @text='Lots' or @text='Lot']"
                )));
    }

    private boolean isOrderTicketVisible() {
        return !driver.findElements(By.xpath(
                "//android.widget.TextView[(@text='Market Order' or @text='Limit / Stop Order' or @text='Lots' or @text='Lot') and @displayed='true']"
        )).isEmpty();
    }

    private List<By> directionLocators(String direction) {
        return List.of(
                By.xpath("//*[@clickable='true' and starts-with(@content-desc,'" + direction + ",')]"),
                By.xpath("//android.view.ViewGroup[@clickable='true' and starts-with(@content-desc,'" + direction + ",')]"),
                By.xpath("//android.widget.TextView[@text='" + direction
                        + "']/parent::android.view.ViewGroup[@clickable='true' and starts-with(@content-desc,'"
                        + direction + ",')]"),
                By.xpath("//android.widget.TextView[@text=\"" + direction + "\"]/parent::android.view.ViewGroup[@clickable='true']"),
                By.xpath("//*[@text=\"" + direction + "\"]")
        );
    }

    private void resetLeftoverTpslValues() {
        AppInstrumentDetailsPage.stopOrderType = "";
        AppInstrumentDetailsPage.stopLossPrice = null;
        AppInstrumentDetailsPage.takeProfitPrice = null;
        AppInstrumentDetailsPage.stopOrderPrice = null;
        AppInstrumentDetailsPage.SCROLLED = false;
        stopLossPrice = null;
        takeProfitPrice = null;
        stopOrderType = null;
        stopOrderPrice = null;
    }


    public String getStopLossPrice(String direction, String symbolDecimal) {
        String price = "";
        WebElement text;
        selectedDirection = direction;
        switch (selectedDirection) {
            case "BUY" -> {
                text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Stop Loss (≤\")]"));
                price = Float.toString(Float.parseFloat(text.getText().split("≤")[1].trim().split("\\)")[0]) - 25);
            }
            case "SELL" -> {
                text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Stop Loss (≥\")]"));
                price = Float.toString(Float.parseFloat(text.getText().split("≥")[1].trim().split("\\)")[0]) + 25);
            }
        }
        String formattedPrice = abs.normalizePriceToDecimals(price, symbolDecimal);
        stopLossPrice = formattedPrice;
        return formattedPrice;
    }

    public String getTakeProfitPrice(String direction, String symbolDecimal) {
        String price = "";
        WebElement text;
        selectedDirection = direction;
        switch (selectedDirection) {
            case "BUY" -> {
                text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Take Profit (≥\")]"));
                price = Float.toString(Float.parseFloat(text.getText().split("≥")[1].trim().split("\\)")[0]) + 25);
            }
            case "SELL" -> {
                text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Take Profit (≤\")]"));
                price = Float.toString(Float.parseFloat(text.getText().split("≤")[1].trim().split("\\)")[0]) - 25);
            }
        }
        String formattedPrice = abs.normalizePriceToDecimals(price, symbolDecimal);
        takeProfitPrice = formattedPrice;
        return formattedPrice;
    }

    public String getStopOrderPrice(String direction, String stopOrderType) {
        String price = "";
        WebElement text;
        selectedDirection = direction;
        if (stopOrderType.contains("Stop")) {
            switch (selectedDirection) {
                case "BUY" -> {
                    text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Price (≥\")]"));
                    price = Float.toString(Float.parseFloat(text.getText().split("≥")[1].trim().split("\\)")[0]) + 25);
                }
                case "SELL" -> {
                    text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Price (≤\")]"));
                    price = Float.toString(Float.parseFloat(text.getText().split("≤")[1].trim().split("\\)")[0]) - 25);
                }
            }
        } else if (stopOrderType.contains("Limit")) {
            switch (selectedDirection) {
                case "BUY" -> {
                    text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Price (≤\")]"));
                    price = Float.toString(Float.parseFloat(text.getText().split("≤")[1].trim().split("\\)")[0]) - 25);
                }
                case "SELL" -> {
                    text = driver.findElement(By.xpath("//android.widget.TextView[contains(@text,\"Price (≥\")]"));
                    price = Float.toString(Float.parseFloat(text.getText().split("≥")[1].trim().split("\\)")[0]) + 25);
                }
            }
        }
        stopOrderPrice = price;
        return price;
    }

    public void tapsButton(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        if (buttonName.contains("Cancel Order") || buttonName.contains("Close Position")
                || buttonName.contains("Edit Position") || buttonName.contains("Modify Order")) {
            tapBottomAction(buttonName);
            return;
        }
        driver.findElement(By.xpath(
                "(//android.widget.TextView[@text=\"" + buttonName + "\"])[2]/parent::android.view.ViewGroup")).click();
    }

    public void tapsButtonOnConfirm(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        if (buttonName.contains("Position") || buttonName.contains("Modify") || buttonName.contains("Cancel Order")) {
            By overlayButton = By.xpath(
                    "//android.view.ViewGroup[@resource-id='RNE__Overlay']//*[@text='" + buttonName + "']");
            try {
                abs.tapBottomMost(overlayButton, 10);
            } catch (TimeoutException e) {
                tapBottomAction(buttonName);
            }
            return;
        }
        driver.findElement(By.xpath(
                "(//android.widget.TextView[@text=\"" + buttonName + "\"])[2]/parent::android.view.ViewGroup")).click();
    }

    private void tapBottomAction(String buttonName) {
        By label = By.xpath("//*[@text='" + buttonName + "' or @content-desc='" + buttonName + "']");
        for (int swipe = 0; swipe < 3; swipe++) {
            try {
                abs.tapBottomMost(label, swipe == 0 ? 8 : 3);
                getPageElement.logInfo("Tapped bottom action " + buttonName);
                return;
            } catch (TimeoutException e) {
                abs.swipeUp(driver);
            }
        }
        Dimension window = driver.manage().window().getSize();
        getPageElement.logInfo("Bottom action " + buttonName + " not found; tapping fallback");
        abs.tapAt(window.getWidth() / 2, (int) (window.getHeight() * 0.90));
    }

//    public String getDetailValue(String value) {
//        List<WebElement> text = driver.findElements(By.className("android.widget.TextView"));
//        abs.waitUtilAllElementFind(text);
//        for (int i = 0; i < text.size(); i++) {
//            if (text.get(i).getText().equalsIgnoreCase(value)) {
//                if (value.equalsIgnoreCase("Volume")) {
//                    return text.get(i + 1).getText().split("Lots")[0].trim();
//                }
//                return text.get(i + 1).getText();
//            }
//        }
//        return null;
//    }

    public String getDetailValue(String value) {
        String uiLabel = getPageElement.mapUiLabel(value);
        String rawValue = getPageElement.resolveLabelValue(uiLabel);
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

    public String getPositionValue(String value, String symbolDecimal) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(100));
        wait.ignoring(StaleElementReferenceException.class);

        try {
            return wait.until(d -> {
                List<WebElement> elements = d.findElements(By.className("android.widget.TextView"));
                List<String> texts = new ArrayList<>();

                for (WebElement element : elements) {
                    String text = element.getText();
                    if (text != null && !text.trim().isEmpty()) {
                        texts.add(text.trim());
                    }
                }

                for (int i = 0; i < texts.size(); i++) {
                    String currentLabel = texts.get(i);

                    if (currentLabel != null && currentLabel.equalsIgnoreCase(value)) {
                        for (int j = i + 1; j < Math.min(i + 4, texts.size()); j++) {
                            String candidate = texts.get(j);

                            if (candidate == null || candidate.isBlank()) {
                                continue;
                            }

                            if (candidate.equalsIgnoreCase(value)) {
                                continue;
                            }

                            if (value.equalsIgnoreCase("Take Profit Price") || value.equalsIgnoreCase("Stop Loss Price")) {
                                return abs.normalizePriceToDecimals(candidate, symbolDecimal);
                            }

                            return abs.normalizeDialogueValue(value, candidate);
                        }
                    }
                }

                return null;
            });
        } catch (TimeoutException e) {
            return null;
        }
    }

//    public String getPositionValueByLabel(String label, String symbolDecimal) {
//        final int maxAttempts = 5;
//
//        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
//            try {
//                String xml = driver.getPageSource();
//                List<String> texts = abs.extractTextViewTexts(xml);
//
//                for (int i = 0; i < texts.size() - 1; i++) {
//                    if (label.equals(texts.get(i))) {
//                        String rawValue = texts.get(i + 1);
//                        if (rawValue == null || rawValue.trim().isEmpty()) {
//                            return null;
//                        }
//
//                        rawValue = rawValue.trim();
//
//                        return isPriceLabel(label)
//                                ? abs.normalizePriceToDecimals(rawValue, symbolDecimal)
//                                : abs.normalizeDialogueValue(label, rawValue);
//                    }
//                }
//
//                return null;
//
//            } catch (Exception e) {
//                if (attempt == maxAttempts) {
//                    throw e;
//                }
//                abs.sleep(250);
//            }
//        }
//
//        return null;
//    }


    public String getPositionValueByLabel(String label, String symbolDecimal) {
        getPageElement.waitAndCaptureIfNeeded(getPageElement.positionDetailsTitle(), 10);
        String uiLabel = getPageElement.mapPositionDetailsLabel(label);
        String rawValue = getPageElement.readLabelValueFast(uiLabel);
        if (rawValue == null || rawValue.isBlank()) {
            throw new NoSuchElementException("Could not find value in hierarchy for label: " + uiLabel);
        }
        getPageElement.logInfo("Resolved raw value for " + uiLabel + ": " + rawValue);
        String normalized = getPageElement.normalizeByLabel(label, rawValue.trim(), symbolDecimal);
        // EGM prints Buy/Sell. Other entities print BUY/SELL. Compare both as uppercase.
        if ("Direction".equals(label) && normalized != null) {
            return normalized.toUpperCase(Locale.ROOT);
        }
        return normalized;
    }

    public void waitForPositionDetails() {
        getPageElement.waitAndCapturePositionDetails();
    }




    public String getValidationValue(String label) {
        return switch (label) {
//            case "Stop Loss Price" -> String.format("%.2f", Double.parseDouble(stopLossPrice));
//            case "Take Profit Price" -> String.format("%.2f", Double.parseDouble(takeProfitPrice));
            case "Stop Loss Price" -> stopLossPrice;
            case "Take Profit Price" -> takeProfitPrice;
            case "Direction" -> selectedDirection;
            case "Volume" -> getPageElement.canonicalizeVolume(lotSize);
            case "Stop Order Price" -> stopOrderPrice;
            case "Validity" -> validity;
            default -> null;
        };
    }

    public String getLotSize() {
        // return driver.findElement(By.className("android.widget.EditText")).getText();
        return driver.findElements(By.className("android.widget.EditText")).getFirst().getText();
    }

    public void getDirection() {
        List<WebElement> direction = driver.findElements(By.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.ViewGroup" +
                "/android.view.ViewGroup[3]/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[2]/" +
                "android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup"));
        for (WebElement element : direction) {
            if (element.isSelected()) {
            }
        }
    }

    public boolean getPositionDetail(String positionDetail) {
        for (WebElement element : rowsOnPositionTabAos) {
            if (element.getText().equalsIgnoreCase(positionDetail)) {
                return true;
            }
        }
        return false;
    }

    public void getExecutedPrice() {
        executedPrice = getDetailValue("Price");
    }

    public void tapCtaButton(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        retryOnStale(() -> {
            if ("detail".equals(buttonName) && detailsFormVisible()) {
                return;
            }
            hideAndroidKeyboard();
            waitUntilOverlayGone();
            dismissTradeConfirmIfShown();
            waitUntilOverlayGone();
            waitForTradeRowArea();
            switch (buttonName) {
                case "detail" -> openRowDetails();
                case "close" -> tapCloseRowCta();
                case "edit" -> openEditPosition();
                case "cancel" -> openCancelConfirmation();
            }
        });
    }

    // Opens the cancel confirmation for the pending order created in this scenario and leaves it open.
    private void openCancelConfirmation() {
        if (!isPendingOrderFlow()) {
            throw new TimeoutException("Cancel CTA requires a pending order on the trade view");
        }
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        String displayedType = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        if (direction.isBlank() || price == null || price.isBlank() || displayedType == null) {
            throw new TimeoutException("Created pending order identity was missing for the cancel CTA");
        }
        revealListForCurrentOrder();
        waitForPendingListRow();
        int[] row;
        try {
            String targetPrice = price.trim();
            row = new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> createdPendingOrderRow(displayedType, direction, targetPrice));
        } catch (TimeoutException e) {
            getPageElement.logInfo("Pending order row was not visible for " + direction
                    + " " + displayedType + " at " + price.trim());
            throw new TimeoutException("Created pending order row was not visible for the cancel CTA", e);
        }
        Point cancel = ctaFromRightmostIcons("cancel", compactIconsOnRow(row[1], row[1] + row[3]));
        if (cancel == null) {
            throw new TimeoutException("Cancel icon was not shown on the created pending order row");
        }
        getPageElement.logInfo("Tapping cancel CTA at icon " + cancel.getX() + "," + cancel.getY());
        abs.tapAt(cancel.getX(), cancel.getY());
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isCancelOrderPromptVisible());
        } catch (TimeoutException e) {
            throw new TimeoutException(
                    "Cancel confirmation dialogue was not shown after tapping the cancel CTA", e);
        }
    }

    public String confirmationDialogueTitle() {
        if (!(driver instanceof AndroidDriver)) {
            throw new UnsupportedOperationException("Cancel confirmation dialogue is implemented for Android");
        }
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isCancelOrderPromptVisible() ? topOverlayText() : null);
        } catch (TimeoutException e) {
            return null;
        }
    }

    public void confirmVisibleCancelOrder() {
        if (!(driver instanceof AndroidDriver)) {
            throw new UnsupportedOperationException("Cancel confirmation dialogue is implemented for Android");
        }
        confirmCancelPendingOrderDialogue();
    }

    private String displayedPendingOrderType(String storedType) {
        if (storedType == null || storedType.isBlank()) {
            return null;
        }
        String lower = storedType.toLowerCase(Locale.ROOT);
        if (lower.contains("stop")) {
            return "Stop";
        }
        if (lower.contains("limit")) {
            return "Limit";
        }
        return null;
    }

    private String topOverlayText() {
        String best = null;
        int bestY = Integer.MAX_VALUE;
        for (WebElement element : safeFindElements(By.xpath(
                "//*[@resource-id='RNE__Overlay']/android.widget.TextView"))) {
            try {
                if (!element.isDisplayed()) {
                    continue;
                }
                String text = element.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                int y = element.getLocation().getY();
                if (y < bestY) {
                    bestY = y;
                    best = text.trim();
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private void dismissTradeConfirmIfShown() {
        By overlay = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]");
        if (safeFindElements(overlay).isEmpty()) {
            return;
        }
        if (!safeFindElements(By.xpath(
                "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"
                        + "//*[@text='Close Position' or @text='Cancel Order']")).isEmpty()) {
            return;
        }
        String direction = selectedDirection == null || selectedDirection.isBlank() ? "BUY" : selectedDirection;
        try {
            abs.tapBottomMost(By.xpath(
                    "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]//*[@text='" + direction + "']"), 5);
        } catch (TimeoutException ignored) {
            closeDialogue();
        }
    }

    private void openEditPosition() {
        hideAndroidKeyboard();
        waitUntilOverlayGone();
        if (isEditOrModifyUiVisible()) {
            return;
        }
        if (isEgm() && isPendingOrderFlow()) {
            openEgmPendingModify();
            return;
        }
        if (isEgm() && !isPendingOrderFlow()) {
            openEgmModifyPosition();
            return;
        }
        revealListForCurrentOrder();
        waitForFirstListRowReady();
        waitForOpenPositionRow();
        for (int attempt = 1; attempt <= 3; attempt++) {
            leaveWrongPageAfterEditTap();
            if (isEditOrModifyUiVisible()) {
                return;
            }
            int[] row = resolveTradeRowBounds();
            Point fromIcons = row == null ? null : ctaFromRightmostIcons(
                    "edit", compactIconsOnRow(row[1], row[1] + row[3]));
            if (fromIcons != null) {
                getPageElement.logInfo("Tapping edit CTA at icon "
                        + fromIcons.getX() + "," + fromIcons.getY());
                abs.tapAt(fromIcons.getX(), fromIcons.getY());
                if (isEditOrModifyOpen(5)) {
                    return;
                }
            }
            if (tryClickRowCta(rowEditLocators()) && isEditOrModifyOpen(5)) {
                return;
            }
            Point fromDirection = editPointBesideDirectionLabel();
            if (fromDirection != null) {
                getPageElement.logInfo("Tapping edit CTA beside direction at "
                        + fromDirection.getX() + "," + fromDirection.getY());
                abs.tapAt(fromDirection.getX(), fromDirection.getY());
                if (isEditOrModifyOpen(5)) {
                    return;
                }
            }
            getPageElement.logInfo("Edit CTA attempt " + attempt + " did not open Edit or Modify");
            if (isEditOrModifyUiVisible()) {
                return;
            }
            revealListForCurrentOrder();
            waitForFirstListRowReady();
        }
        throw new TimeoutException("Edit or Modify page did not open after tapping the edit CTA");
    }

    private void waitForOpenPositionRow() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> firstOpenPositionRowBounds() != null);
        } catch (TimeoutException ignored) {
        }
    }

    private Point editPointBesideDirectionLabel() {
        return ctaPointBesideDirectionLabel("edit");
    }

    private Point ctaPointBesideDirectionLabel(String buttonName) {
        Dimension window = driver.manage().window().getSize();
        int minY = listAreaTopY();
        int maxLabelWidth = (int) (window.getWidth() * 0.28);
        int maxLabelHeight = px(40);
        int bestY = Integer.MAX_VALUE;
        Point best = null;
        int x = rowCtaX(buttonName, window.getWidth());
        for (WebElement el : safeFindElements(By.xpath(
                "//*[@text='BUY' or @text='SELL' or @text='Buy' or @text='Sell']"))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY - 10) {
                    continue;
                }
                if (size.getHeight() > maxLabelHeight || size.getWidth() > maxLabelWidth) {
                    continue;
                }
                if (size.getWidth() <= 0 || size.getHeight() < 8) {
                    continue;
                }
                if (rowLooksLikeTicket(location.getY() - 12, location.getY() + size.getHeight() + 12)) {
                    continue;
                }
                if (location.getY() < bestY) {
                    bestY = location.getY();
                    best = new Point(x, location.getY() + Math.max(8, size.getHeight() / 2));
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private void ensurePositionsList() {
        if (firstOpenPositionRowBounds() != null) {
            return;
        }
        tapListTab("Positions");
    }

    private void leaveWrongPageAfterEditTap() {
        if (isEditOrModifyUiVisible()) {
            return;
        }
        if (headerTitleInTree("Close Position") || bottomActionLabelPresent("Close Position")
                || headerTitleInTree("Position Details") || headerTitleInTree("Pending Order Details")
                || headerVisibleByBounds("Open Position Details")
                || isPageTitleVisible("Close Position") || isPageTitleVisible("Position Details")
                || isPageTitleVisible("Pending Order Details")) {
            tapBackChevron();
        }
    }

    private boolean isEditOrModifyOpen(int seconds) {
        if (seconds <= 0) {
            return isEditOrModifyUiVisible();
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isEditOrModifyUiVisible());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isEditOrModifyUiVisible() {
        return isEditPositionUiVisible()
                || headerTitleInTree("Modify Order")
                || bottomActionLabelPresent("Modify Order")
                || isPageTitleVisible("Edit Position")
                || isPageTitleVisible("Modify Order");
    }

    private boolean isPageTitleVisible(String title) {
        try {
            for (WebElement el : safeFindElements(By.xpath(
                    "//*[@text='" + title + "' or @content-desc='" + title + "']"))) {
                if (el.isDisplayed()) {
                    return true;
                }
            }
            return false;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private boolean isPendingOrderFlow() {
        String type = AppInstrumentDetailsPage.stopOrderType;
        return type != null && !type.isBlank();
    }

    private void revealListForCurrentOrder() {
        tapListTab(isPendingOrderFlow() ? "Pending Orders" : "Positions");
    }

    private void revealOtherOrderList() {
        tapListTab(isPendingOrderFlow() ? "Positions" : "Pending Orders");
    }

    private void tapListTab(String tabName) {
        waitForTradeRowArea();
        Point point = compactTabPoint(tabName);
        if (point == null) {
            point = estimatedTabPoint(tabName);
        }
        getPageElement.logInfo("Tapping list tab " + tabName + " at " + point.getX() + "," + point.getY());
        abs.tapAt(point.getX(), point.getY());
    }

    private Point estimatedTabPoint(String tabName) {
        Dimension window = driver.manage().window().getSize();
        int y = Math.max(80, listAreaTopY() - 28);
        double ratio = "Pending Orders".equals(tabName) ? 0.38 : 0.14;
        return new Point((int) (window.getWidth() * ratio), y);
    }

    private Point compactTabPoint(String tabName) {
        Dimension window = driver.manage().window().getSize();
        Point best = null;
        int bestY = Integer.MAX_VALUE;
        int maxHeight = Math.max(120, (int) (window.getHeight() * 0.08));
        int maxWidth = (int) (window.getWidth() * 0.7);
        for (WebElement el : safeFindElements(tabNameLocator(tabName))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (size.getHeight() < 8 || size.getHeight() > maxHeight) {
                    continue;
                }
                if (size.getWidth() <= 0 || size.getWidth() > maxWidth) {
                    continue;
                }
                int x = location.getX() + size.getWidth() / 2;
                int y = location.getY() + size.getHeight() / 2;
                if (location.getY() < bestY) {
                    bestY = location.getY();
                    best = new Point(x, y);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private By tabNameLocator(String tabName) {
        if ("Pending Orders".equals(tabName)) {
            return By.xpath("//*[@text='Pending Orders' or @content-desc='Pending Orders'"
                    + " or contains(@text,'Pending') or contains(@content-desc,'Pending')]");
        }
        return By.xpath("//*[@text='" + tabName + "' or @content-desc='" + tabName + "']");
    }

    private void retryOnStale(Runnable action) {
        StaleElementReferenceException lastError = null;
        for (int attempt = 1; attempt <= 5; attempt++) {
            try {
                action.run();
                return;
            } catch (StaleElementReferenceException e) {
                lastError = e;
                try {
                    Thread.sleep(300);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
        throw lastError;
    }

    private List<WebElement> safeFindElements(By locator) {
        try {
            return driver.findElements(locator);
        } catch (StaleElementReferenceException e) {
            return List.of();
        }
    }

    private boolean tryClickRowCta(List<By> locators) {
        try {
            clickBottomRowCta(locators);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void openRowDetails() {
        if (detailsFormVisible()) {
            return;
        }
        if (isEgm() && isPendingOrderFlow()) {
            openEgmPendingDetails();
            return;
        }
        if (isEgm() && !isPendingOrderFlow()) {
            openEgmPositionDetails();
            return;
        }
        waitForFirstListRow();
        if (openRowAction("detail", this::detailsFormVisible)) {
            return;
        }
        if (detailsFormVisible()) {
            return;
        }
        throw new TimeoutException("Details page did not open after tapping the detail CTA");
    }

    private boolean isHeaderVisible(String header, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isHeaderPresent(header));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isHeaderPresent(String header) {
        return topHeaderLabel(header) != null;
    }

    private WebElement topHeaderLabel(String header) {
        try {
            Dimension window = driver.manage().window().getSize();
            int maxHeaderY = (int) (window.getHeight() * 0.40);
            WebElement best = null;
            int bestY = Integer.MAX_VALUE;
            for (WebElement el : driver.findElements(By.xpath(
                    "//*[@text='" + header + "' or @content-desc='" + header + "']"))) {
                if (!el.isDisplayed()) {
                    continue;
                }
                Dimension size = el.getSize();
                int y = el.getLocation().getY();
                // Full-width RN titles are valid headers; the bottom CTA is excluded by maxHeaderY.
                if (y < maxHeaderY && size.getHeight() <= 160 && y < bestY) {
                    bestY = y;
                    best = el;
                }
            }
            return best;
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private void waitUntilOverlayGone() {
        By overlay = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]");
        if (safeFindElements(overlay).isEmpty()) {
            return;
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6))
                    .ignoring(StaleElementReferenceException.class)
                    .until(ExpectedConditions.invisibilityOfElementLocated(overlay));
        } catch (TimeoutException ignored) {
        }
    }

    private void waitForTradeRowArea() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !safeFindElements(By.xpath("//*[@text='Positions']")).isEmpty()
                            || !safeFindElements(By.xpath("//*[@text='Pending Orders']")).isEmpty());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean detailsFormVisible() {
        if (!safeFindElements(By.xpath(
                "//*[contains(@text,'Order Detail') or contains(@content-desc,'Order Detail')"
                        + " or @text='Position Details' or @content-desc='Position Details'"
                        + " or @text='Position Detail' or @content-desc='Position Detail'"
                        + " or @text='Open Position Details' or @content-desc='Open Position Details'"
                        + " or @text='Target Price' or @text='Product Name' or @text='Cancel Order']"
        )).isEmpty()) {
            return true;
        }
        try {
            return !driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Order Detail\")")).isEmpty()
                    || !driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Order Detail\")")).isEmpty();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private List<By> rowCloseLocators() {
        List<By> locators = new ArrayList<>(rowCtaLocators(1, crossButtonAos));
        locators.add(By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup"
                        + "/android.view.ViewGroup/android.view.ViewGroup[1]//android.widget.ImageView"));
        locators.add(By.xpath(
                "//*[@content-desc='close' or @content-desc='Close' or @content-desc='Cancel']"));
        return locators;
    }

    private List<By> rowEditLocators() {
        return rowCtaLocators(2);
    }

    private List<By> rowDetailLocators() {
        return rowCtaLocators(3, detailsButton);
    }

    private List<By> rowCtaLocators(int index, By... extras) {
        List<By> locators = new ArrayList<>();
        for (String row : Arrays.asList("[1]", "[2]", "")) {
            String rowStep = row.isEmpty() ? "" : row;
            locators.add(By.xpath(
                    "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup"
                            + rowStep + "/android.view.ViewGroup/android.view.ViewGroup[" + index + "]/android.view.ViewGroup"));
            locators.add(By.xpath(
                    "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup"
                            + rowStep + "/android.view.ViewGroup/android.view.ViewGroup[" + index + "]"));
        }
        locators.addAll(Arrays.asList(extras));
        return locators;
    }

    private void clickRowCta(List<By> locators) {
        TimeoutException lastError = null;
        for (By locator : locators) {
            try {
                abs.tapVisible(locator);
                return;
            } catch (StaleElementReferenceException e) {
                lastError = new TimeoutException("Row CTA went stale", e);
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null ? lastError : new TimeoutException("Row CTA was not visible");
    }

    private void clickBottomRowCta(List<By> locators) {
        if (tapRowCtaWhenVisible(locators, 15)) {
            return;
        }
        for (int swipe = 0; swipe < 3; swipe++) {
            abs.swipeUp(driver);
            if (tapRowCtaWhenVisible(locators, 8)) {
                return;
            }
        }
        throw new TimeoutException("Row CTA was not visible");
    }

    private boolean tapRowCtaWhenVisible(List<By> locators, int seconds) {
        try {
            Point point = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> listRowCtaPoint(locators));
            abs.tapAt(point.getX(), point.getY());
            return true;
        } catch (StaleElementReferenceException e) {
            return false;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private Point listRowCtaPoint(List<By> locators) {
        List<Point> visible = visibleCtaPoints(locators);
        if (visible.isEmpty()) {
            return null;
        }
        int minY = listAreaTopY() - 36;
        Point inList = null;
        int bestListY = Integer.MAX_VALUE;
        Point bottomMost = null;
        int maxY = Integer.MIN_VALUE;
        for (Point point : visible) {
            if (point.getY() >= minY && point.getY() < bestListY) {
                bestListY = point.getY();
                inList = point;
            }
            if (point.getY() >= maxY) {
                maxY = point.getY();
                bottomMost = point;
            }
        }
        return inList != null ? inList : bottomMost;
    }

    private boolean tapFirstRowCta(String buttonName) {
        try {
            Point point = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> firstRowCtaPoint(buttonName));
            System.out.println("Tapping " + buttonName + " CTA at " + point.getX() + "," + point.getY());
            abs.tapAt(point.getX(), point.getY());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void waitForFirstListRow() {
        waitForFirstListRow(4);
    }

    private void waitForFirstListRowReady() {
        waitForFirstListRow(10);
    }

    private void waitForFirstListRow(int seconds) {
        try {
            if (listRowReady()) {
                return;
            }
        } catch (StaleElementReferenceException ignored) {
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> listRowReady());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean listRowReady() {
        if (resolveTradeRowBounds() != null) {
            return true;
        }
        if (!isEgm()) {
            return false;
        }
        if (isPendingOrderFlow() && !egmPendingCancelHits().isEmpty()) {
            return true;
        }
        return topEgmCloseButton() != null;
    }

    private Point firstRowCtaPoint(String buttonName) {
        return rowCtaPoint(buttonName, firstListRowBounds());
    }

    private int[] firstListRowBounds() {
        int[] fromSymbol = rowBoundsAroundSymbol();
        if (fromSymbol != null) {
            return fromSymbol;
        }
        int minY = listAreaTopY();
        Dimension window = driver.manage().window().getSize();
        int[] best = null;
        int bestY = Integer.MAX_VALUE;
        for (WebElement el : safeFindElements(By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup"))) {
            try {
                if (!el.isDisplayed()) {
                    continue;
                }
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY - 20) {
                    continue;
                }
                if (size.getHeight() < px(36) || size.getHeight() > px(168)) {
                    continue;
                }
                if (size.getWidth() < (int) (window.getWidth() * 0.55)) {
                    continue;
                }
                if (rowLooksLikeTicket(location.getY(), location.getY() + size.getHeight())) {
                    continue;
                }
                if (location.getY() < bestY) {
                    bestY = location.getY();
                    best = new int[]{location.getX(), location.getY(), size.getWidth(), size.getHeight()};
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private int[] rowBoundsAroundSymbol() {
        String symbol = AppMarketsPage.tradeSymbol;
        if (symbol == null || symbol.isBlank()) {
            return null;
        }
        int minY = listAreaTopY();
        Dimension window = driver.manage().window().getSize();
        int bestY = Integer.MAX_VALUE;
        int[] best = null;
        for (WebElement el : safeFindElements(By.xpath("//*[@text='" + symbol + "']"))) {
            try {
                if (!el.isDisplayed()) {
                    continue;
                }
                Point location = el.getLocation();
                if (location.getY() < minY - 10) {
                    continue;
                }
                Dimension size = el.getSize();
                if (rowLooksLikeTicket(location.getY() - 28, location.getY() + size.getHeight() + 80)) {
                    continue;
                }
                int top = Math.max(minY, location.getY() - px(12));
                int height = Math.min(px(140), Math.max(px(72), size.getHeight() + px(48)));
                if (location.getY() < bestY) {
                    bestY = location.getY();
                    best = new int[]{0, top, window.getWidth(), height};
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private List<Point> compactIconsOnRow(int rowTop, int rowBottom) {
        Dimension window = driver.manage().window().getSize();
        int minX = Math.max((int) (window.getWidth() * 0.45), window.getWidth() - px(168));
        int clusterGap = Math.max(px(8), (int) (window.getWidth() * 0.02));
        int yPad = Math.max(px(4), (int) (window.getHeight() * 0.008));
        int minIcon = px(10);
        int maxIcon = px(56);
        List<Point> raw = new ArrayList<>();
        for (WebElement el : safeFindElements(
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup[@clickable='true']"
                        + " | //android.widget.ScrollView//android.widget.ImageView"))) {
            try {
                int[] box = visibleBox(el);
                if (box == null) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width < minIcon || width > maxIcon || height < minIcon || height > maxIcon) {
                    continue;
                }
                int centerX = (box[0] + box[2]) / 2;
                int centerY = (box[1] + box[3]) / 2;
                if (centerY < rowTop - yPad || centerY > rowBottom + yPad || centerX < minX) {
                    continue;
                }
                raw.add(new Point(centerX, centerY));
            } catch (StaleElementReferenceException ignored) {
            }
        }
        raw.sort(Comparator.comparingInt(Point::getX));
        List<Point> clustered = new ArrayList<>();
        for (Point point : raw) {
            if (clustered.isEmpty()
                    || Math.abs(point.getX() - clustered.getLast().getX()) > clusterGap) {
                clustered.add(point);
            }
        }
        return clustered;
    }

    private int[] visibleBox(WebElement element) {
        // getAttribute("bounds") is often empty. The XML bounds stay correct when location is 0,0.
        int[] bounds = parseBounds(boundsAttribute(element));
        if (bounds != null && bounds[2] > bounds[0] && bounds[3] > bounds[1]) {
            return bounds;
        }
        try {
            Point location = element.getLocation();
            Dimension size = element.getSize();
            if (size.getWidth() <= 0 || size.getHeight() <= 0) {
                return null;
            }
            return new int[]{
                    location.getX(),
                    location.getY(),
                    location.getX() + size.getWidth(),
                    location.getY() + size.getHeight()
            };
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String boundsAttribute(WebElement element) {
        try {
            String dom = element.getDomAttribute("bounds");
            if (dom != null && !dom.isBlank() && !"null".equalsIgnoreCase(dom)) {
                return dom;
            }
        } catch (RuntimeException ignored) {
        }
        try {
            String property = element.getDomProperty("bounds");
            if (property != null && !property.isBlank() && !"null".equalsIgnoreCase(property)) {
                return property;
            }
        } catch (RuntimeException ignored) {
        }
        return elementAttribute(element, "bounds");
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

    private List<Point> visibleCtaPoints(List<By> locators) {
        List<Point> points = new ArrayList<>();
        Dimension window = driver.manage().window().getSize();
        int maxWidth = (int) (window.getWidth() * 0.22);
        for (By locator : locators) {
            try {
                for (WebElement element : driver.findElements(locator)) {
                    Point point = compactCtaCenter(element, maxWidth);
                    if (point != null) {
                        points.add(point);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return points;
    }

    private Point compactCtaCenter(WebElement element, int maxWidth) {
        Point point = visibleCenter(element);
        if (point == null) {
            return null;
        }
        try {
            Dimension size = element.getSize();
            if (size.getWidth() > maxWidth || size.getHeight() > 140) {
                return null;
            }
            return point;
        } catch (StaleElementReferenceException e) {
            return point;
        }
    }

    private int listAreaTopY() {
        Dimension window = driver.manage().window().getSize();
        int fallback = (int) (window.getHeight() * 0.38);
        Integer positionsBottom = compactTabBottomY("Positions");
        if (positionsBottom != null) {
            return positionsBottom;
        }
        Integer pendingBottom = compactTabBottomY("Pending Orders");
        return pendingBottom != null ? pendingBottom : fallback;
    }

    private Integer compactTabBottomY(String tabName) {
        Dimension window = driver.manage().window().getSize();
        int maxHeight = 140;
        int maxWidth = (int) (window.getWidth() * 0.55);
        int maxY = (int) (window.getHeight() * 0.55);
        Integer bestBottom = null;
        int bestY = Integer.MAX_VALUE;
        By locator = "Pending Orders".equals(tabName)
                ? tabNameLocator("Pending Orders")
                : By.xpath("//*[@text='" + tabName + "' or @content-desc='" + tabName + "']");
        for (WebElement el : safeFindElements(locator)) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() > maxY) {
                    continue;
                }
                if (size.getHeight() < 8 || size.getHeight() > maxHeight) {
                    continue;
                }
                if (size.getWidth() <= 0 || size.getWidth() > maxWidth) {
                    continue;
                }
                if (location.getY() < bestY) {
                    bestY = location.getY();
                    bestBottom = location.getY() + size.getHeight();
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return bestBottom;
    }

    private Point visibleCenter(WebElement element) {
        try {
            Point location = element.getLocation();
            Dimension size = element.getSize();
            if (size.getWidth() > 0 && size.getHeight() > 0) {
                if (!element.isDisplayed()) {
                    return null;
                }
                return new Point(location.getX() + size.getWidth() / 2, location.getY() + size.getHeight() / 2);
            }
            String bounds = element.getDomAttribute("bounds");
            if (bounds == null || bounds.isBlank()) {
                bounds = element.getDomProperty("bounds");
            }
            if (bounds == null || bounds.isBlank()) {
                return null;
            }
            Matcher matcher = Pattern.compile("\\[(\\d+),(\\d+)]\\[(\\d+),(\\d+)]").matcher(bounds.trim());
            if (!matcher.matches()) {
                return null;
            }
            int left = Integer.parseInt(matcher.group(1));
            int top = Integer.parseInt(matcher.group(2));
            int right = Integer.parseInt(matcher.group(3));
            int bottom = Integer.parseInt(matcher.group(4));
            if (right - left <= 0 || bottom - top <= 0) {
                return null;
            }
            return new Point(left + (right - left) / 2, top + (bottom - top) / 2);
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }


//        public void selectOrderType(String orderType) {
//        if (driver instanceof AndroidDriver) {
//            orderTypeDropdownBtn.click();
//            for (WebElement element : orderTypeOptions) {
//                if (element.getText().equalsIgnoreCase(orderType)) {
//                    element.click();
//                    break;
//                }
//            }
//        }
//    }

    public boolean getPendingOrdersDetail(String pendingOrderDetail) {
        for (WebElement element : rowsOnPendingOrdersTabAos) {
            if (element.getText().equalsIgnoreCase(pendingOrderDetail)) {
                return true;
            }
        }

        return false;
    }

    public void cancelOrder() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        hideAndroidKeyboard();
        leaveModifyOrderIfOpen();
        leaveEditPositionIfOpen();
        dismissLeaveEditPromptIfShown();
        waitUntilOverlayGone();
        tapListTab("Pending Orders");
        waitForFirstListRowReady();
        tapPendingCloseCta();
        confirmCancelPendingOrderDialogue();
    }

    private void confirmCancelPendingOrderDialogue() {
        By overlay = By.xpath("//*[@resource-id='RNE__Overlay']");
        By overlayCancel = By.xpath(
                "//*[@resource-id='RNE__Overlay']//*["
                        + "(@clickable='true' and (@text='Cancel Order' or @content-desc='Cancel Order'))"
                        + " or @text='Cancel Order' or @content-desc='Cancel Order']"
        );
        By clickableCancel = By.xpath(
                "//*[@resource-id='RNE__Overlay']//*[@clickable='true' and (@text='Cancel Order' or @content-desc='Cancel Order')]"
                        + " | //*[@resource-id='RNE__Overlay']//*[@text='Cancel Order' or @content-desc='Cancel Order']/parent::*[@clickable='true']"
        );
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !d.findElements(overlayCancel).isEmpty());
        } catch (TimeoutException e) {
            if (AppSettingPage.isTradeConfirmNeeded) {
                throw new TimeoutException("Cancel Order confirmation dialogue was not shown", e);
            }
            System.out.println("Pending order cancelled without confirmation dialogue");
            return;
        }
        abs.tapBottomMost(overlayCancel, 8);
        getPageElement.logInfo("Tapped Cancel Order on the confirmation dialogue");
        if (cancelConfirmationClosed(overlay)) {
            return;
        }
        try {
            abs.tapBottomMost(clickableCancel, 3);
            getPageElement.logInfo("Retried Cancel Order on the clickable confirmation control");
        } catch (TimeoutException e) {
            throw new TimeoutException("Cancel Order on the confirmation dialogue could not be tapped", e);
        }
        if (!cancelConfirmationClosed(overlay)) {
            throw new TimeoutException("Cancel Order on the confirmation dialogue could not be tapped");
        }
    }

    private boolean cancelConfirmationClosed(By overlay) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> d.findElements(overlay).isEmpty());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void closePosition() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        egmOpenCardsBeforeClose = null;
        // A previous Android BACK can leave EIEHK on the launcher. Bring it forward before tapping close.
        abs.bringAppToForeground();
        hideAndroidKeyboard();
        if (confirmedOnEditPosition()) {
            leaveEditPositionIfOpen();
        }
        abs.bringAppToForeground();
        dismissLeaveEditPromptIfShown();
        waitUntilOverlayGone();
        if (isPositionDetailsOpen()) {
            closePositionInDetails();
            return;
        }
        if (isClosePositionPageOpen(2)) {
            submitOpenClosePosition();
            return;
        }
        if (onPortfolioForClose()) {
            closeOpenPositionFromPortfolio();
            return;
        }
        if (isEgm()) {
            closeEgmPositionFromTradeList();
            return;
        }
        waitUntilTradeListVisible();
        waitForOpenPositionRow();
        if (firstOpenPositionRowBounds() == null) {
            tapListTab("Positions");
            waitForOpenPositionRow();
        }
        dismissCancelOrderPromptIfShown();
        if (!isClosePositionPageOpen(2)) {
            openClosePositionPage();
        }
        if (isCancelOrderPromptVisible()) {
            getPageElement.logInfo("Close CTA opened Cancel Order; dismissing and retrying on Positions");
            dismissCancelOrderPromptIfShown();
            tapListTab("Positions");
            openClosePositionPage();
        }
        if (isEditPositionUiVisible()) {
            getPageElement.logInfo("Close CTA opened Edit Position; leaving and retrying close");
            leaveEditPositionIfOpen();
            tapListTab("Positions");
            openClosePositionPage();
        }
        if (!isClosePositionPageOpen(5)) {
            throw new TimeoutException("Close Position page did not open after tapping the close CTA");
        }
        submitOpenClosePosition();
    }

    private void closeOpenPositionFromPortfolio() {
        AppPortfolioPage portfolio = new AppPortfolioPage(driver);
        portfolio.tapButtonOnRow("close");
        if (editPositionHeaderVisible()) {
            getPageElement.logInfo("Portfolio close CTA opened Edit Position; leaving and retrying close");
            leaveEditPositionIfOpen();
            portfolio.tapButtonOnRow("close");
        }
        if (!isClosePositionPageOpen(8)) {
            portfolio.tapButtonOnRow("close");
        }
        if (!isClosePositionPageOpen(5)) {
            throw new TimeoutException("Close Position page did not open after tapping the close CTA");
        }
        submitOpenClosePosition();
    }

    private boolean isEgm() {
        return "EGM".equalsIgnoreCase(BaseTest.productEntity);
    }

    // EGM cards show a Buy/Sell label, a Lots value, and a Close button. The Buy label is taller than the 56px cap used for icon rows.
    private void closeEgmPositionFromTradeList() {
        if (topEgmCloseButton() == null) {
            tapListTab("Positions");
            Point openPositions = compactTabPoint("Open Positions");
            if (openPositions != null) {
                getPageElement.logInfo("Tapping Open Positions before EGM close");
                abs.tapAt(openPositions.getX(), openPositions.getY());
            }
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> topEgmCloseButton() != null);
        } catch (TimeoutException e) {
            throw new TimeoutException("EGM open position card was not visible");
        }
        egmOpenCardsBeforeClose = countEgmOpenPositionCards();
        WebElement closeButton = topEgmCloseButton();
        getPageElement.logInfo("Tapping EGM Close on the open position card. cards=" + egmOpenCardsBeforeClose);
        abs.tapElement(closeButton);
        if (!isClosePositionPageOpen(8)) {
            WebElement retry = topEgmCloseButton();
            if (retry != null) {
                getPageElement.logInfo("Retrying EGM Close on the open position card");
                abs.tapElement(retry);
            }
        }
        if (!isClosePositionPageOpen(5)) {
            throw new TimeoutException("Close Position page did not open after tapping the close CTA");
        }
        submitOpenClosePosition();
    }

    private int countEgmOpenPositionCards() {
        Set<Integer> rows = new TreeSet<>();
        for (WebElement button : egmCloseButtons()) {
            int[] box = visibleBox(button);
            if (box == null) {
                continue;
            }
            rows.add(Math.round(box[1] / 24f) * 24);
        }
        return rows.size();
    }

    private WebElement topEgmCloseButton() {
        return topEgmCardButton("Close");
    }

    private WebElement topEgmCardButton(String contentDesc) {
        WebElement best = null;
        int bestY = Integer.MAX_VALUE;
        for (WebElement button : egmCardButtons(contentDesc)) {
            int[] box = visibleBox(button);
            if (box == null || box[1] >= bestY) {
                continue;
            }
            bestY = box[1];
            best = button;
        }
        return best;
    }

    private List<WebElement> egmCloseButtons() {
        return egmCardButtons("Close");
    }

    private List<WebElement> egmCardButtons(String contentDesc) {
        List<WebElement> buttons = new ArrayList<>();
        int minY = listAreaTopY();
        for (WebElement button : safeFindElements(By.xpath(
                "//android.view.ViewGroup[@content-desc='" + contentDesc + "']"))) {
            try {
                // RN ViewGroups often report isDisplayed false and getLocation 0,0. Bounds identify the control.
                int[] box = visibleBox(button);
                if (!boxOnScreen(box)) {
                    continue;
                }
                int height = box[3] - box[1];
                int width = box[2] - box[0];
                if (box[1] < minY || height < px(28) || width < px(80)) {
                    continue;
                }
                if (egmCloseBelongsToPositionCard(box[1], box[3])) {
                    buttons.add(button);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return buttons;
    }

    // EGM open-position cards have no detail icon. The detail control is the unlabeled chevron beside Current.
    private void openEgmPositionDetails() {
        revealEgmOpenPositionsIfNeeded(topEgmDetailChevron() != null);
        WebElement chevron = waitForEgmDetailChevron();
        getPageElement.logInfo("Tapping EGM detail chevron on the open position card");
        abs.tapElement(chevron);
        if (waitForDetailsForm(8)) {
            return;
        }
        WebElement retry = topEgmDetailChevron();
        if (retry != null) {
            getPageElement.logInfo("Retrying EGM detail chevron");
            abs.tapElement(retry);
        }
        if (!waitForDetailsForm(5)) {
            throw new TimeoutException("Details page did not open after tapping the detail CTA");
        }
    }

    // EGM labels the edit control Modify. It opens Edit Position for an open position.
    private void openEgmModifyPosition() {
        revealEgmOpenPositionsIfNeeded(topEgmCardButton("Modify") != null);
        WebElement modify;
        try {
            modify = new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> topEgmCardButton("Modify"));
        } catch (TimeoutException e) {
            throw new TimeoutException("EGM Modify button was not visible");
        }
        getPageElement.logInfo("Tapping EGM Modify on the open position card");
        abs.tapElement(modify);
        if (isEditOrModifyOpen(8)) {
            return;
        }
        WebElement retry = topEgmCardButton("Modify");
        if (retry != null) {
            getPageElement.logInfo("Retrying EGM Modify on the open position card");
            abs.tapElement(retry);
        }
        if (!isEditOrModifyOpen(5)) {
            throw new TimeoutException("Edit or Modify page did not open after tapping the edit CTA");
        }
    }

    private void revealEgmOpenPositionsIfNeeded(boolean targetVisible) {
        if (targetVisible) {
            return;
        }
        tapListTab("Positions");
        Point openPositions = compactTabPoint("Open Positions");
        if (openPositions != null) {
            getPageElement.logInfo("Tapping Open Positions before EGM row action");
            abs.tapAt(openPositions.getX(), openPositions.getY());
        }
    }

    private WebElement waitForEgmDetailChevron() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> topEgmDetailChevron());
        } catch (TimeoutException e) {
            throw new TimeoutException("EGM position detail chevron was not visible");
        }
    }

    private boolean waitForDetailsForm(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> detailsFormVisible());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private WebElement topEgmDetailChevron() {
        WebElement best = null;
        int bestY = Integer.MAX_VALUE;
        int minX = (int) (driver.manage().window().getSize().getWidth() * 0.75);
        for (WebElement chevron : safeFindElements(By.xpath(
                "//android.view.ViewGroup[@clickable='true'][.//com.horcrux.svg.SvgView]"))) {
            try {
                String desc = elementAttribute(chevron, "content-desc");
                if (desc != null && !desc.isBlank()) {
                    continue;
                }
                int[] box = visibleBox(chevron);
                if (!boxOnScreen(box) || box[0] < minX) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                // The observed chevron is about 24x42 px, smaller than the labeled Modify and Close buttons.
                if (width < 8 || width > 96 || height < 8 || height > 96) {
                    continue;
                }
                if (!egmCloseBelongsToPositionCard(box[1], box[3])
                        || !egmChevronBesideCurrent(box)
                        || insideEgmActionButton(box)) {
                    continue;
                }
                if (box[1] < bestY) {
                    bestY = box[1];
                    best = chevron;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    // The detail chevron sits on the Current row, to the right of that label.
    private boolean egmChevronBesideCurrent(int[] chevron) {
        int centerY = (chevron[1] + chevron[3]) / 2;
        for (WebElement label : safeFindElements(By.xpath(
                "//*[@text='Current' or @content-desc='Current']"))) {
            try {
                int[] box = visibleBox(label);
                if (!boxOnScreen(box)) {
                    continue;
                }
                if (centerY >= box[1] - px(12) && centerY <= box[3] + px(12) && chevron[0] >= box[0]) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean insideEgmActionButton(int[] box) {
        for (WebElement button : safeFindElements(By.xpath(
                "//android.view.ViewGroup[@content-desc='Modify' or @content-desc='Close']"))) {
            try {
                int[] action = visibleBox(button);
                if (action == null) {
                    continue;
                }
                if (box[0] >= action[0] && box[2] <= action[2]
                        && box[1] >= action[1] && box[3] <= action[3]) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private void leaveEgmPositionDetails() {
        if (!isPositionDetailsOpen()) {
            return;
        }
        // Header back only. tapBack() also sends Android BACK when the footer is hidden,
        // which would leave the trade view before the card Close can be tapped.
        tapBackChevron();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !isPositionDetailsOpen());
            return;
        } catch (TimeoutException ignored) {
            pressAndroidBack();
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !isPositionDetailsOpen());
        } catch (TimeoutException e) {
            throw new TimeoutException("Open Position Details stayed open after tapping back");
        }
    }

    private boolean boxOnScreen(int[] box) {
        if (box == null) {
            return false;
        }
        Dimension window = driver.manage().window().getSize();
        return box[2] > box[0]
                && box[3] > box[1]
                && box[2] > 0
                && box[0] < window.getWidth()
                && box[3] > 0
                && box[1] < window.getHeight();
    }

    private boolean egmCloseBelongsToPositionCard(int buttonTop, int buttonBottom) {
        int bandTop = buttonTop - px(180);
        int bandBottom = buttonBottom + px(24);
        boolean direction = false;
        boolean lots = false;
        for (WebElement label : safeFindElements(By.xpath(
                "//*[@text='Buy' or @text='Sell' or @text='BUY' or @text='SELL' or @text='Lots'"
                        + " or @content-desc='Buy' or @content-desc='Sell' or @content-desc='BUY'"
                        + " or @content-desc='SELL' or @content-desc='Lots']"))) {
            try {
                int[] box = visibleBox(label);
                if (!boxOnScreen(box) || box[1] < bandTop || box[1] > bandBottom) {
                    continue;
                }
                String text = visibleLabel(label);
                if ("Lots".equalsIgnoreCase(text)) {
                    lots = true;
                } else if (isEgmDirectionLabel(text, box)) {
                    direction = true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return direction && lots;
    }

    private boolean isEgmDirectionLabel(String text, int[] box) {
        if (text == null || !text.matches("(?i)(buy|sell)")) {
            return false;
        }
        int width = box[2] - box[0];
        int height = box[3] - box[1];
        if (width <= 0 || height < 8 || height > px(48)) {
            return false;
        }
        int maxWidth = (int) (driver.manage().window().getSize().getWidth() * 0.45);
        return width <= maxWidth;
    }

    private void confirmEgmCloseIfPrompted() {
        By overlay = By.xpath("//android.view.ViewGroup[@resource-id='RNE__Overlay']");
        boolean overlayVisible = false;
        for (WebElement element : safeFindElements(overlay)) {
            try {
                if (boxOnScreen(visibleBox(element))) {
                    overlayVisible = true;
                    break;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        if (!overlayVisible) {
            return;
        }
        By confirm = By.xpath(
                "//android.view.ViewGroup[@resource-id='RNE__Overlay']"
                        + "//*[@text='Close Position' or @content-desc='Close Position'"
                        + " or @text='Confirm' or @content-desc='Confirm'"
                        + " or @text='OK' or @text='Yes']");
        try {
            abs.tapBottomMost(confirm, 2);
            getPageElement.logInfo("Confirmed EGM close position dialogue");
        } catch (TimeoutException e) {
            getPageElement.logInfo("EGM close overlay was visible without a confirm control");
        }
    }

    private void waitUntilEgmCloseFinished() {
        Integer cardsBeforeClose = egmOpenCardsBeforeClose;
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        confirmEgmCloseIfPrompted();
                        if (egmClosePositionStillOpen()) {
                            return false;
                        }
                        if (cardsBeforeClose == null) {
                            return true;
                        }
                        return countEgmOpenPositionCards() < cardsBeforeClose;
                    });
        } catch (TimeoutException e) {
            throw new TimeoutException("EGM position card was still visible after submitting Close Position");
        }
        getPageElement.logInfo("EGM close finished. cardsBefore=" + cardsBeforeClose
                + " cardsAfter=" + countEgmOpenPositionCards());
    }

    private boolean egmClosePositionStillOpen() {
        Dimension window = driver.manage().window().getSize();
        int headerMax = (int) (window.getHeight() * 0.45);
        int actionMin = (int) (window.getHeight() * 0.55);
        for (WebElement label : safeFindElements(By.xpath(
                "//*[@text='Close Position' or @content-desc='Close Position']"))) {
            try {
                int[] box = visibleBox(label);
                if (!boxOnScreen(box)) {
                    continue;
                }
                if (box[1] < headerMax || box[1] >= actionMin) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        for (WebElement overlay : safeFindElements(By.xpath(
                "//android.view.ViewGroup[@resource-id='RNE__Overlay']"))) {
            try {
                if (boxOnScreen(visibleBox(overlay))) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean confirmedOnEditPosition() {
        return editPositionHeaderVisible() && !appFooterPresent();
    }

    private boolean onPortfolioForClose() {
        if (headerTitleInTree("Close Position")
                || headerTitleInTree("Modify Order")
                || headerTitleInTree("Position Details")) {
            return false;
        }
        // A leftover Edit Position node must not hide the portfolio once the footer is back.
        if (editPositionHeaderVisible() && !appFooterPresent()) {
            return false;
        }
        if (isPortfolioListVisible()) {
            return true;
        }
        return compactTabPoint("Open Positions") != null
                && (appFooterPresent() || portfolioShowFilterPresent());
    }

    private void leaveEditPositionIfOpen() {
        hideAndroidKeyboard();
        if (hasLeftEditPosition()) {
            return;
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            attemptLeaveEditPosition();
            if (hasLeftEditPosition()) {
                return;
            }
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (hasLeftEditPosition()) {
                            return true;
                        }
                        if (isLeaveEditPromptVisible()) {
                            dismissLeaveEditPromptIfShown();
                        }
                        return hasLeftEditPosition();
                    });
        } catch (TimeoutException e) {
            logLeavePromptLabels();
            throw new TimeoutException("Edit Position was still visible after tapping Back");
        }
    }

    private void attemptLeaveEditPosition() {
        if (isBlockingOverlayVisible()) {
            dismissLeaveEditPromptIfShown();
            waitUntilEditPositionCloses();
            return;
        }
        tapEditPositionHeaderBack();
        waitUntilEditPositionHeaderGone();
        dismissLeaveEditPromptIfShown();
        if (isLeaveEditPromptVisible() || isBlockingOverlayVisible()) {
            dismissLeaveEditPromptIfShown();
            waitUntilEditPositionCloses();
            return;
        }
        if (hasLeftEditPosition()) {
            getPageElement.logInfo("Edit Position header is gone or the portfolio root is visible; skipping Android back");
            return;
        }
        getPageElement.logInfo("Edit Position still open after header back; pressing Android back");
        pressAndroidBack();
        hideAndroidKeyboard();
        abs.bringAppToForeground();
        waitForLeaveEditPromptOrEditGone();
        dismissLeaveEditPromptIfShown();
        waitUntilEditPositionCloses();
    }

    private void waitUntilEditPositionCloses() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> hasLeftEditPosition());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean hasLeftEditPosition() {
        if (!editPositionHeaderVisible()) {
            return true;
        }
        return appFooterPresent() || isTradeListVisible();
    }

    private boolean editPositionHeaderVisible() {
        return compactHeaderVisible("Edit Position") || headerTitleInTree("Edit Position");
    }

    private void waitUntilEditPositionHeaderGone() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !editPositionHeaderVisible() || appFooterPresent());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean appFooterPresent() {
        return footerLabelOnScreen("Portfolio") && footerLabelOnScreen("Home");
    }

    // React Native footer labels often report isDisplayed false. Use the bottom band instead.
    private boolean footerLabelOnScreen(String label) {
        Dimension window = driver.manage().window().getSize();
        int minFooterY = (int) (window.getHeight() * 0.75);
        for (WebElement element : safeFindElements(By.xpath(
                "//*[@text='" + label + "' or @content-desc='" + label + "']"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null || box[1] < minFooterY || box[1] >= window.getHeight()) {
                    continue;
                }
                return true;
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean portfolioShowFilterPresent() {
        return !safeFindElements(By.xpath(
                "//*[@text='Show all' or @text='Show All' or @content-desc='Show all'"
                        + " or contains(@content-desc,'Show last') or contains(@text,'Show last')]"
        )).isEmpty();
    }

    private void tapEditPositionHeaderBack() {
        hideAndroidKeyboard();
        if (tapClickableHeaderBack()) {
            return;
        }
        tapHeaderBack();
    }

    private boolean tapClickableHeaderBack() {
        if (tapHeaderControl(headerBackElement(), "Tapping edit position clickable header back")) {
            return true;
        }
        WebElement svg = topLeftHeaderSvgElement();
        if (svg == null) {
            return false;
        }
        return tapHeaderControl(clickableHeaderAncestor(svg), "Tapping edit position header back parent");
    }

    private boolean tapHeaderControl(WebElement element, String message) {
        if (element == null) {
            return false;
        }
        try {
            int[] box = visibleBox(element);
            if (box == null) {
                return false;
            }
            Point point = editPositionBackTapPoint(box);
            getPageElement.logInfo(message + " at " + point.getX() + "," + point.getY());
            abs.tapAt(point.getX(), point.getY());
            return true;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private Point editPositionBackTapPoint(int[] box) {
        int width = box[2] - box[0];
        int height = box[3] - box[1];
        if (width <= 160) {
            return headerIconTapPoint(box);
        }
        int x = Math.min(box[0] + 56, box[2] - 24);
        int y = box[1] + Math.min(height, 48) / 2;
        return new Point(x, y);
    }

    private WebElement clickableHeaderAncestor(WebElement icon) {
        try {
            Dimension window = driver.manage().window().getSize();
            int maxWidth = (int) (window.getWidth() * 0.45);
            int maxHeight = (int) (window.getHeight() * 0.16);
            int maxTop = (int) (window.getHeight() * 0.22);
            WebElement best = null;
            int bestArea = Integer.MAX_VALUE;
            for (WebElement ancestor : icon.findElements(By.xpath("./ancestor::*[@clickable='true']"))) {
                int[] box = visibleBox(ancestor);
                if (box == null || box[1] > maxTop) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width < 40 || height < 40 || width > maxWidth || height > maxHeight) {
                    continue;
                }
                int area = width * height;
                if (area < bestArea) {
                    bestArea = area;
                    best = ancestor;
                }
            }
            return best;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void waitForLeaveEditPromptOrEditGone() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !editPositionHeaderVisible() || appFooterPresent() || isLeaveEditPromptVisible());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean isLeaveEditPromptVisible() {
        return findLeaveEditAction() != null;
    }

    private boolean isBlockingOverlayVisible() {
        return !safeFindElements(By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]")).isEmpty();
    }

    private void dismissLeaveEditPromptIfShown() {
        WebElement action = findLeaveEditAction();
        if (action == null) {
            return;
        }
        getPageElement.logInfo("Dismissing edit-position leave prompt with [" + promptLabel(action) + "]");
        try {
            abs.tapElement(action);
        } catch (StaleElementReferenceException e) {
            return;
        }
        waitUntilOverlayGone();
    }

    private WebElement findLeaveEditAction() {
        try {
            List<WebElement> overlays = safeFindElements(
                    By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"));
            if (!overlays.isEmpty()) {
                WebElement overlay = overlays.get(0);
                if (overlayHasProtectedTitle(overlay)) {
                    return null;
                }
                String overlayText = overlayText(overlay);
                return bestLeaveAction(overlay.findElements(By.xpath(".//*")), true, overlayText);
            }
            return bestLeaveAction(safeFindElements(By.xpath("//*[@text or @content-desc]")), false, "");
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private boolean overlayHasProtectedTitle(WebElement overlay) {
        String text = normalizePromptLabel(overlayText(overlay));
        return text.contains("close position")
                || text.contains("cancel order")
                || text.contains("order confirmation")
                || text.contains("confirm order");
    }

    private boolean overlaySuggestsUnsavedLeave(String overlayText) {
        String text = normalizePromptLabel(overlayText);
        return text.contains("discard")
                || text.contains("unsaved")
                || text.contains("don't save")
                || text.contains("dont save")
                || text.contains("save change")
                || text.contains("leave");
    }

    private WebElement bestLeaveAction(List<WebElement> elements, boolean insideOverlay, String overlayText) {
        WebElement matched = null;
        int bestScore = Integer.MIN_VALUE;
        for (WebElement element : elements) {
            try {
                if (!isLeaveEditAction(element, insideOverlay, overlayText)) {
                    continue;
                }
                int[] box = visibleBox(element);
                if (box == null) {
                    continue;
                }
                int score = box[1];
                String label = normalizePromptLabel(promptLabel(element));
                if (label.contains("discard") || label.contains("don't save") || label.contains("dont save")) {
                    score += 100000;
                }
                if (score > bestScore) {
                    bestScore = score;
                    matched = element;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return matched;
    }

    private boolean isLeaveEditAction(WebElement element, boolean insideOverlay, String overlayText) {
        String label = normalizePromptLabel(promptLabel(element));
        if (label.isEmpty() || label.length() > 40) {
            return false;
        }
        if (label.contains("discard")
                || label.contains("don't save")
                || label.contains("dont save")
                || label.contains("do not save")) {
            return !label.contains("?");
        }
        if (!insideOverlay) {
            return false;
        }
        if (label.equals("leave") || label.equals("yes")) {
            return true;
        }
        return label.equals("confirm") && overlaySuggestsUnsavedLeave(overlayText);
    }

    private String overlayText(WebElement overlay) {
        StringBuilder text = new StringBuilder();
        try {
            for (WebElement element : overlay.findElements(By.xpath(".//*"))) {
                String label = promptLabel(element);
                if (!label.isEmpty()) {
                    text.append(' ').append(label);
                }
            }
        } catch (StaleElementReferenceException ignored) {
        }
        return text.toString();
    }

    private String promptLabel(WebElement element) {
        String text = elementAttribute(element, "text");
        if (text != null && !text.isBlank()) {
            return text.trim();
        }
        String description = elementAttribute(element, "content-desc");
        return description == null ? "" : description.trim();
    }

    private String normalizePromptLabel(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.ROOT)
                .replace('\u2019', '\'')
                .replace('\u2018', '\'');
    }

    private void logLeavePromptLabels() {
        List<String> labels = new ArrayList<>();
        try {
            List<WebElement> overlays = safeFindElements(
                    By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]"));
            if (overlays.isEmpty()) {
                return;
            }
            for (WebElement element : overlays.get(0).findElements(By.xpath(".//*"))) {
                String label = promptLabel(element);
                if (label.isEmpty() || labels.contains(label)) {
                    continue;
                }
                labels.add(label);
                if (labels.size() == 8) {
                    break;
                }
            }
        } catch (StaleElementReferenceException ignored) {
            return;
        }
        if (!labels.isEmpty()) {
            getPageElement.logInfo("Edit Position leave prompt still visible. Labels: " + String.join(" | ", labels));
        }
    }

    private boolean isEditPositionUiVisible() {
        return compactHeaderVisible("Edit Position")
                || headerTitleInTree("Edit Position")
                || bottomActionLabelPresent("Edit Position");
    }

    private boolean headerTitleInTree(String title) {
        Dimension window = driver.manage().window().getSize();
        int maxHeaderY = (int) (window.getHeight() * 0.45);
        int topBand = (int) (window.getHeight() * 0.12);
        for (WebElement el : safeFindElements(By.xpath(
                "//*[@text='" + title + "' or @content-desc='" + title + "']"))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() >= maxHeaderY) {
                    continue;
                }
                // Full-width RN titles can be taller than 160px; the bottom CTA is below maxHeaderY.
                if (size.getHeight() <= 220 || location.getY() < topBand) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean bottomActionLabelPresent(String title) {
        Dimension window = driver.manage().window().getSize();
        int minY = (int) (window.getHeight() * 0.55);
        for (WebElement el : safeFindElements(By.xpath(
                "//*[@text='" + title + "' or @content-desc='" + title + "']"))) {
            try {
                if (el.getLocation().getY() >= minY) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean isTradeListVisible() {
        return compactTabPoint("Positions") != null || compactTabPoint("Pending Orders") != null;
    }

    private void waitUntilTradeListVisible() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isTradeListVisible() && !isEditOrModifyUiVisible());
        } catch (TimeoutException ignored) {
        }
    }

    private void leaveModifyOrderIfOpen() {
        hideAndroidKeyboard();
        if (!isModifyOrderUiVisible()) {
            return;
        }
        tapHeaderBack();
        waitForLeaveModifyPromptOrModifyGone();
        dismissLeaveEditPromptIfShown();
        if (!isModifyOrderUiVisible() || isTradeListVisible()) {
            return;
        }
        tapHeaderBack();
        waitForLeaveModifyPromptOrModifyGone();
        dismissLeaveEditPromptIfShown();
    }

    private void waitForLeaveModifyPromptOrModifyGone() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !isModifyOrderUiVisible() || isLeaveEditPromptVisible());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean isModifyOrderUiVisible() {
        return compactHeaderVisible("Modify Order")
                || headerTitleInTree("Modify Order")
                || bottomActionLabelPresent("Modify Order");
    }

    private boolean compactHeaderVisible(String title) {
        Dimension window = driver.manage().window().getSize();
        int maxHeaderY = (int) (window.getHeight() * 0.22);
        int maxHeaderHeight = (int) (window.getHeight() * 0.14);
        for (WebElement el : safeFindElements(By.xpath(
                "//*[@text='" + title + "' or @content-desc='" + title + "']"))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (!el.isDisplayed() || location.getY() >= maxHeaderY) {
                    continue;
                }
                if (size.getHeight() <= maxHeaderHeight || location.getY() <= px(24)) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private void tapCloseRowCta() {
        hideAndroidKeyboard();
        revealListForCurrentOrder();
        waitForFirstListRowReady();
        if (isPendingOrderFlow()) {
            tapPendingCloseCta();
            return;
        }
        if (isEgm()) {
            openEgmClosePositionPage();
            return;
        }
        openClosePositionPage();
        if (!isClosePositionPageOpen(5) && !isCancelOrderPromptVisible()) {
            throw new TimeoutException("Close Position page did not open after tapping the close CTA");
        }
    }

    // Opens Close Position from the EGM card Close. Does not submit the close.
    private void openEgmClosePositionPage() {
        revealEgmOpenPositionsIfNeeded(topEgmCloseButton() != null);
        WebElement closeButton;
        try {
            closeButton = new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> topEgmCloseButton());
        } catch (TimeoutException e) {
            throw new TimeoutException("EGM open position card was not visible", e);
        }
        getPageElement.logInfo("Tapping EGM Close on the open position card");
        tapEgmCardControl(closeButton);
        if (isClosePositionPageOpen(8)) {
            return;
        }
        WebElement retry = topEgmCloseButton();
        if (retry != null) {
            getPageElement.logInfo("Retrying EGM Close on the open position card");
            tapEgmCardControl(retry);
        }
        if (!isClosePositionPageOpen(5)) {
            throw new TimeoutException("Close Position page did not open after tapping the close CTA");
        }
    }

    // Card controls report location 0,0. Tap the bounds that identified the button.
    private void tapEgmCardControl(WebElement button) {
        int[] box = visibleBox(button);
        if (box == null) {
            throw new TimeoutException("EGM Close button bounds were not available");
        }
        abs.tapAt((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
    }

    private void tapPendingCloseCta() {
        if (isEgm()) {
            tapEgmPendingCancel();
            return;
        }
        int[] row = resolveTradeRowBounds();
        Point fromIcons = row == null ? null : ctaFromRightmostIcons(
                "close", compactIconsOnRow(row[1], row[1] + row[3]));
        if (fromIcons != null) {
            getPageElement.logInfo("Tapping pending close CTA at icon "
                    + fromIcons.getX() + "," + fromIcons.getY());
            abs.tapAt(fromIcons.getX(), fromIcons.getY());
            if (isCancelOrderPromptVisible() || !AppSettingPage.isTradeConfirmNeeded) {
                return;
            }
        }
        if (openRowAction("close", () -> isCancelOrderPromptVisible()
                || isClosePositionPageOpen(5)
                || !AppSettingPage.isTradeConfirmNeeded)) {
            return;
        }
        if (!isCancelOrderPromptVisible() && AppSettingPage.isTradeConfirmNeeded) {
            throw new TimeoutException("Close Position page did not open after tapping the close CTA");
        }
    }

    private boolean isCancelOrderPromptVisible() {
        try {
            for (WebElement element : driver.findElements(By.xpath("//*[@text='Cancel Order']"))) {
                if (element.isDisplayed()) {
                    return true;
                }
            }
            return false;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private void openClosePositionPage() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (isEditPositionUiVisible()) {
                leaveEditPositionIfOpen();
            }
            waitUntilTradeListVisible();
            waitForOpenPositionRow();
            waitForFirstListRowReady();
            int[] row = resolveTradeRowBounds();
            if (row == null || rowLooksLikeTicket(row[1], row[1] + row[3])) {
                abs.swipeUp(driver);
                waitForOpenPositionRow();
                row = resolveTradeRowBounds();
            }
            Point fromIcons = row == null ? null : ctaFromRightmostIcons(
                    "close", compactIconsOnRow(row[1], row[1] + row[3]));
            if (fromIcons != null && !pointLooksLikeTicket(fromIcons)) {
                getPageElement.logInfo("Tapping close CTA at icon "
                        + fromIcons.getX() + "," + fromIcons.getY());
                abs.tapAt(fromIcons.getX(), fromIcons.getY());
                if (isCancelOrderPromptVisible() || isClosePositionPageOpen(3)) {
                    return;
                }
            }
            Point fromDirection = ctaPointBesideDirectionLabel("close");
            if (fromDirection != null) {
                getPageElement.logInfo("Tapping close CTA beside direction at "
                        + fromDirection.getX() + "," + fromDirection.getY());
                abs.tapAt(fromDirection.getX(), fromDirection.getY());
                if (isCancelOrderPromptVisible() || isClosePositionPageOpen(3)) {
                    return;
                }
            }
            if (openRowAction("close", () -> isCancelOrderPromptVisible() || isClosePositionPageOpen(3))) {
                return;
            }
            if (isEditPositionUiVisible()) {
                getPageElement.logInfo("Close CTA opened Edit Position on attempt " + attempt);
                leaveEditPositionIfOpen();
            }
        }
        Point retry = estimatedRowCtaPoint("close", resolveTradeRowBounds());
        if (pointLooksLikeTicket(retry)) {
            getPageElement.logInfo("Skipping estimated close CTA on ticket at "
                    + retry.getX() + "," + retry.getY());
            return;
        }
        getPageElement.logInfo("Retrying close CTA at first-row estimated "
                + retry.getX() + "," + retry.getY());
        abs.tapAt(retry.getX(), retry.getY());
    }

    private boolean tapFirstOpenPositionCta(String buttonName) {
        Point point = firstOpenPositionCtaPoint(buttonName);
        if (point == null) {
            return false;
        }
        getPageElement.logInfo("Tapping " + buttonName + " CTA at " + point.getX() + "," + point.getY());
        abs.tapAt(point.getX(), point.getY());
        return true;
    }

    private boolean openRowAction(String buttonName, Supplier<Boolean> opened) {
        int[] row = resolveTradeRowBounds();
        Point fromIcons = row == null ? null : ctaFromRightmostIcons(
                buttonName, compactIconsOnRow(row[1], row[1] + row[3]));
        if (fromIcons != null && !pointLooksLikeTicket(fromIcons)) {
            getPageElement.logInfo("Tapping " + buttonName + " CTA at icon "
                    + fromIcons.getX() + "," + fromIcons.getY());
            abs.tapAt(fromIcons.getX(), fromIcons.getY());
            if (opened.get()) {
                return true;
            }
        }
        Point estimated = estimatedRowCtaPoint(buttonName, row);
        if (pointLooksLikeTicket(estimated)) {
            getPageElement.logInfo("Skipping estimated " + buttonName + " CTA on ticket at "
                    + estimated.getX() + "," + estimated.getY());
            return false;
        }
        getPageElement.logInfo("Tapping " + buttonName + " CTA at estimated "
                + estimated.getX() + "," + estimated.getY());
        abs.tapAt(estimated.getX(), estimated.getY());
        return opened.get();
    }

    private Point firstOpenPositionCtaPoint(String buttonName) {
        return rowCtaPoint(buttonName, resolveTradeRowBounds());
    }

    private int[] resolveTradeRowBounds() {
        if (isPendingOrderFlow()) {
            return firstListRowBounds();
        }
        int[] row = firstOpenPositionRowBounds();
        return row != null ? row : firstListRowBounds();
    }

    private Point rowCtaPoint(String buttonName, int[] row) {
        if (row == null) {
            return estimatedRowCtaPoint(buttonName, null);
        }
        List<Point> icons = compactIconsOnRow(row[1], row[1] + row[3]);
        Point fromIcons = ctaFromRightmostIcons(buttonName, icons);
        return fromIcons != null ? fromIcons : estimatedRowCtaPoint(buttonName, row);
    }

    private Point ctaFromRightmostIcons(String buttonName, List<Point> icons) {
        String name = buttonName == null ? "" : buttonName.toLowerCase(Locale.ROOT);
        if (icons.size() >= 3) {
            List<Point> cluster = icons.subList(icons.size() - 3, icons.size());
            return switch (name) {
                case "close", "cancel" -> cluster.get(0);
                case "edit" -> cluster.get(1);
                default -> cluster.get(2);
            };
        }
        if (icons.size() == 2 && "edit".equals(name)) {
            return icons.getFirst();
        }
        if (icons.size() == 1 && "detail".equals(name)) {
            return icons.getFirst();
        }
        return null;
    }

    private Point estimatedRowCtaPoint(String buttonName, int[] row) {
        Dimension window = driver.manage().window().getSize();
        int rowRight = row != null ? row[0] + Math.max(row[2], 1) : window.getWidth();
        int x = rowCtaX(buttonName, rowRight);
        int y;
        if (row != null) {
            y = row[1] + Math.max(px(16), row[3] / 2);
        } else {
            y = listAreaTopY() + px(48);
        }
        return new Point(x, y);
    }

    private int rowCtaX(String buttonName, int rowRight) {
        Dimension window = driver.manage().window().getSize();
        String name = buttonName == null ? "" : buttonName.toLowerCase(Locale.ROOT);
        float dpFromRight = switch (name) {
            case "close", "cancel" -> 108f;
            case "edit" -> 68f;
            default -> 28f;
        };
        int x = rowRight - px(dpFromRight);
        int minX = (int) (window.getWidth() * 0.50);
        int maxX = window.getWidth() - px(12);
        return Math.min(maxX, Math.max(minX, x));
    }

    private boolean pointLooksLikeTicket(Point point) {
        return point != null && rowLooksLikeTicket(point.getY() - px(12), point.getY() + px(12));
    }

    private int px(float dp) {
        return Math.max(1, Math.round(dp * pxPerDp()));
    }

    private float pxPerDp() {
        if (driver instanceof AndroidDriver androidDriver) {
            try {
                int dpi = Math.toIntExact(androidDriver.getDisplayDensity());
                if (dpi > 0) {
                    return dpi / 160f;
                }
            } catch (RuntimeException ignored) {
            }
        }
        Dimension window = driver.manage().window().getSize();
        return Math.max(1f, window.getWidth() / 360f);
    }

    private int[] firstOpenPositionRowBounds() {
        int[] fromMarker = rowBoundsAroundSymbol();
        if (fromMarker != null) {
            return fromMarker;
        }
        int minY = listAreaTopY();
        Dimension window = driver.manage().window().getSize();
        int[] best = null;
        int bestY = Integer.MAX_VALUE;
        for (WebElement el : safeFindElements(By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup"))) {
            try {
                if (!el.isDisplayed()) {
                    continue;
                }
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY - 20) {
                    continue;
                }
                if (size.getHeight() < px(36) || size.getHeight() > px(168)) {
                    continue;
                }
                if (size.getWidth() < (int) (window.getWidth() * 0.55)) {
                    continue;
                }
                if (rowLooksLikePending(location.getY(), location.getY() + size.getHeight())) {
                    continue;
                }
                if (rowLooksLikeTicket(location.getY(), location.getY() + size.getHeight())) {
                    continue;
                }
                if (location.getY() < bestY) {
                    bestY = location.getY();
                    best = new int[]{location.getX(), location.getY(), size.getWidth(), size.getHeight()};
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private boolean rowLooksLikePending(int top, int bottom) {
        try {
            for (WebElement el : driver.findElements(By.xpath(
                    "//android.widget.TextView[contains(@text,'Stop') or contains(@text,'Limit')"
                            + " or contains(@text,'Pending') or contains(@text,'stop')"
                            + " or contains(@text,'limit') or contains(@text,'pending')]"))) {
                String text = el.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                String normalized = text.replace('\n', ' ').trim();
                if (normalized.toLowerCase(Locale.ROOT).contains("stop loss")
                        || normalized.toLowerCase(Locale.ROOT).contains("take profit")) {
                    continue;
                }
                if (normalized.contains("/")) {
                    continue;
                }
                if (!normalized.matches("(?i).*(buy|sell)\\s+(stop|limit).*")
                        && !normalized.toLowerCase(Locale.ROOT).contains("pending")) {
                    continue;
                }
                Point location = el.getLocation();
                if (location.getY() >= top - 8 && location.getY() <= bottom + 8) {
                    return true;
                }
            }
        } catch (StaleElementReferenceException ignored) {
        }
        return false;
    }

    private boolean rowLooksLikeTicket(int top, int bottom) {
        try {
            for (WebElement el : driver.findElements(By.xpath(
                    "//*[contains(@text,'Market Order') or contains(@text,'Limit / Stop')"
                            + " or contains(@text,'Est. Margin') or contains(@text,'Estimated Margin')"
                            + " or @text='Lot Size' or @text='Lots' or @text='Lot']"))) {
                String text = el.getText();
                if (text != null && text.matches(".*\\d+\\.\\d+.*Lots.*")) {
                    continue;
                }
                Point location = el.getLocation();
                if (location.getY() >= top - 8 && location.getY() <= bottom + 8) {
                    return true;
                }
            }
        } catch (StaleElementReferenceException ignored) {
        }
        return false;
    }

    private void dismissCancelOrderPromptIfShown() {
        if (!isCancelOrderPromptVisible()) {
            return;
        }
        pressAndroidBack();
        waitUntilOverlayGone();
    }

    private void confirmClosePositionDialogue() {
        By overlay = By.xpath("//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]");
        By overlayClosePosition = By.xpath(
                "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]//*[@text='Close Position']"
        );
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(ExpectedConditions.visibilityOfElementLocated(overlay));
            abs.tapBottomMost(overlayClosePosition, 10);
        } catch (TimeoutException ignored) {
            System.out.println("Close position confirmation overlay was not shown");
        }
    }

    private boolean isPortfolioListVisible() {
        if (headerTitleInTree("Close Position") || headerTitleInTree("Modify Order")) {
            return false;
        }
        if (editPositionHeaderVisible() && !appFooterPresent()) {
            return false;
        }
        return compactTabPoint("History") != null && portfolioShowFilterPresent();
    }

    private boolean isClosePositionPageOpen(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> headerTitleInTree("Close Position")
                            || bottomActionLabelPresent("Close Position")
                            || bottomVisibleClosePositionLabel() != null);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void tapClosePositionSubmit() {
        if (isCancelOrderPromptVisible()) {
            throw new TimeoutException("Cancel Order dialogue was shown instead of Close Position");
        }
        try {
            Point tapPoint = new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> closePositionSubmitPoint());
            abs.tapAt(tapPoint.getX(), tapPoint.getY());
            return;
        } catch (TimeoutException ignored) {
            System.out.println("Bottom Close Position label was not a visible @text node; trying submit fallbacks");
        }
        try {
            abs.tapVisible(AppiumBy.androidUIAutomator("new UiSelector().text(\"Close Position\").instance(1)"), 5);
            return;
        } catch (TimeoutException ignored) {
        }
        Point fallback = closePositionButtonFallbackPoint();
        if (fallback != null) {
            abs.tapAt(fallback.getX(), fallback.getY());
            return;
        }
        Dimension window = driver.manage().window().getSize();
        abs.tapAt(window.getWidth() / 2, (int) (window.getHeight() * 0.90));
    }

    private Point closePositionSubmitPoint() {
        try {
            WebElement bottom = bottomVisibleClosePositionLabel();
            if (bottom == null) {
                return null;
            }
            Point location = bottom.getLocation();
            Dimension size = bottom.getSize();
            if (location.getY() < driver.manage().window().getSize().getHeight() / 2) {
                return null;
            }
            return new Point(location.getX() + size.getWidth() / 2, location.getY() + size.getHeight() / 2);
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private WebElement bottomVisibleClosePositionLabel() {
        WebElement bottom = null;
        int maxY = Integer.MIN_VALUE;
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@text='Close Position' or @content-desc='Close Position']"))) {
            try {
                if (!el.isDisplayed()) {
                    continue;
                }
                int y = el.getLocation().getY();
                if (y >= maxY) {
                    maxY = y;
                    bottom = el;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return bottom;
    }

    private Point closePositionButtonFallbackPoint() {
        try {
            Dimension window = driver.manage().window().getSize();
            int minY = (int) (window.getHeight() * 0.65);
            int minWidth = (int) (window.getWidth() * 0.45);
            Point best = null;
            int bestHeight = Integer.MAX_VALUE;
            for (WebElement el : driver.findElements(By.className("android.view.ViewGroup"))) {
                if (!el.isDisplayed()) {
                    continue;
                }
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY || size.getWidth() < minWidth) {
                    continue;
                }
                if (size.getHeight() < 40 || size.getHeight() > 160) {
                    continue;
                }
                if (size.getHeight() <= bestHeight) {
                    bestHeight = size.getHeight();
                    best = new Point(location.getX() + size.getWidth() / 2, location.getY() + size.getHeight() / 2);
                }
            }
            return best;
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    public void closePositionInDetails() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        if (isPositionDetailsOpen() && !positionDetailsHasCloseCta()) {
            if (isEgm()) {
                leaveEgmPositionDetails();
                if (egmPortfolioVisibleAfterDetails()) {
                    closeEgmPositionFromPortfolio();
                } else {
                    closeEgmPositionFromTradeList();
                }
                return;
            }
            closePositionFromOpenPositionsTab();
            return;
        }
        if (isPositionDetailsOpen()) {
            tapClosePositionOnDetails();
        }
        if (isClosePositionPageOpen(10)) {
            submitOpenClosePosition();
            return;
        }
        if (isPositionDetailsOpen()) {
            tapClosePositionOnDetails();
            if (isClosePositionPageOpen(8)) {
                submitOpenClosePosition();
                return;
            }
            throw new TimeoutException("Close Position page did not open from Position Details");
        }
    }

    // Returns true on the EGM portfolio and false on the trade view. Fails when neither screen appears.
    private boolean egmPortfolioVisibleAfterDetails() {
        try {
            String screen = new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (egmPortfolioVisible()) {
                            return "portfolio";
                        }
                        return stillOnTradeView() ? "trade" : null;
                    });
            return "portfolio".equals(screen);
        } catch (TimeoutException e) {
            throw new TimeoutException("Neither the EGM portfolio nor the trade view was visible after leaving Position Details", e);
        }
    }

    // The EGM trade view also has Open Positions, but only the portfolio has History and the footer.
    private boolean egmPortfolioVisible() {
        return egmTabOnScreen("History") && egmTabOnScreen("Open Positions") && shellFooterVisible();
    }

    private boolean egmTabOnScreen(String tabName) {
        for (WebElement tab : safeFindElements(tabNameLocator(tabName))) {
            try {
                if (boxOnScreen(visibleBox(tab))) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    // The portfolio Close button sits under the footer, so use the portfolio path that scrolls it into view.
    private void closeEgmPositionFromPortfolio() {
        egmOpenCardsBeforeClose = null;
        getPageElement.logInfo("Closing EGM position from the portfolio Open Positions tab");
        AppPortfolioPage portfolio = new AppPortfolioPage(driver);
        portfolio.selectTab("Open Positions");
        if (!openPositionsTabSelected(portfolio)) {
            portfolio.selectTab("Open Positions");
        }
        if (!openPositionsTabSelected(portfolio)) {
            throw new TimeoutException("Open Positions tab was not selected");
        }
        closeOpenPositionFromPortfolio();
    }

    private boolean openPositionsTabSelected(AppPortfolioPage portfolio) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> portfolio.tabIsSelected("Open Positions"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean hasClosePositionButton() {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        return positionDetailsHasCloseCta();
    }

    private boolean positionDetailsHasCloseCta() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> bottomActionLabelPresent("Close Position"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void closePositionFromOpenPositionsTab() {
        getPageElement.logInfo("Position Details has no Close Position CTA; closing from Open Positions");
        tapBack();
        if (isPositionDetailsOpen() && appFooterPresent()) {
            // Hardware BACK from the portfolio root moves EIEHK to the background.
            getPageElement.logInfo("Portfolio root is visible; skipping Android back");
        } else if (isPositionDetailsOpen()) {
            pressAndroidBack();
            try {
                new WebDriverWait(driver, Duration.ofSeconds(5))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> !isPositionDetailsOpen());
            } catch (TimeoutException e) {
                throw new TimeoutException("Position Details stayed open after tapping back");
            }
        }
        AppPortfolioPage portfolio = new AppPortfolioPage(driver);
        portfolio.selectTab("Open Positions");
        if (!openPositionsTabSelected(portfolio)) {
            portfolio.selectTab("Open Positions");
        }
        if (!openPositionsTabSelected(portfolio)) {
            throw new TimeoutException("Open Positions tab was not selected");
        }
        portfolio.tapButtonOnRow("close");
        if (isEditPositionUiVisible()) {
            getPageElement.logInfo("Portfolio close CTA opened Edit Position; leaving and retrying close");
            leaveEditPositionIfOpen();
            portfolio.tapButtonOnRow("close");
        }
        if (!isClosePositionPageOpen(8)) {
            portfolio.tapButtonOnRow("close");
        }
        if (!isClosePositionPageOpen(5)) {
            throw new TimeoutException("Close Position page did not open from Open Positions");
        }
        submitOpenClosePosition();
    }

    private void tapClosePositionOnDetails() {
        By closeOnDetails = By.xpath("//*[@text='Close Position']");
        try {
            abs.tapBottomMost(closeOnDetails, 10);
        } catch (TimeoutException e) {
            tapClosePositionSubmit();
        }
    }

    private void submitOpenClosePosition() {
        tapClosePositionSubmit();
        if (AppSettingPage.isTradeConfirmNeeded) {
            confirmClosePositionDialogue();
        }
        if (isEgm()) {
            confirmEgmCloseIfPrompted();
            waitUntilEgmCloseFinished();
        }
    }

    private boolean isPositionDetailsOpen() {
        return isHeaderPresent("Position Details")
                || isHeaderPresent("Position Detail")
                || headerVisibleByBounds("Open Position Details");
    }

    // RN titles often report location 0,0. Bounds keep the EGM header check on the real control.
    private boolean headerVisibleByBounds(String title) {
        int maxHeaderY = (int) (driver.manage().window().getSize().getHeight() * 0.40);
        for (WebElement label : safeFindElements(By.xpath(
                "//*[@text='" + title + "' or @content-desc='" + title + "']"))) {
            try {
                int[] box = visibleBox(label);
                if (boxOnScreen(box) && box[1] < maxHeaderY) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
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
        if (stopLossPrice != null
                || AppInstrumentDetailsPage.stopLossPrice != null
                || AppEditPositionPage.stopLossPrice != null) {
            values.add("Stop Loss Price");
        }
        if (takeProfitPrice != null
                || AppInstrumentDetailsPage.takeProfitPrice != null
                || AppEditPositionPage.takeProfitPrice != null) {
            values.add("Take Profit Price");
        }
        values.add("Direction");
        values.add("Volume");
        return values;
    }

    public String getDialogueTextAos(String expectedMessage) {
        if (!(driver instanceof AndroidDriver)) {
            return "";
        }
        if (isEgm()) {
            return egmDialogueText(expectedMessage);
        }
        return abs.captureTransientText(
                () -> dialogueTextAos,
                Duration.ofSeconds(5)
        );
    }

    // EGM shows a short toast. The sentence can be split across two lines and is not an overlay TextView.
    private String egmDialogueText(String expectedMessage) {
        String expected = normalizeDialogueMessage(expectedMessage);
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> egmDialogueMessage(expected));
        } catch (TimeoutException e) {
            throw new RuntimeException("Transient text not found within timeout", e);
        }
    }

    private String egmDialogueMessage(String expected) {
        if (expected.isBlank()) {
            return null;
        }
        List<WebElement> elements = safeFindElements(dialogueMessageLocator(expected));
        String fromElements = dialogueMessage(liveDialogueLabels(elements), expected);
        if (fromElements != null) {
            return fromElements;
        }
        return dialogueMessage(sourceDialogueLabels(), expected);
    }

    private By dialogueMessageLocator(String expected) {
        String prefix = dialoguePrefix(expected);
        String suffix = dialogueSuffix(expected);
        return By.xpath(
                "//*[contains(@text," + xpathLiteral(expected) + ")"
                        + " or contains(@content-desc," + xpathLiteral(expected) + ")"
                        + " or contains(@text," + xpathLiteral(prefix) + ")"
                        + " or contains(@content-desc," + xpathLiteral(prefix) + ")"
                        + " or @text=" + xpathLiteral(suffix)
                        + " or @content-desc=" + xpathLiteral(suffix) + "]"
        );
    }

    private String dialoguePrefix(String expected) {
        int split = expected.lastIndexOf(' ');
        return split < 0 ? expected : expected.substring(0, split);
    }

    private String dialogueSuffix(String expected) {
        int split = expected.lastIndexOf(' ');
        return split < 0 ? expected : expected.substring(split + 1);
    }

    private List<String> liveDialogueLabels(List<WebElement> elements) {
        List<String> labels = new ArrayList<>();
        for (WebElement element : elements) {
            try {
                addDialogueLabel(labels, elementAttribute(element, "text"));
                addDialogueLabel(labels, elementAttribute(element, "content-desc"));
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return labels;
    }

    private List<String> sourceDialogueLabels() {
        List<String> labels = new ArrayList<>();
        Matcher attributes = Pattern.compile("(?:text|content-desc|contentDescription)=\"([^\"]*)\"")
                .matcher(egmPageSource());
        while (attributes.find()) {
            addDialogueLabel(labels, xmlText(attributes.group(1)).replace("&#10;", " "));
        }
        return labels;
    }

    private void addDialogueLabel(List<String> labels, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        labels.add(value.trim());
    }

    // Matches the full sentence, or the same sentence split before its last word.
    private String dialogueMessage(List<String> labels, String expected) {
        for (String label : labels) {
            if (expected.equals(normalizeDialogueMessage(label))) {
                return expected;
            }
        }
        String prefix = dialoguePrefix(expected);
        String suffix = dialogueSuffix(expected);
        if (prefix.equals(expected)) {
            return null;
        }
        for (int i = 0; i < labels.size(); i++) {
            if (!prefix.equals(normalizeDialogueMessage(labels.get(i)))) {
                continue;
            }
            for (int j = i + 1; j < labels.size(); j++) {
                String next = normalizeDialogueMessage(labels.get(j));
                if (next.isBlank() || prefix.equals(next)) {
                    continue;
                }
                if (suffix.equals(next)) {
                    return expected;
                }
                break;
            }
        }
        return null;
    }

    private String normalizeDialogueMessage(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\n', ' ').replaceAll("\\s+", " ").trim();
    }

    public void cancelPendingOrderInDetail() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        // EGM pending-order details labels the bottom action Cancel. Other entities use Cancel Order.
        tapBottomAction(isEgm() ? "Cancel" : "Cancel Order");
        confirmCancelPendingOrderDialogue();
    }

    public boolean getPendingOrder() {
        if (driver instanceof AndroidDriver) {
            if (rowsOnPendingOrdersTabAos == null || rowsOnPendingOrdersTabAos.isEmpty()) {
                return false;
            }
            return rowsOnPendingOrdersTabAos.getFirst().isDisplayed();
        }
        return false;
    }

    public boolean getPosition() {
        if (driver instanceof AndroidDriver) {
            if (rowsOnPositionTabAos == null || rowsOnPositionTabAos.isEmpty()) {
                return false;
            }
            return rowsOnPositionTabAos.getFirst().isDisplayed();
        }
        return false;
    }

    public void setLotSize(String symbolLotSize) {
        lotSize = symbolLotSize;
    }

    public void tapBack() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        hideAndroidKeyboard();
        if (!isOnPageWithBackNavigation() && !isEditPositionUiVisible()) {
            return;
        }
        boolean editPositionOpen = editPositionHeaderVisible();
        tapBackChevron();
        dismissLeaveEditPromptIfShown();
        if (editPositionOpen) {
            waitUntilEditPositionHeaderGone();
        }
        // Hardware BACK from the portfolio root moves EIEHK to the background.
        if (appFooterPresent()) {
            getPageElement.logInfo("Portfolio root is visible; skipping Android back");
            return;
        }
        if (editPositionOpen && !editPositionHeaderVisible()) {
            getPageElement.logInfo("Edit Position header is gone; skipping Android back");
            return;
        }
        if (isOnPageWithBackNavigation() || isEditPositionUiVisible()) {
            pressAndroidBack();
            hideAndroidKeyboard();
            abs.bringAppToForeground();
            dismissLeaveEditPromptIfShown();
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !isOnPageWithBackNavigation() && !isEditPositionUiVisible());
        } catch (TimeoutException ignored) {
        }
    }

    public void leaveTradeView() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitUntilOverlayGone();
        hideAndroidKeyboard();
        for (int attempt = 0; attempt < 4; attempt++) {
            if (dismissExitAppPromptIfShown()) {
                getPageElement.logInfo("Dismissed the exit prompt");
            }
            if (exitPromptVisible()) {
                throw new TimeoutException("Exit prompt stayed visible after tapping back");
            }
            if (mainShellVisible()) {
                getPageElement.logInfo("Main shell is visible; skipping further back");
                return;
            }
            if (attempt < 2) {
                tapHeaderBack();
            } else if (stillOnTradeView()) {
                getPageElement.logInfo("Footer still hidden; pressing Android back");
                pressAndroidBack();
            } else {
                getPageElement.logInfo("Trade view is gone; skipping Android back");
                return;
            }
            if (!exitPromptVisible()) {
                waitUntilOverlayGone();
            }
            if (stillOnTradeView()) {
                getPageElement.logInfo("Still on trade view after back attempt " + (attempt + 1));
            }
        }
        dismissExitAppPromptIfShown();
        if (exitPromptVisible()) {
            throw new TimeoutException("Exit prompt stayed visible after tapping back");
        }
    }

    // EGM's footer is Markets / Portfolio / Discover / Me. Other entities use Home / Portfolio.
    private boolean mainShellVisible() {
        if (exitPromptVisible()) {
            return false;
        }
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(2))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> shellFooterVisible());
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean shellFooterVisible() {
        return footerLabelOnScreen("Portfolio")
                && (footerLabelOnScreen("Home") || footerLabelOnScreen("Markets"));
    }

    private static final By EXIT_PROMPT_TITLE = By.xpath(
            "//*[@text='Are you sure to exit?' or @content-desc='Are you sure to exit?']"
    );

    private boolean exitPromptVisible() {
        return exitPromptTitleBox() != null;
    }

    private boolean dismissExitAppPromptIfShown() {
        int[] titleBox = exitPromptTitleBox();
        if (titleBox == null) {
            return false;
        }
        WebElement close = exitPromptCloseButton(titleBox);
        if (close == null) {
            getPageElement.logInfo("Exit prompt close control was not found");
            return false;
        }
        int[] box = visibleBox(close);
        getPageElement.logInfo("Dismissing exit prompt with the close control at "
                + (box == null ? "unknown" : (box[0] + box[2]) / 2 + "," + (box[1] + box[3]) / 2));
        try {
            abs.tapElement(close);
        } catch (StaleElementReferenceException e) {
            return false;
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> exitPromptTitleBox() == null);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private int[] exitPromptTitleBox() {
        for (WebElement title : safeFindElements(EXIT_PROMPT_TITLE)) {
            try {
                int[] box = visibleBox(title);
                if (boxOnScreen(box)) {
                    return box;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    // The close icon sits on the title row, inside the card and above the OK button.
    private WebElement exitPromptCloseButton(int[] titleBox) {
        int[] okBox = exitPromptOkBox(titleBox);
        List<WebElement> candidates = exitPromptCardCandidates();
        if (candidates.isEmpty()) {
            return null;
        }
        int titleMidY = (titleBox[1] + titleBox[3]) / 2;
        int titleMidX = (titleBox[0] + titleBox[2]) / 2;
        int rowSlop = px(28);
        WebElement best = null;
        int bestRight = Integer.MIN_VALUE;
        for (WebElement candidate : candidates) {
            try {
                String label = normalizePromptLabel(promptLabel(candidate));
                if (label.equals("ok") || label.contains("are you sure")) {
                    continue;
                }
                int[] box = visibleBox(candidate);
                if (!boxOnScreen(box)) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width < 16 || height < 16 || width > px(72) || height > px(72)) {
                    continue;
                }
                int midY = (box[1] + box[3]) / 2;
                int midX = (box[0] + box[2]) / 2;
                if (Math.abs(midY - titleMidY) > rowSlop || midX <= titleMidX) {
                    continue;
                }
                if (okBox != null && (box[0] < okBox[0] - px(8) || box[2] > okBox[2] + px(8)
                        || box[3] > okBox[1] + px(4))) {
                    continue;
                }
                if (box[2] > bestRight) {
                    bestRight = box[2];
                    best = candidate;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private int[] exitPromptOkBox(int[] titleBox) {
        int titleMidX = (titleBox[0] + titleBox[2]) / 2;
        int[] best = null;
        int bestTop = Integer.MAX_VALUE;
        for (WebElement ok : safeFindElements(By.xpath("//*[@text='OK' or @content-desc='OK']"))) {
            try {
                int[] box = visibleBox(ok);
                if (!boxOnScreen(box) || box[1] < titleBox[3] - px(8)) {
                    continue;
                }
                if (titleMidX < box[0] || titleMidX > box[2]) {
                    continue;
                }
                if (box[2] - box[0] < px(80)) {
                    continue;
                }
                if (box[1] < bestTop) {
                    bestTop = box[1];
                    best = box;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private List<WebElement> exitPromptCardCandidates() {
        List<WebElement> candidates = new ArrayList<>();
        WebElement card = exitPromptCard();
        if (card == null) {
            return candidates;
        }
        try {
            candidates.addAll(card.findElements(By.xpath(".//*[@clickable='true']")));
            candidates.addAll(card.findElements(By.className("com.horcrux.svg.SvgView")));
        } catch (StaleElementReferenceException ignored) {
            return new ArrayList<>();
        }
        return candidates;
    }

    // Keep the search inside the dialog. A full-screen ancestor would include the watchlist icons behind it.
    private WebElement exitPromptCard() {
        Dimension window = driver.manage().window().getSize();
        int maxWidth = (int) (window.getWidth() * 0.92);
        int maxHeight = (int) (window.getHeight() * 0.85);
        for (WebElement title : safeFindElements(EXIT_PROMPT_TITLE)) {
            try {
                if (!boxOnScreen(visibleBox(title))) {
                    continue;
                }
                List<WebElement> overlays = title.findElements(
                        By.xpath("./ancestor::*[@resource-id='RNE__Overlay']"));
                WebElement overlayCard = smallestCardContainingOk(overlays, maxWidth, maxHeight);
                if (overlayCard != null) {
                    return overlayCard;
                }
                List<WebElement> ancestors = title.findElements(By.xpath("./ancestor::*"));
                WebElement ancestorCard = smallestCardContainingOk(ancestors, maxWidth, maxHeight);
                if (ancestorCard != null) {
                    return ancestorCard;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private WebElement smallestCardContainingOk(List<WebElement> containers, int maxWidth, int maxHeight) {
        WebElement best = null;
        int bestArea = Integer.MAX_VALUE;
        for (WebElement container : containers) {
            try {
                int[] box = visibleBox(container);
                if (!boxOnScreen(box)) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width > maxWidth || height > maxHeight) {
                    continue;
                }
                if (container.findElements(By.xpath(".//*[@text='OK' or @content-desc='OK']")).isEmpty()) {
                    continue;
                }
                int area = width * height;
                if (area < bestArea) {
                    bestArea = area;
                    best = container;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private boolean stillOnTradeView() {
        return compactTabPoint("Positions") != null && compactTabPoint("Pending Orders") != null;
    }

    private void tapBackChevron() {
        tapHeaderBack();
    }

    private void tapHeaderBack() {
        hideAndroidKeyboard();
        Point svg = topLeftHeaderSvg();
        if (svg != null) {
            getPageElement.logInfo("Tapping header back icon at " + svg.getX() + "," + svg.getY());
            abs.tapAt(svg.getX(), svg.getY());
            return;
        }
        WebElement back = headerBackElement();
        if (back != null) {
            int[] box = visibleBox(back);
            if (box != null) {
                Point point = headerIconTapPoint(box);
                getPageElement.logInfo("Tapping header back control at " + point.getX() + "," + point.getY()
                        + " bounds=" + elementAttribute(back, "bounds"));
                abs.tapAt(point.getX(), point.getY());
                return;
            }
        }
        Point point = headerBackPoint();
        getPageElement.logInfo("Tapping header back fallback at " + point.getX() + "," + point.getY());
        abs.tapAt(point.getX(), point.getY());
    }

    private Point headerBackPoint() {
        Point svg = topLeftHeaderSvg();
        if (svg != null) {
            return svg;
        }
        WebElement back = headerBackElement();
        if (back != null) {
            int[] box = visibleBox(back);
            if (box != null) {
                return headerIconTapPoint(box);
            }
        }
        Point labeled = firstHeaderBackLabel();
        if (labeled != null) {
            return labeled;
        }
        Dimension window = driver.manage().window().getSize();
        int x = Math.max(48, (int) (window.getWidth() * 0.066));
        int y = Math.max(200, (int) (window.getHeight() * 0.084));
        y = Math.min(y, (int) (window.getHeight() * 0.12));
        return new Point(x, y);
    }

    private WebElement headerBackElement() {
        Dimension window = driver.manage().window().getSize();
        int maxLeft = (int) (window.getWidth() * 0.15);
        int maxTop = (int) (window.getHeight() * 0.16);
        int maxRight = (int) (window.getWidth() * 0.20);
        int maxWidth = (int) (window.getWidth() * 0.16);
        int maxHeight = (int) (window.getHeight() * 0.14);
        int maxBottom = (int) (window.getHeight() * 0.22);
        for (int index = 0; index < 4; index++) {
            List<WebElement> matches = safeFindElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.view.ViewGroup\").clickable(true).instance(" + index + ")"));
            if (matches.isEmpty()) {
                break;
            }
            WebElement el = matches.get(0);
            if (looksLikeTradeCta(elementAttribute(el, "content-desc"))) {
                continue;
            }
            int[] box = visibleBox(el);
            if (box != null && isHeaderBackBox(box, maxLeft, maxTop, maxRight, maxWidth, maxHeight, maxBottom)) {
                return el;
            }
        }
        return null;
    }

    private Point topLeftHeaderSvg() {
        WebElement svg = topLeftHeaderSvgElement();
        if (svg == null) {
            return null;
        }
        int[] box = visibleBox(svg);
        if (box == null) {
            return null;
        }
        return new Point((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
    }

    private WebElement topLeftHeaderSvgElement() {
        Dimension window = driver.manage().window().getSize();
        int maxLeft = (int) (window.getWidth() * 0.15);
        int maxTop = (int) (window.getHeight() * 0.14);
        int maxRight = (int) (window.getWidth() * 0.18);
        for (int index = 0; index < 3; index++) {
            List<WebElement> matches = safeFindElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"com.horcrux.svg.SvgView\").instance(" + index + ")"));
            if (matches.isEmpty()) {
                break;
            }
            int[] box = visibleBox(matches.get(0));
            if (box == null) {
                continue;
            }
            int width = box[2] - box[0];
            int height = box[3] - box[1];
            if (box[0] > maxLeft || box[1] > maxTop || box[2] > maxRight) {
                continue;
            }
            if (width < 24 || width > 160 || height < 24 || height > 160) {
                continue;
            }
            return matches.get(0);
        }
        return null;
    }

    private Point firstHeaderBackLabel() {
        Dimension window = driver.manage().window().getSize();
        int maxBottom = (int) (window.getHeight() * 0.22);
        for (By locator : List.of(
                By.xpath("//*[@content-desc='Back' or @content-desc='back' or @content-desc='Navigate up']"),
                By.xpath("//*[@text='Back']")
        )) {
            for (WebElement el : safeFindElements(locator)) {
                if (looksLikeTradeCta(elementAttribute(el, "content-desc"))
                        || looksLikeTradeCta(elementAttribute(el, "text"))) {
                    continue;
                }
                int[] box = visibleBox(el);
                if (box == null || box[1] > maxBottom || box[3] > window.getHeight() / 2) {
                    continue;
                }
                return headerIconTapPoint(box);
            }
        }
        return null;
    }

    private boolean isHeaderBackBox(int[] box, int maxLeft, int maxTop, int maxRight,
                                    int maxWidth, int maxHeight, int maxBottom) {
        int width = box[2] - box[0];
        int height = box[3] - box[1];
        return box[0] <= maxLeft
                && box[1] <= maxTop
                && box[2] <= maxRight
                && box[3] <= maxBottom
                && width >= 40
                && width <= maxWidth
                && height >= 40
                && height <= maxHeight;
    }

    private Point headerIconTapPoint(int[] box) {
        int x = (box[0] + box[2]) / 2;
        int iconHeight = Math.min(box[3] - box[1], Math.max(48, (box[3] - box[1]) * 2 / 5));
        int y = box[1] + iconHeight / 2;
        return new Point(x, y);
    }

    private boolean looksLikeTradeCta(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String upper = value.toUpperCase(Locale.ROOT);
        return upper.startsWith("BUY")
                || upper.startsWith("SELL")
                || upper.contains("MARKETS")
                || upper.contains("POSITION")
                || upper.contains("PENDING")
                || upper.contains("OVERVIEW");
    }

    private WebElement pageTitleInHeader() {
        for (String header : Arrays.asList(
                "Edit Position",
                "Position Details",
                "Pending Order Details",
                "Close Position",
                "Modify Order"
        )) {
            WebElement title = topHeaderLabel(header);
            if (title != null) {
                return title;
            }
        }
        return null;
    }

    private void hideAndroidKeyboard() {
        abs.dismissAndroidKeyboardSafely();
    }

    private void pressAndroidBack() {
        if (driver instanceof AndroidDriver androidDriver) {
            androidDriver.pressKey(new KeyEvent(AndroidKey.BACK));
        }
    }

    private boolean isOnPageWithBackNavigation() {
        return isEditPositionUiVisible()
                || headerTitleInTree("Position Details")
                || headerVisibleByBounds("Open Position Details")
                || headerTitleInTree("Pending Order Details")
                || headerTitleInTree("Close Position")
                || headerTitleInTree("Modify Order")
                || isPageTitleVisible("Edit Position")
                || isPageTitleVisible("Position Details")
                || isPageTitleVisible("Pending Order Details")
                || isPageTitleVisible("Close Position")
                || isPageTitleVisible("Modify Order");
    }

    public void captureVisibleRowPrice() {
        By rowTexts = By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]" +
                        "/android.view.ViewGroup/android.widget.TextView"
        );
        try {
            String price = firstPriceLikeText(safeFindElements(rowTexts));
            if (price != null) {
                openPositionOpenPrice = price;
                openOrderTargetPrice = price;
            }
        } catch (StaleElementReferenceException ignored) {
        }
    }

    public void getOpenPositionOpenPrice() {
        By rowTexts = By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]" +
                        "/android.view.ViewGroup/android.widget.TextView"
        );
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);
        openPositionOpenPrice = wait.until(d -> firstPriceLikeText(d.findElements(rowTexts)));
    }

    public void getPendingOrderTargetPrice() {
        By rowTexts = By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup" +
                        "/android.view.ViewGroup/android.widget.TextView"
        );
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);
        openOrderTargetPrice = wait.until(d -> firstPriceLikeText(d.findElements(rowTexts)));
    }

    private String firstPriceLikeText(List<WebElement> texts) {
        if (texts == null || texts.isEmpty()) {
            return null;
        }
        for (WebElement element : texts) {
            try {
                String text = element.getText();
                if (text != null && text.trim().matches("\\d+[.,]\\d+")) {
                    return text.trim();
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    public void closeDialogue() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        if (driver.findElements(By.xpath("//android.view.ViewGroup[@resource-id='RNE__Overlay']")).isEmpty()) {
            return;
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .ignoring(StaleElementReferenceException.class)
                    .until(ExpectedConditions.visibilityOf(closeDialogueBtnAos));
            closeDialogueBtnAos.click();
        } catch (TimeoutException | NoSuchElementException e) {
            getPageElement.logInfo("Confirmation dialogue close button was not visible");
        }
    }

    // EIEHK instrument Positions rows show "BUY 0.01" and leave the symbol in the page header.
    // Read text and content-desc. The lot is on the same line as BUY/SELL, to its right.
    public String openPositionVolume(String symbol, String direction) {
        if (!(driver instanceof AndroidDriver)) {
            return null;
        }
        if (symbol == null || symbol.isBlank() || direction == null || direction.isBlank()) {
            throw new NoSuchElementException("Open position symbol or direction is missing");
        }
        String wantedSymbol = symbol.trim();
        String wantedDirection = direction.trim();
        waitUntilOverlayGone();
        closeDialogue();
        tapListTab("Positions");
        waitForFirstListRow();
        try {
            String volume = new WebDriverWait(driver, Duration.ofSeconds(20))
                    .pollingEvery(Duration.ofMillis(400))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> volumeOnTopOpenPosition(wantedSymbol, wantedDirection));
            if (volume == null || volume.isBlank()) {
                throw new NoSuchElementException("Open position volume was not visible on the Positions tab for "
                        + wantedSymbol + " " + wantedDirection);
            }
            getPageElement.logInfo("Positions tab volume for " + wantedSymbol + " "
                    + wantedDirection + " is " + volume);
            return volume;
        } catch (TimeoutException e) {
            getPageElement.logInfo("Open position volume was not visible for " + wantedSymbol
                    + " " + wantedDirection);
            throw new NoSuchElementException("Open position volume was not visible on the Positions tab for "
                    + wantedSymbol + " " + wantedDirection);
        }
    }

    private String volumeOnTopOpenPosition(String symbol, String direction) {
        if (!tradeHeaderShowsSymbol(symbol)) {
            return null;
        }
        List<PositionLabel> labels = positionLabelsInList();
        PositionMatch match = topOpenPosition(labels, symbol, direction);
        if (match == null) {
            match = topOpenDirectionRow(labels, direction);
        }
        if (match == null) {
            return null;
        }
        String volume = volumeBesideDirection(match.direction, labels, direction);
        if (volume == null || volume.isBlank()) {
            return null;
        }
        return volume;
    }

    // The symbol is the trade-view header. Position rows do not repeat it.
    private boolean tradeHeaderShowsSymbol(String symbol) {
        if (symbol == null || !symbol.matches("[A-Za-z0-9]+")) {
            return false;
        }
        By locator = By.xpath("//*[@text='" + symbol + "' or @content-desc='" + symbol + "'"
                + " or contains(@text,'" + symbol + "') or contains(@content-desc,'" + symbol + "')]");
        return !safeFindElements(locator).isEmpty();
    }

    // Topmost open-position row for this direction, below Open Positions and above the quote buttons.
    private PositionMatch topOpenDirectionRow(List<PositionLabel> labels, String direction) {
        int minY = openPositionsListTop();
        int maxY = orderTicketTop();
        PositionMatch best = null;
        for (PositionLabel label : labels) {
            if (label.top < minY || label.centerY() >= maxY) {
                continue;
            }
            if (!isDirectionVolumeAnchor(label, direction)) {
                continue;
            }
            if (best == null || label.top < best.top) {
                best = new PositionMatch(label, label.top);
            }
        }
        return best;
    }

    private int openPositionsListTop() {
        Integer openPositionsBottom = compactTabBottomY("Open Positions");
        return openPositionsBottom != null ? openPositionsBottom : listAreaTopY();
    }

    private boolean isDirectionVolumeAnchor(PositionLabel label, String direction) {
        if (!matchesDirectionVolume(label.text, direction)
                && !matchesDirectionVolume(label.contentDesc, direction)) {
            return false;
        }
        int width = label.right - label.left;
        int height = label.bottom - label.top;
        if (width <= 0 || height <= 0 || height > px(80)) {
            return false;
        }
        int screenWidth = driver.manage().window().getSize().getWidth();
        return width <= (int) (screenWidth * 0.72);
    }

    private boolean matchesDirectionVolume(String value, String direction) {
        if (value == null || value.isBlank() || direction == null || direction.isBlank()) {
            return false;
        }
        String text = value.trim();
        if (text.equalsIgnoreCase(direction)) {
            return true;
        }
        return text.matches("(?i)" + Pattern.quote(direction) + "\\s+\\d.*");
    }

    private PositionMatch topOpenPosition(List<PositionLabel> labels, String symbol, String direction) {
        PositionMatch best = null;
        for (PositionLabel symbolLabel : labels) {
            if (!isCompactToken(symbolLabel, symbol)) {
                continue;
            }
            PositionLabel directionLabel = compactDirectionOnRow(labels, symbolLabel, direction);
            if (directionLabel == null) {
                continue;
            }
            int top = Math.min(symbolLabel.top, directionLabel.top);
            if (best == null || top < best.top) {
                best = new PositionMatch(directionLabel, top);
            }
        }
        if (best != null) {
            return best;
        }
        for (PositionLabel label : labels) {
            if (!isCombinedPositionRow(label, symbol, direction)) {
                continue;
            }
            if (best == null || label.top < best.top) {
                best = new PositionMatch(label, label.top);
            }
        }
        return best;
    }

    private PositionLabel compactDirectionOnRow(List<PositionLabel> labels, PositionLabel symbolLabel, String direction) {
        int minY = symbolLabel.top - px(24);
        int maxY = symbolLabel.bottom + px(140);
        PositionLabel best = null;
        int bestGap = Integer.MAX_VALUE;
        for (PositionLabel label : labels) {
            if (label == symbolLabel || !isCompactToken(label, direction)) {
                continue;
            }
            int centerY = label.centerY();
            if (centerY < minY || centerY > maxY) {
                continue;
            }
            int gap = Math.abs(centerY - symbolLabel.centerY());
            if (gap < bestGap) {
                bestGap = gap;
                best = label;
            }
        }
        return best;
    }

    private boolean isCompactToken(PositionLabel label, String token) {
        if (!equalsToken(label.text, token) && !equalsToken(label.contentDesc, token)) {
            return false;
        }
        int width = label.right - label.left;
        int height = label.bottom - label.top;
        if (width <= 0 || height <= 0 || height > px(80)) {
            return false;
        }
        int screenWidth = driver.manage().window().getSize().getWidth();
        return width <= (int) (screenWidth * 0.45);
    }

    private boolean isCombinedPositionRow(PositionLabel label, String symbol, String direction) {
        boolean inText = containsToken(label.text, symbol) && containsToken(label.text, direction);
        boolean inDesc = containsToken(label.contentDesc, symbol) && containsToken(label.contentDesc, direction);
        if (!inText && !inDesc) {
            return false;
        }
        int height = label.bottom - label.top;
        int width = label.right - label.left;
        if (height < px(28) || height > px(180) || width <= 0) {
            return false;
        }
        int screenWidth = driver.manage().window().getSize().getWidth();
        return width >= (int) (screenWidth * 0.45);
    }

    private String volumeBesideDirection(PositionLabel direction, List<PositionLabel> labels, String directionName) {
        String bestLots = null;
        String bestNumeric = null;
        int bestLotsLeft = Integer.MAX_VALUE;
        int bestNumericLeft = Integer.MAX_VALUE;
        bestLots = preferLotsToken(bestLots, volumeTokenAfterDirection(direction.text, directionName));
        bestLots = preferLotsToken(bestLots, volumeTokenAfterDirection(direction.contentDesc, directionName));
        String embeddedNumeric = firstNonLots(
                volumeTokenAfterDirection(direction.text, directionName),
                volumeTokenAfterDirection(direction.contentDesc, directionName));
        if (bestLots == null) {
            bestNumeric = embeddedNumeric;
        }
        int band = Math.max(px(16), 20);
        int centerY = direction.centerY();
        int screenWidth = driver.manage().window().getSize().getWidth();
        boolean wideAnchor = direction.right - direction.left > (int) (screenWidth * 0.45);
        for (PositionLabel other : labels) {
            if (other == direction) {
                continue;
            }
            boolean sameBand = Math.abs(other.centerY() - centerY) <= band
                    && other.left >= direction.right - px(8);
            boolean insideWideRow = wideAnchor
                    && other.left >= direction.left - px(4)
                    && other.top >= direction.top - px(4)
                    && other.bottom <= direction.bottom + px(8);
            if (!sameBand && !insideWideRow) {
                continue;
            }
            for (String raw : new String[]{other.text, other.contentDesc}) {
                String token = classifyLotToken(raw);
                if (token == null) {
                    continue;
                }
                boolean hasLots = raw.toLowerCase(Locale.ROOT).contains("lot");
                if (hasLots && other.left < bestLotsLeft) {
                    bestLotsLeft = other.left;
                    bestLots = token;
                } else if (!hasLots && bestLots == null && other.left < bestNumericLeft) {
                    bestNumericLeft = other.left;
                    bestNumeric = token;
                }
            }
        }
        String chosen = bestLots != null ? bestLots : bestNumeric;
        if (chosen == null || chosen.isBlank()) {
            return null;
        }
        String canonical = getPageElement.canonicalizeVolume(chosen);
        if (canonical == null || canonical.isBlank() || !isLotScaleNumber(canonical)) {
            return null;
        }
        return canonical;
    }

    private String preferLotsToken(String current, String candidate) {
        if (candidate == null || !candidate.toLowerCase(Locale.ROOT).contains("lot")) {
            return current;
        }
        return current == null ? candidate : current;
    }

    private String firstNonLots(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.toLowerCase(Locale.ROOT).contains("lot")) {
                return value;
            }
        }
        return null;
    }

    private String volumeTokenAfterDirection(String raw, String direction) {
        if (raw == null || raw.isBlank() || equalsToken(raw, direction)) {
            return null;
        }
        Matcher dir = Pattern.compile(
                "(?i)(^|[^A-Za-z])" + Pattern.quote(direction) + "([^A-Za-z]|$)").matcher(raw);
        if (!dir.find()) {
            return null;
        }
        return classifyLotToken(raw.substring(dir.end()));
    }

    private String classifyLotToken(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String text = raw.replace('\n', ' ').replace('\u00A0', ' ').trim();
        if (text.startsWith("+") || text.startsWith("-")) {
            return null;
        }
        Matcher labeled = Pattern.compile("(?i)(\\d+(?:[.,]\\d+)?)\\s*Lots?").matcher(text);
        if (labeled.find()) {
            return labeled.group(0).trim();
        }
        Matcher glued = Pattern.compile("(?i)(\\d+(?:[.,]\\d+)?)Lots?").matcher(text);
        if (glued.find()) {
            return glued.group(0).trim();
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("usd") || lower.contains("hkd") || lower.contains("cnh") || text.contains("%")) {
            return null;
        }
        Matcher number = Pattern.compile("\\d+(?:[.,]\\d+)?").matcher(text);
        while (number.find()) {
            String token = number.group();
            if (isLotScaleNumber(token)) {
                return token;
            }
        }
        return null;
    }

    // Reject quote-sized numbers. Configured max lot is 10. XAUUSD and XAGUSD prices are larger.
    private boolean isLotScaleNumber(String text) {
        String normalized = text.replaceAll("(?i)\\s*lots?", "").trim();
        if (normalized.contains(",") && !normalized.contains(".")) {
            normalized = normalized.replace(',', '.');
        } else {
            normalized = normalized.replace(",", "");
        }
        try {
            BigDecimal value = new BigDecimal(normalized);
            return value.compareTo(BigDecimal.ZERO) > 0
                    && value.compareTo(new BigDecimal("20")) <= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private List<PositionLabel> positionLabelsInList() {
        int minY = listAreaTopY() - 10;
        int maxY = driver.manage().window().getSize().getHeight();
        List<PositionLabel> labels = new ArrayList<>();
        for (WebElement element : safeFindElements(By.xpath("//*[@text or @content-desc]"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null || box[1] < minY || box[1] >= maxY) {
                    continue;
                }
                String text = elementAttribute(element, "text");
                String contentDesc = elementAttribute(element, "content-desc");
                if (text == null && contentDesc == null) {
                    continue;
                }
                labels.add(new PositionLabel(text, contentDesc, box[0], box[1], box[2], box[3]));
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return labels;
    }

    private boolean equalsToken(String value, String expected) {
        return value != null && expected != null && value.trim().equalsIgnoreCase(expected);
    }

    private boolean containsToken(String value, String token) {
        if (value == null || token == null || token.isBlank()) {
            return false;
        }
        return Pattern.compile("(?i)(^|[^A-Za-z0-9])" + Pattern.quote(token) + "([^A-Za-z0-9]|$)")
                .matcher(value)
                .find();
    }

    public String getOpenPositionTime() {
        if (!(driver instanceof AndroidDriver)) {
            return null;
        }
        waitUntilOverlayGone();
        closeDialogue();
        tapListTab("Positions");
        waitForFirstListRow();
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(20))
                    .pollingEvery(Duration.ofMillis(400))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> firstOpenPositionDateText());
        } catch (TimeoutException e) {
            List<String> candidates = dateCandidatesFromPageSource();
            if (!candidates.isEmpty()) {
                getPageElement.logInfo("Open position date found from page source: " + candidates.getFirst());
                return candidates.getFirst();
            }
            getPageElement.logInfo("Open position date was not visible. sourceCandidates=" + candidates);
            throw new NoSuchElementException("Open position date was not visible on the Positions tab");
        }
    }

    public boolean isOpenPositionDateValid() {
        return abs.dateValidator(getOpenPositionTime());
    }

    private String firstOpenPositionDateText() {
        String fromLocator = dateTimeFromTargetedLocators();
        if (fromLocator != null) {
            return fromLocator;
        }
        String fromRow = dateTimeFromTexts(visibleRowTexts(firstRowDateBounds()));
        if (fromRow != null) {
            return fromRow;
        }
        return dateTimeFromTexts(visibleRowTexts(listAreaBounds()));
    }

    private String dateTimeFromTargetedLocators() {
        int minY = listAreaTopY() - 24;
        String best = null;
        int bestY = Integer.MAX_VALUE;
        for (By locator : openPositionDateLocators()) {
            List<WebElement> matches;
            try {
                matches = safeFindElements(locator);
            } catch (Exception e) {
                getPageElement.logInfo("Open position date locator failed: " + e.getMessage());
                continue;
            }
            for (WebElement el : matches) {
                try {
                    Point location = el.getLocation();
                    if (location.getY() < minY) {
                        continue;
                    }
                    String parsed = firstDateTime(elementText(el));
                    if (parsed == null) {
                        continue;
                    }
                    if (location.getY() < bestY) {
                        bestY = location.getY();
                        best = parsed;
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    private List<By> openPositionDateLocators() {
        return List.of(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().textMatches(\".*\\\\d{4}-\\\\d{2}-\\\\d{2}\\\\s+\\\\d{2}:\\\\d{2}:\\\\d{2}.*\")"),
                By.xpath("//android.widget.TextView[contains(@text,'-') and contains(@text,':')]"),
                By.xpath("//*[contains(@content-desc,'-') and contains(@content-desc,':')]"),
                By.xpath("//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]"
                        + "/android.view.ViewGroup/android.widget.TextView")
        );
    }

    private String elementText(WebElement el) {
        try {
            String text = el.getText();
            if (text != null && !text.isBlank()) {
                return text.trim();
            }
        } catch (StaleElementReferenceException ignored) {
        } catch (Exception ignored) {
        }
        try {
            String text = el.getAttribute("text");
            if (text != null && !text.isBlank()) {
                return text.trim();
            }
        } catch (Exception ignored) {
        }
        try {
            String desc = el.getAttribute("content-desc");
            if (desc != null && !desc.isBlank()) {
                return desc.trim();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private List<String> visibleRowTexts(int[] area) {
        List<String> texts = new ArrayList<>();
        if (area == null) {
            return texts;
        }
        int top = area[1];
        int bottom = area[1] + area[3];
        for (WebElement el : safeFindElements(By.xpath(
                "//*[(contains(@text,'-') and contains(@text,':'))"
                        + " or (contains(@content-desc,'-') and contains(@content-desc,':'))"
                        + " or string-length(@text)=10 or string-length(@text)=8]"))) {
            try {
                Point location = el.getLocation();
                if (location.getY() < top - 16 || location.getY() > bottom + 16) {
                    continue;
                }
                String value = elementText(el);
                if (!value.isBlank()) {
                    texts.add(value);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return texts;
    }

    private int[] firstRowDateBounds() {
        int[] row = firstListRowBounds();
        if (row == null) {
            return listAreaBounds();
        }
        Dimension window = driver.manage().window().getSize();
        int extra = Math.max(180, (int) (window.getHeight() * 0.08));
        return new int[]{row[0], row[1], row[2], row[3] + extra};
    }

    private int[] listAreaBounds() {
        Dimension window = driver.manage().window().getSize();
        int top = listAreaTopY();
        return new int[]{0, top, window.getWidth(), Math.max(120, window.getHeight() - top - 80)};
    }

    private String dateTimeFromTexts(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return null;
        }
        for (String text : texts) {
            String parsed = firstDateTime(text);
            if (parsed != null) {
                return parsed;
            }
        }
        String dateOnly = null;
        String timeOnly = null;
        for (String text : texts) {
            if (dateOnly == null && text.matches("\\d{4}[-/]\\d{2}[-/]\\d{2}")) {
                dateOnly = text.replace('/', '-');
            }
            if (timeOnly == null && text.matches("\\d{2}:\\d{2}:\\d{2}")) {
                timeOnly = text;
            }
        }
        if (dateOnly != null && timeOnly != null) {
            String combined = dateOnly + " " + timeOnly;
            if (abs.dateValidator(combined)) {
                return combined;
            }
        }
        return null;
    }

    private String firstDateTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        Matcher matcher = Pattern.compile("(\\d{4})[-/](\\d{2})[-/](\\d{2})\\s+(\\d{2}):(\\d{2}):(\\d{2})")
                .matcher(text.replace('\u00A0', ' '));
        if (matcher.find()) {
            String normalized = matcher.group(1) + "-" + matcher.group(2) + "-" + matcher.group(3)
                    + " " + matcher.group(4) + ":" + matcher.group(5) + ":" + matcher.group(6);
            return abs.dateValidator(normalized) ? normalized : null;
        }
        String trimmed = text.trim();
        return abs.dateValidator(trimmed) ? trimmed : null;
    }

    private List<String> dateCandidatesFromPageSource() {
        List<String> found = new ArrayList<>();
        try {
            String source = driver.getPageSource();
            if (source == null || source.isBlank()) {
                return found;
            }
            Matcher matcher = Pattern.compile("(\\d{4})[-/](\\d{2})[-/](\\d{2})\\s+(\\d{2}):(\\d{2}):(\\d{2})")
                    .matcher(source);
            while (matcher.find()) {
                String normalized = matcher.group(1) + "-" + matcher.group(2) + "-" + matcher.group(3)
                        + " " + matcher.group(4) + ":" + matcher.group(5) + ":" + matcher.group(6);
                if (abs.dateValidator(normalized) && !found.contains(normalized)) {
                    found.add(normalized);
                }
            }
        } catch (Exception e) {
            getPageElement.logInfo("Failed to read page source for open position date: " + e.getMessage());
        }
        return found;
    }

    public void selectTab(String tabName){
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        tapListTab(tabName);
    }

    public int captureOpenPositionCount() {
        hideAndroidKeyboard();
        waitUntilOverlayGone();
        tapListTab("Positions");
        waitForFirstListRowReady();
        positionsCount = countVisiblePositionRows();
        firstPositionRowText = firstPositionFingerprint();
        getPageElement.logInfo("Cached positionsCount=" + positionsCount
                + ", firstRow=[" + firstPositionRowText + "]");
        return positionsCount;
    }

    public boolean isNewOpenPositionDisplayed() {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        hideAndroidKeyboard();
        waitUntilOverlayGone();
        tapListTab("Positions");
        waitForFirstListRowReady();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isCreatedPositionOnList());
            String afterRow = firstPositionFingerprint();
            int afterCount = countVisiblePositionRows();
            getPageElement.logInfo("After order: visibleRows=" + afterCount
                    + " cachedCount=" + positionsCount
                    + " firstRow=[" + afterRow + "]");
            return true;
        } catch (TimeoutException e) {
            getPageElement.logInfo("New position not found. cachedCount=" + positionsCount
                    + " visibleRows=" + countVisiblePositionRows()
                    + " cachedFirstRow=[" + firstPositionRowText + "]"
                    + " currentFirstRow=[" + firstPositionFingerprint() + "]");
            return false;
        }
    }

    public int getNumberOfPositions() {
        if (!(driver instanceof AndroidDriver)) {
            return 0;
        }
        waitUntilOverlayGone();
        tapListTab("Positions");
        return countVisiblePositionRowsStable();
    }

    private int countVisiblePositionRowsStable() {
        waitForFirstListRow();
        return countVisiblePositionRows();
    }

    private int countVisiblePositionRows() {
        if (isEgm()) {
            int fromCards = countEgmOpenPositionCards();
            if (fromCards > 0) {
                return fromCards;
            }
        }
        int fromDirection = countDirectionLabelsInList();
        if (fromDirection > 0) {
            return fromDirection;
        }
        return countWideListRows();
    }

    private int countDirectionLabelsInList() {
        int minY = listAreaTopY();
        Dimension window = driver.manage().window().getSize();
        int maxLabelWidth = (int) (window.getWidth() * 0.28);
        Set<Integer> rows = new TreeSet<>();
        for (WebElement el : safeFindElements(By.xpath(
                "//*[@text='BUY' or @text='SELL' or @text='Buy' or @text='Sell']"))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY - 10) {
                    continue;
                }
                if (size.getHeight() > 56 || size.getWidth() > maxLabelWidth) {
                    continue;
                }
                if (size.getWidth() <= 0 || size.getHeight() < 8) {
                    continue;
                }
                rows.add(Math.round(location.getY() / 24f) * 24);
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return rows.size();
    }

    private int countWideListRows() {
        int minY = listAreaTopY();
        Dimension window = driver.manage().window().getSize();
        Set<Integer> rows = new TreeSet<>();
        for (WebElement el : driver.findElements(By.xpath(
                "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup"))) {
            try {
                if (!el.isDisplayed()) {
                    continue;
                }
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY - 20) {
                    continue;
                }
                if (size.getHeight() < px(36) || size.getHeight() > px(168)) {
                    continue;
                }
                if (size.getWidth() < (int) (window.getWidth() * 0.55)) {
                    continue;
                }
                rows.add(Math.round(location.getY() / 20f) * 20);
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return rows.size();
    }

    private String firstPositionFingerprint() {
        int[] row = isPendingOrderFlow() ? firstListRowBounds() : firstOpenPositionRowBounds();
        if (row == null) {
            row = firstListRowBounds();
        }
        if (row == null) {
            return "";
        }
        String symbol = AppMarketsPage.tradeSymbol;
        StringBuilder text = new StringBuilder();
        int top = row[1];
        int extra = Math.max(120, (int) (driver.manage().window().getSize().getHeight() * 0.06));
        int bottom = row[1] + row[3] + extra;
        for (WebElement el : safeFindElements(By.className("android.widget.TextView"))) {
            try {
                Point location = el.getLocation();
                if (location.getY() < top - 8 || location.getY() > bottom + 8) {
                    continue;
                }
                String value = el.getText();
                if (value == null || value.isBlank()) {
                    try {
                        value = el.getAttribute("content-desc");
                    } catch (Exception ignored) {
                        value = "";
                    }
                }
                if (isStablePositionToken(value, symbol)) {
                    text.append(value.trim()).append('|');
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return text.toString();
    }

    private boolean isStablePositionToken(String value, String symbol) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String text = value.trim();
        if (text.equalsIgnoreCase("BUY") || text.equalsIgnoreCase("SELL")) {
            return true;
        }
        if (symbol != null && !symbol.isBlank() && text.contains(symbol)) {
            return true;
        }
        if (text.matches("\\d{1,2}:\\d{2}(?::\\d{2})?")) {
            return true;
        }
        if (text.matches("\\d{4}[-/]\\d{2}[-/]\\d{2}.*\\d{2}:\\d{2}(?::\\d{2})?")) {
            return true;
        }
        if (text.matches("(?i)(buy|sell)\\s+(stop|limit)")) {
            return true;
        }
        return text.matches("\\d+\\.\\d{1,2}");
    }

    private boolean isCreatedPositionOnList() {
        int visibleRows = countVisiblePositionRows();
        if (visibleRows > positionsCount) {
            return true;
        }
        String currentRow = firstPositionFingerprint();
        if (currentRow.isBlank() || currentRow.equals(firstPositionRowText)) {
            return false;
        }
        String direction = selectedDirection;
        if (direction == null || direction.isBlank()) {
            return true;
        }
        return currentRow.toUpperCase(Locale.ROOT).contains(direction.toUpperCase(Locale.ROOT));
    }

    public int capturePendingOrderCount() {
        waitUntilOverlayGone();
        tapListTab("Pending Orders");
        waitForPendingListRow();
        pendingOrdersCount = countVisiblePendingRows();
        firstPendingOrderRowText = firstPendingOrderFingerprint();
        getPageElement.logInfo("Cached pendingOrdersCount=" + pendingOrdersCount
                + ", firstRow=[" + firstPendingOrderRowText + "]");
        return pendingOrdersCount;
    }

    public boolean isNewPendingOrderDisplayed() {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        waitUntilOverlayGone();
        tapListTab("Pending Orders");
        waitForPendingListRow();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isCreatedPendingOrderOnList());
            String afterRow = firstPendingOrderFingerprint();
            int afterCount = countVisiblePendingRows();
            getPageElement.logInfo("After pending order: visibleRows=" + afterCount
                    + " cachedCount=" + pendingOrdersCount
                    + " firstRow=[" + afterRow + "]");
            return true;
        } catch (TimeoutException e) {
            getPageElement.logInfo("New pending order not found. cachedCount=" + pendingOrdersCount
                    + " visibleRows=" + countVisiblePendingRows()
                    + " cachedFirstRow=[" + firstPendingOrderRowText + "]"
                    + " currentFirstRow=[" + firstPendingOrderFingerprint() + "]");
            return false;
        }
    }

    public int getNumberOfPendingOrders() {
        if (!(driver instanceof AndroidDriver)) {
            return 0;
        }
        waitUntilOverlayGone();
        tapListTab("Pending Orders");
        waitForPendingListRow();
        return countVisiblePendingRows();
    }

    // The created card is identified by direction, Limit/Stop, and price. A missing identity is not an empty list.
    public boolean createdPendingOrderDisappeared() {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        if (!createdPendingOrderIdentityPresent()) {
            getPageElement.logInfo("Created pending order identity was missing");
            return false;
        }
        waitUntilOverlayGone();
        tapListTab("Pending Orders");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> createdPendingOrderAbsentOnReadableSnapshot() ? Boolean.TRUE : null);
            return true;
        } catch (TimeoutException e) {
            getPageElement.logInfo(
                    "Created pending order was still visible, or the pending list hierarchy was not readable");
            return false;
        }
    }

    // A failed or empty hierarchy is unknown. Only a readable snapshot can show the created card is gone.
    private boolean createdPendingOrderAbsentOnReadableSnapshot() {
        String source;
        try {
            source = driver.getPageSource();
        } catch (RuntimeException e) {
            return false;
        }
        if (source == null || source.isBlank()) {
            return false;
        }
        List<EgmUiNode> nodes = egmUiNodes(source);
        if (nodes.isEmpty()) {
            return false;
        }
        return egmCreatedPendingHit(egmPendingActionHits("Cancel", nodes)) == null;
    }

    private boolean createdPendingOrderIdentityPresent() {
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String side = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        return !direction.isBlank() && side != null && price != null && !price.isBlank();
    }

    private void waitForPendingListRow() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> firstListRowBounds() != null
                            || (isEgm() && !egmPendingCancelHits().isEmpty()));
        } catch (TimeoutException ignored) {
        }
    }

    private int countVisiblePendingRows() {
        if (isEgm()) {
            return countEgmPendingOrderCards();
        }
        int fromType = countPendingTypeLabelsInList();
        if (fromType > 0) {
            return fromType;
        }
        int fromDirection = countDirectionLabelsInList();
        if (fromDirection > 0) {
            return fromDirection;
        }
        return countWideListRows();
    }

    private int countPendingTypeLabelsInList() {
        int minY = listAreaTopY();
        Dimension window = driver.manage().window().getSize();
        int maxLabelWidth = (int) (window.getWidth() * 0.40);
        Set<Integer> rows = new TreeSet<>();
        for (WebElement el : safeFindElements(By.xpath(
                "//*[contains(@text,'Stop') or contains(@text,'Limit')"
                        + " or contains(@text,'stop') or contains(@text,'limit')]"))) {
            try {
                String text = el.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                String normalized = text.replace('\n', ' ').trim();
                if (!normalized.matches("(?i).*(buy|sell)\\s+(stop|limit).*")) {
                    continue;
                }
                if (normalized.contains("/")) {
                    continue;
                }
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < minY - 10) {
                    continue;
                }
                if (size.getHeight() > 72 || size.getWidth() > maxLabelWidth) {
                    continue;
                }
                if (size.getWidth() <= 0 || size.getHeight() < 8) {
                    continue;
                }
                rows.add(Math.round(location.getY() / 24f) * 24);
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return rows.size();
    }

    private String firstPendingOrderFingerprint() {
        if (isEgm()) {
            String egmRow = egmPendingOrderFingerprint();
            if (!egmRow.isBlank()) {
                return egmRow;
            }
        }
        int[] row = firstListRowBounds();
        if (row == null) {
            return "";
        }
        String symbol = AppMarketsPage.tradeSymbol;
        StringBuilder text = new StringBuilder();
        int top = row[1];
        int extra = Math.max(120, (int) (driver.manage().window().getSize().getHeight() * 0.06));
        int bottom = row[1] + row[3] + extra;
        for (WebElement el : safeFindElements(By.className("android.widget.TextView"))) {
            try {
                Point location = el.getLocation();
                if (location.getY() < top - 8 || location.getY() > bottom + 8) {
                    continue;
                }
                String value = el.getText();
                if (isStablePositionToken(value, symbol)) {
                    text.append(value.trim()).append('|');
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return text.toString();
    }

    private boolean isCreatedPendingOrderOnList() {
        if (isEgm()) {
            return egmCreatedPendingOrderVisible();
        }
        int visibleRows = countVisiblePendingRows();
        if (visibleRows > pendingOrdersCount) {
            return true;
        }
        String currentRow = firstPendingOrderFingerprint();
        if (currentRow.isBlank() || currentRow.equals(firstPendingOrderRowText)) {
            return false;
        }
        String currentUpper = currentRow.toUpperCase(Locale.ROOT);
        String direction = selectedDirection;
        if (direction != null && !direction.isBlank()
                && currentUpper.contains(direction.toUpperCase(Locale.ROOT))) {
            return true;
        }
        String orderType = AppInstrumentDetailsPage.stopOrderType;
        return orderType != null && !orderType.isBlank()
                && currentUpper.contains(orderType.toUpperCase(Locale.ROOT));
    }

    // EGM pending cards show separate Buy/Sell and Stop/Limit chips, plus a wide Cancel button.
    // Live elements go stale on each quote tick and often report location 0,0, so one page-source
    // snapshot supplies both the button bounds and the labels on that card.
    private int countEgmPendingOrderCards() {
        List<int[]> cards = new ArrayList<>();
        for (EgmPendingHit hit : egmPendingCancelHits()) {
            boolean sameCard = false;
            for (int[] box : cards) {
                if (cancelBoxesShareCard(box, hit.box)) {
                    sameCard = true;
                    break;
                }
            }
            if (!sameCard) {
                cards.add(hit.box);
            }
        }
        return cards.size();
    }

    // A Cancel label and its parent button overlap. Separate cards are stacked and do not overlap.
    private boolean cancelBoxesShareCard(int[] left, int[] right) {
        return left[1] < right[3] && right[1] < left[3];
    }

    private boolean egmCreatedPendingOrderVisible() {
        return egmCreatedPendingCancelHit() != null;
    }

    private String egmPendingOrderFingerprint() {
        EgmPendingHit hit = egmCreatedPendingCancelHit();
        if (hit == null) {
            hit = topEgmPendingCancelHit();
        }
        if (hit == null) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        if (hit.direction != null) {
            text.append(hit.direction).append('|');
        }
        if (hit.side != null) {
            text.append(hit.side).append('|');
        }
        if (hit.price != null) {
            text.append(hit.price).append('|');
        }
        return text.toString();
    }

    // EGM pending cards place Modify beside Cancel. Match the created order, then tap that button's bounds center.
    private void openEgmPendingModify() {
        revealListForCurrentOrder();
        int[] point = waitForEgmPendingModifyPoint();
        getPageElement.logInfo("Tapping EGM Modify on the pending order card at " + point[0] + "," + point[1]);
        abs.tapAt(point[0], point[1]);
        if (isEditOrModifyOpen(8)) {
            return;
        }
        int[] retry = egmPendingModifyPoint();
        if (retry != null) {
            getPageElement.logInfo("Retrying EGM Modify on the pending order card at " + retry[0] + "," + retry[1]);
            abs.tapAt(retry[0], retry[1]);
        }
        if (!isEditOrModifyOpen(5)) {
            throw new TimeoutException("Edit or Modify page did not open after tapping the edit CTA");
        }
    }

    // The pending-card detail control is the unlabeled chevron on the Buy/Stop row, above Modify and Cancel.
    private void openEgmPendingDetails() {
        revealListForCurrentOrder();
        int[] point = waitForEgmPendingDetailPoint();
        getPageElement.logInfo("Tapping EGM detail chevron on the pending order card at "
                + point[0] + "," + point[1]);
        abs.tapAt(point[0], point[1]);
        if (waitForDetailsForm(8)) {
            return;
        }
        int[] retry = egmPendingDetailPoint();
        if (retry != null) {
            getPageElement.logInfo("Retrying EGM detail chevron on the pending order card at "
                    + retry[0] + "," + retry[1]);
            abs.tapAt(retry[0], retry[1]);
        }
        if (!waitForDetailsForm(5)) {
            throw new TimeoutException("Details page did not open after tapping the detail CTA");
        }
    }

    private int[] waitForEgmPendingDetailPoint() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> egmPendingDetailPoint());
        } catch (TimeoutException e) {
            logEgmPendingDetailMiss();
            throw new TimeoutException("EGM pending order detail chevron was not visible", e);
        }
    }

    private int[] egmPendingDetailPoint() {
        List<EgmUiNode> nodes = egmUiNodes(egmPageSource());
        EgmPendingHit card = egmPendingDetailCard(nodes);
        if (card == null) {
            return null;
        }
        int[] chevron = egmPendingDetailChevron(nodes, card.box);
        if (chevron == null) {
            return null;
        }
        return new int[]{
                (chevron[0] + chevron[2]) / 2,
                (chevron[1] + chevron[3]) / 2
        };
    }

    // After a pending-order edit the card shows editPrice. The original stopOrderPrice remains for an unedited card.
    private EgmPendingHit egmPendingDetailCard(List<EgmUiNode> nodes) {
        String edited = AppInstrumentDetailsPage.editPrice;
        if (edited != null && !edited.isBlank()) {
            EgmPendingHit editedCard = egmPendingDetailCard(nodes, edited);
            if (editedCard != null) {
                return editedCard;
            }
        }
        return egmPendingDetailCard(nodes, AppInstrumentDetailsPage.stopOrderPrice);
    }

    private EgmPendingHit egmPendingDetailCard(List<EgmUiNode> nodes, String expectedPrice) {
        EgmPendingHit card = egmCreatedPendingHit(egmPendingActionHits("Cancel", nodes, expectedPrice));
        if (card == null) {
            card = egmCreatedPendingHit(egmPendingActionHits("Modify", nodes, expectedPrice));
        }
        return card;
    }

    // One snapshot supplies the card and its header chevron. The outer ViewGroup is larger than the inner SVG.
    private int[] egmPendingDetailChevron(List<EgmUiNode> nodes, int[] button) {
        int bandTop = button[1] - px(120);
        int bandBottom = button[1];
        int minX = (int) (driver.manage().window().getSize().getWidth() * 0.75);
        int[] best = null;
        int bestArea = -1;
        boolean bestIsViewGroup = false;
        for (EgmUiNode node : nodes) {
            if (!node.isUnlabeled()) {
                continue;
            }
            int[] box = node.box;
            if (!boxOnScreen(box) || box[0] < minX) {
                continue;
            }
            int width = box[2] - box[0];
            int height = box[3] - box[1];
            if (width < 8 || width > 96 || height < 8 || height > 96) {
                continue;
            }
            int centerY = (box[1] + box[3]) / 2;
            if (centerY < bandTop || centerY > bandBottom) {
                continue;
            }
            int area = width * height;
            boolean viewGroup = node.className.endsWith("ViewGroup");
            if (best == null
                    || area > bestArea
                    || (area == bestArea && viewGroup && !bestIsViewGroup)) {
                best = box;
                bestArea = area;
                bestIsViewGroup = viewGroup;
            }
        }
        return best;
    }

    private void logEgmPendingDetailMiss() {
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String side = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        String edited = AppInstrumentDetailsPage.editPrice;
        getPageElement.logInfo("EGM pending detail chevron was not matched. expected="
                + direction + "|" + side + "|" + price
                + " edited=" + (edited == null ? "" : edited));
    }

    private int[] waitForEgmPendingModifyPoint() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> egmPendingModifyPoint());
        } catch (TimeoutException e) {
            logEgmPendingModifyMiss();
            throw new TimeoutException("EGM pending order Modify button was not visible", e);
        }
    }

    private int[] egmPendingModifyPoint() {
        EgmPendingHit hit = egmCreatedPendingModifyHit();
        if (hit == null) {
            return null;
        }
        return new int[]{
                (hit.box[0] + hit.box[2]) / 2,
                (hit.box[1] + hit.box[3]) / 2
        };
    }

    private void logEgmPendingModifyMiss() {
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String side = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        List<EgmPendingHit> hits = egmPendingModifyHits();
        StringBuilder detail = new StringBuilder();
        for (EgmPendingHit hit : hits) {
            if (!detail.isEmpty()) {
                detail.append("; ");
            }
            detail.append(hit.box[1]).append(',').append(hit.box[3])
                    .append(' ').append(hit.direction)
                    .append(' ').append(hit.side)
                    .append(' ').append(hit.price);
        }
        getPageElement.logInfo("EGM pending Modify was not matched. expected="
                + direction + "|" + side + "|" + price
                + " hits=" + hits.size()
                + " detail=[" + detail + "]");
    }

    private void tapEgmPendingCancel() {
        int[] point;
        try {
            point = new WebDriverWait(driver, Duration.ofSeconds(12))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        EgmPendingHit hit = egmCreatedPendingCancelHit();
                        if (hit == null) {
                            return null;
                        }
                        return new int[]{
                                (hit.box[0] + hit.box[2]) / 2,
                                (hit.box[1] + hit.box[3]) / 2
                        };
                    });
        } catch (TimeoutException e) {
            logEgmPendingCancelMiss();
            throw new TimeoutException("EGM pending order Cancel button was not visible", e);
        }
        getPageElement.logInfo("Tapping EGM Cancel on the pending order card at " + point[0] + "," + point[1]);
        abs.tapAt(point[0], point[1]);
    }

    private void logEgmPendingCancelMiss() {
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String side = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        List<EgmPendingHit> hits = egmPendingCancelHits();
        StringBuilder detail = new StringBuilder();
        for (EgmPendingHit hit : hits) {
            if (!detail.isEmpty()) {
                detail.append("; ");
            }
            detail.append(hit.box[1]).append(',').append(hit.box[3])
                    .append(' ').append(hit.direction)
                    .append(' ').append(hit.side)
                    .append(' ').append(hit.price);
        }
        getPageElement.logInfo("EGM pending Cancel was not matched. expected="
                + direction + "|" + side + "|" + price
                + " hits=" + hits.size()
                + " detail=[" + detail + "] raw=[" + egmRawCancelBoxes() + "]");
    }

    private String egmRawCancelBoxes() {
        StringBuilder boxes = new StringBuilder();
        for (EgmUiNode node : egmUiNodes(egmPageSource())) {
            if (!node.isCancel()) {
                continue;
            }
            if (!boxes.isEmpty()) {
                boxes.append("; ");
            }
            boxes.append(node.box[0]).append(',').append(node.box[1])
                    .append(',').append(node.box[2]).append(',').append(node.box[3]);
        }
        return boxes.toString();
    }

    private EgmPendingHit egmCreatedPendingCancelHit() {
        return egmCreatedPendingHit(egmPendingCancelHits());
    }

    private EgmPendingHit egmCreatedPendingModifyHit() {
        return egmCreatedPendingHit(egmPendingModifyHits());
    }

    private EgmPendingHit egmCreatedPendingHit(List<EgmPendingHit> hits) {
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String side = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        if (direction.isBlank() || side == null || price == null || price.isBlank()) {
            return null;
        }
        EgmPendingHit best = null;
        for (EgmPendingHit hit : hits) {
            if (!direction.equalsIgnoreCase(hit.direction)
                    || !side.equalsIgnoreCase(hit.side)
                    || hit.price == null) {
                continue;
            }
            best = preferEgmPendingHit(best, hit);
        }
        return best;
    }

    private EgmPendingHit topEgmPendingCancelHit() {
        EgmPendingHit best = null;
        for (EgmPendingHit hit : egmPendingCancelHits()) {
            if (best == null || hit.box[1] < best.box[1]) {
                best = hit;
            }
        }
        return best;
    }

    // Higher on the screen wins. On the same row, the wider node is the action button.
    private EgmPendingHit preferEgmPendingHit(EgmPendingHit best, EgmPendingHit candidate) {
        if (best == null || candidate.box[1] < best.box[1] - 12) {
            return candidate;
        }
        int candidateWidth = candidate.box[2] - candidate.box[0];
        int bestWidth = best.box[2] - best.box[0];
        if (Math.abs(candidate.box[1] - best.box[1]) <= 24 && candidateWidth > bestWidth) {
            return candidate;
        }
        return best;
    }

    private List<EgmPendingHit> egmPendingCancelHits() {
        return egmPendingActionHits("Cancel");
    }

    private List<EgmPendingHit> egmPendingModifyHits() {
        return egmPendingActionHits("Modify");
    }

    private List<EgmPendingHit> egmPendingActionHits(String action) {
        return egmPendingActionHits(action, egmUiNodes(egmPageSource()));
    }

    private List<EgmPendingHit> egmPendingActionHits(String action, List<EgmUiNode> nodes) {
        return egmPendingActionHits(action, nodes, AppInstrumentDetailsPage.stopOrderPrice);
    }

    private List<EgmPendingHit> egmPendingActionHits(String action, List<EgmUiNode> nodes,
                                                     String expectedPrice) {
        if (nodes == null || nodes.isEmpty()) {
            return List.of();
        }
        Dimension window = driver.manage().window().getSize();
        int minY = egmPendingListTop(nodes, window);
        int maxY = egmPendingListBottom(nodes, window);
        int maxWidth = (int) (window.getWidth() * 0.70);
        int maxLabelWidth = (int) (window.getWidth() * 0.45);
        List<EgmPendingHit> hits = new ArrayList<>();
        for (EgmUiNode button : nodes) {
            if (!button.hasLabel(action)) {
                continue;
            }
            int[] box = button.box;
            if (!boxOnScreen(box)) {
                continue;
            }
            int height = box[3] - box[1];
            int width = box[2] - box[0];
            if (box[1] < minY || box[3] > maxY) {
                continue;
            }
            // Observed EGM pending Modify and Cancel controls are about 569x121 px on a 480dpi screen.
            if (height < px(24) || height > px(140) || width < px(48) || width > maxWidth) {
                continue;
            }
            EgmPendingCard card = egmPendingCard(nodes, box[1], box[3], maxLabelWidth, expectedPrice);
            if (card.hasDirectionAndSide()) {
                hits.add(new EgmPendingHit(box, card.direction, card.side, card.price));
            }
        }
        return hits;
    }

    private EgmPendingCard egmPendingCard(List<EgmUiNode> nodes, int buttonTop, int buttonBottom,
                                          int maxLabelWidth, String expectedPrice) {
        // 120dp covers this card's Buy/Stop and target. 220dp also reaches the previous card's price.
        int bandTop = buttonTop - px(120);
        int bandBottom = buttonBottom + px(8);
        EgmPendingCard card = new EgmPendingCard();
        for (EgmUiNode label : nodes) {
            if (!label.className.endsWith("TextView")) {
                continue;
            }
            int[] box = label.box;
            if (!boxOnScreen(box)) {
                continue;
            }
            int centerY = (box[1] + box[3]) / 2;
            if (centerY < bandTop || centerY > bandBottom) {
                continue;
            }
            int height = box[3] - box[1];
            int width = box[2] - box[0];
            if (height < 8 || height > px(80) || width <= 0) {
                continue;
            }
            String text = label.label();
            boolean compact = width <= maxLabelWidth;
            if (compact && text.matches("(?i)(buy|sell)")) {
                card.direction = text.toUpperCase(Locale.ROOT);
            } else if (compact && text.matches("(?i)(stop|limit)")) {
                card.side = text.toUpperCase(Locale.ROOT);
            } else if (expectedPrice != null && !expectedPrice.isBlank()
                    && textHasPrice(text, expectedPrice)) {
                card.price = expectedPrice.trim();
            }
        }
        return card;
    }

    private int egmPendingListBottom(List<EgmUiNode> nodes, Dimension window) {
        int floor = (int) (window.getHeight() * 0.55);
        int best = Integer.MAX_VALUE;
        for (EgmUiNode ticket : nodes) {
            int[] box = ticket.box;
            if (!boxOnScreen(box) || box[1] < floor) {
                continue;
            }
            if (box[2] - box[0] <= window.getWidth() * 0.15 || !egmQuoteAction(ticket)) {
                continue;
            }
            best = Math.min(best, box[1]);
        }
        return best == Integer.MAX_VALUE ? window.getHeight() : best;
    }

    // The ticket group content-desc is "SELL, 9.7104". The inner SELL word is too narrow to use alone.
    private boolean egmQuoteAction(EgmUiNode node) {
        String text = node.text == null ? "" : node.text.trim();
        if (node.className.endsWith("TextView") && text.matches("(?i)sell|buy")) {
            return true;
        }
        String desc = node.contentDesc == null ? "" : node.contentDesc.trim();
        return desc.matches("(?i)(sell|buy)\\b.*");
    }

    private int egmPendingListTop(List<EgmUiNode> nodes, Dimension window) {
        Integer pendingBottom = egmTabBottom(nodes, "Pending Orders", window);
        if (pendingBottom != null) {
            return pendingBottom;
        }
        Integer positionsBottom = egmTabBottom(nodes, "Positions", window);
        return positionsBottom != null ? positionsBottom : listAreaTopY();
    }

    private Integer egmTabBottom(List<EgmUiNode> nodes, String tabName, Dimension window) {
        int maxY = (int) (window.getHeight() * 0.55);
        int maxWidth = (int) (window.getWidth() * 0.70);
        Integer bestBottom = null;
        for (EgmUiNode tab : nodes) {
            if (!tabName.equals(tab.text) && !tabName.equals(tab.contentDesc)) {
                continue;
            }
            int[] box = tab.box;
            if (!boxOnScreen(box) || box[3] > maxY) {
                continue;
            }
            int height = box[3] - box[1];
            int width = box[2] - box[0];
            if (height < 8 || height > px(80) || width <= 0 || width > maxWidth) {
                continue;
            }
            if (bestBottom == null || box[3] < bestBottom) {
                bestBottom = box[3];
            }
        }
        return bestBottom;
    }

    private String egmPageSource() {
        try {
            String source = driver.getPageSource();
            return source == null ? "" : source;
        } catch (RuntimeException e) {
            return "";
        }
    }

    private List<EgmUiNode> egmUiNodes(String source) {
        if (source == null || source.isBlank()) {
            return List.of();
        }
        List<EgmUiNode> nodes = new ArrayList<>();
        Matcher tags = Pattern.compile("<([\\w.]+)(\\s[^>]*)>").matcher(source);
        while (tags.find()) {
            String attrs = tags.group(2);
            int[] box = parseBounds(xmlAttr(attrs, "bounds"));
            if (box == null) {
                continue;
            }
            String className = xmlAttr(attrs, "class");
            if (className.isBlank()) {
                className = tags.group(1);
            }
            nodes.add(new EgmUiNode(
                    className,
                    xmlText(xmlAttr(attrs, "text")),
                    xmlText(firstXmlDesc(attrs)),
                    box
            ));
        }
        return nodes;
    }

    private String firstXmlDesc(String attrs) {
        String desc = xmlAttr(attrs, "content-desc");
        if (!desc.isBlank()) {
            return desc;
        }
        return xmlAttr(attrs, "contentDescription");
    }

    private String xmlAttr(String attrs, String name) {
        Matcher matcher = Pattern.compile("(?:^|\\s)" + Pattern.quote(name) + "=\"([^\"]*)\"")
                .matcher(attrs);
        return matcher.find() ? matcher.group(1) : "";
    }

    private String xmlText(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim();
    }

    public void selectList(String listName){
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        tapListTab(listName);
    }

    // EBL_MT5 pending-order rows show BUY/SELL, volume, and time on the left.
    // The order type is a separate TextView, "Limit" or "Stop", directly above the target price.
    public boolean pendingOrderTypeDisplayed(String orderType) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        if (orderType == null || orderType.isBlank()) {
            return false;
        }
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        if (direction.isBlank() || price == null || price.isBlank()) {
            getPageElement.logInfo("Pending order type check is missing direction or target price");
            return false;
        }
        waitUntilOverlayGone();
        tapListTab("Pending Orders");
        waitForPendingListRow();
        String expectedType = orderType.trim();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> pendingOrderTypeRow(expectedType, direction, price.trim()) != null);
            getPageElement.logInfo("Pending order type " + expectedType
                    + " is displayed for " + direction + " at " + price);
            return true;
        } catch (TimeoutException e) {
            getPageElement.logInfo("Pending order type " + expectedType
                    + " was not displayed for " + direction + " at " + price);
            return false;
        }
    }

    public void cancelMatchedPendingOrder(String orderType) {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Pending order cancel is implemented for Android only");
        }
        String direction = selectedDirection == null ? "" : selectedDirection.trim();
        String price = AppInstrumentDetailsPage.stopOrderPrice;
        if (orderType == null || orderType.isBlank() || direction.isBlank()
                || price == null || price.isBlank()) {
            throw new TimeoutException("Matched pending order identity was missing");
        }
        int[] row = pendingOrderTypeRow(orderType.trim(), direction, price.trim());
        if (row == null) {
            throw new TimeoutException("Matched pending order row was not available to cancel");
        }
        Point close = ctaFromRightmostIcons("close", compactIconsOnRow(row[1], row[1] + row[3]));
        if (close == null) {
            throw new TimeoutException("Close control was not shown on the matched pending order row");
        }
        getPageElement.logInfo("Tapping close on pending order type row at "
                + close.getX() + "," + close.getY());
        abs.tapAt(close.getX(), close.getY());
        confirmCancelPendingOrderDialogue();
    }

    // EBL rows label the type as Limit or Stop. EIEHK pending rows show direction and price only.
    private int[] createdPendingOrderRow(String displayedType, String direction, String price) {
        int[] typed = pendingOrderTypeRow(displayedType, direction, price);
        return typed != null ? typed : pendingOrderRowByDirectionAndPrice(direction, price);
    }

    private int[] pendingOrderRowByDirectionAndPrice(String direction, String price) {
        int minY = pendingOrdersListTop();
        int maxY = orderTicketTop();
        Dimension window = driver.manage().window().getSize();
        int bestTop = Integer.MAX_VALUE;
        int bandTop = 0;
        int bandBottom = 0;
        for (WebElement element : safeFindElements(By.xpath("//*[@text or @content-desc]"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null || box[1] < minY - 4 || box[3] > maxY) {
                    continue;
                }
                int height = box[3] - box[1];
                if (height < 8 || height > px(80)) {
                    continue;
                }
                String text = visibleLabel(element);
                if (!textHasPrice(text, price)) {
                    continue;
                }
                int top = Math.max(minY, box[1] - px(36));
                int bottom = Math.min(maxY, box[3] + px(36));
                if (!bandHasDirection(top, bottom, direction)) {
                    continue;
                }
                if (box[1] < bestTop) {
                    bestTop = box[1];
                    bandTop = top;
                    bandBottom = bottom;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        if (bestTop == Integer.MAX_VALUE) {
            return null;
        }
        return new int[]{0, bandTop, window.getWidth(), Math.max(1, bandBottom - bandTop)};
    }

    private boolean bandHasDirection(int bandTop, int bandBottom, String direction) {
        for (WebElement element : safeFindElements(By.xpath("//*[@text or @content-desc]"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null) {
                    continue;
                }
                int centerY = (box[1] + box[3]) / 2;
                if (centerY < bandTop || centerY > bandBottom) {
                    continue;
                }
                int height = box[3] - box[1];
                if (height < 8 || height > px(80)) {
                    continue;
                }
                String text = visibleLabel(element);
                if (containsToken(text, direction)) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean textHasPrice(String displayed, String expected) {
        if (samePrice(displayed, expected)) {
            return true;
        }
        if (displayed == null || expected == null) {
            return false;
        }
        Matcher matcher = Pattern.compile("\\d+(?:[.,]\\d+)?").matcher(displayed);
        while (matcher.find()) {
            if (samePrice(matcher.group(), expected)) {
                return true;
            }
        }
        return false;
    }

    private String visibleLabel(WebElement element) {
        String text = elementAttribute(element, "text");
        if (text != null && !text.isBlank()) {
            return text.trim();
        }
        String contentDesc = elementAttribute(element, "content-desc");
        return contentDesc == null ? "" : contentDesc.trim();
    }

    private int[] pendingOrderTypeRow(String orderType, String direction, String price) {
        int minY = pendingOrdersListTop();
        int maxY = orderTicketTop();
        Dimension window = driver.manage().window().getSize();
        for (WebElement label : safeFindElements(By.className("android.widget.TextView"))) {
            try {
                if (!label.isDisplayed()) {
                    continue;
                }
                String text = label.getText();
                if (text == null || !text.trim().equalsIgnoreCase(orderType)) {
                    continue;
                }
                Point location = label.getLocation();
                Dimension size = label.getSize();
                if (size.getHeight() < 8 || size.getHeight() > 80 || size.getWidth() <= 0) {
                    continue;
                }
                int top = location.getY();
                int bottom = top + size.getHeight();
                if (top < minY - 4 || bottom > maxY) {
                    continue;
                }
                int bandTop = Math.max(0, top - 16);
                int bandBottom = Math.min(maxY, bottom + size.getHeight() + 8);
                if (!pendingRowHasDirectionAndPrice(bandTop, bandBottom, direction, price)) {
                    continue;
                }
                return new int[]{0, bandTop, window.getWidth(), Math.max(1, bandBottom - bandTop)};
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private boolean pendingRowHasDirectionAndPrice(int bandTop, int bandBottom, String direction, String price) {
        boolean directionMatched = false;
        boolean priceMatched = false;
        for (WebElement label : safeFindElements(By.className("android.widget.TextView"))) {
            try {
                if (!label.isDisplayed()) {
                    continue;
                }
                Point location = label.getLocation();
                int centerY = location.getY() + label.getSize().getHeight() / 2;
                if (centerY < bandTop || centerY > bandBottom) {
                    continue;
                }
                String text = label.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                String value = text.trim();
                if (value.equalsIgnoreCase(direction)) {
                    directionMatched = true;
                }
                if (samePrice(value, price)) {
                    priceMatched = true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return directionMatched && priceMatched;
    }

    private boolean samePrice(String displayed, String expected) {
        String left = displayed.replace(",", "").trim();
        String right = expected.replace(",", "").trim();
        if (!left.matches("\\d+(\\.\\d+)?") || !right.matches("\\d+(\\.\\d+)?")) {
            return false;
        }
        return new BigDecimal(left).compareTo(new BigDecimal(right)) == 0;
    }

    private int pendingOrdersListTop() {
        Integer pendingBottom = compactTabBottomY("Pending Orders");
        return pendingBottom != null ? pendingBottom : listAreaTopY();
    }

    private int orderTicketTop() {
        Dimension window = driver.manage().window().getSize();
        int best = window.getHeight();
        for (WebElement ticket : safeFindElements(By.xpath("//*[@text='SELL' or @content-desc='SELL']"))) {
            try {
                Point location = ticket.getLocation();
                Dimension size = ticket.getSize();
                if (size.getWidth() > window.getWidth() * 0.2
                        && location.getY() > window.getHeight() * 0.6) {
                    best = Math.min(best, location.getY());
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private static final class PositionLabel {
        private final String text;
        private final String contentDesc;
        private final int left;
        private final int top;
        private final int right;
        private final int bottom;

        private PositionLabel(String text, String contentDesc, int left, int top, int right, int bottom) {
            this.text = text;
            this.contentDesc = contentDesc;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        private int centerY() {
            return (top + bottom) / 2;
        }
    }

    private static final class PositionMatch {
        private final PositionLabel direction;
        private final int top;

        private PositionMatch(PositionLabel direction, int top) {
            this.direction = direction;
            this.top = top;
        }
    }

    private static final class EgmPendingCard {
        private String direction;
        private String side;
        private String price;

        private boolean hasDirectionAndSide() {
            return direction != null && side != null;
        }
    }

    private static final class EgmPendingHit {
        private final int[] box;
        private final String direction;
        private final String side;
        private final String price;

        private EgmPendingHit(int[] box, String direction, String side, String price) {
            this.box = box;
            this.direction = direction;
            this.side = side;
            this.price = price;
        }
    }

    private static final class EgmUiNode {
        private final String className;
        private final String text;
        private final String contentDesc;
        private final int[] box;

        private EgmUiNode(String className, String text, String contentDesc, int[] box) {
            this.className = className;
            this.text = text;
            this.contentDesc = contentDesc;
            this.box = box;
        }

        private boolean isCancel() {
            return hasLabel("Cancel");
        }

        private boolean hasLabel(String action) {
            return action.equals(text) || action.equals(contentDesc);
        }

        private boolean isUnlabeled() {
            return (text == null || text.isBlank()) && (contentDesc == null || contentDesc.isBlank());
        }

        private String label() {
            if (text != null && !text.isBlank()) {
                return text;
            }
            return contentDesc == null ? "" : contentDesc;
        }
    }


}
