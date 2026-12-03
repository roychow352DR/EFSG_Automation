package AbstractComponent;

import PageObject.NativeApp.AppMarketsPage;
import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.ios.IOSDriver;
import org.apache.commons.lang3.RandomStringUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.function.Supplier;
import utils.BaseTest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MobileAbstractComponents {
    static AppiumDriver driver;
    private static final Duration EXPLICIT_WAIT = Duration.ofSeconds(30);

    public MobileAbstractComponents(AppiumDriver driver) {
        this.driver = driver;
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public void swipeAction(WebElement ele, String direction, int swipeCount) throws InterruptedException {
        int canSwipe = 1;

        do {
            if (driver instanceof IOSDriver) {
                // iOS swipe implementation
                Map<String, Object> params = new HashMap<>();
                params.put("direction", direction.toLowerCase());
                params.put("element", ((RemoteWebElement) ele).getId());

                // iOS specific parameters
                Map<String, Object> options = new HashMap<>();
                options.put("duration", 0.5); // Duration in seconds
                options.put("velocity", 1000); // Velocity in points per second
                params.put("options", options);

                ((JavascriptExecutor) driver).executeScript("mobile: swipe", params);
            } else {
                // Android swipe implementation
                ((JavascriptExecutor) driver).executeScript("mobile: swipeGesture", ImmutableMap.of(
                        "elementId", ((RemoteWebElement) ele).getId(),
                        "direction", direction,
                        "percent", 0.75
                ));
            }

            canSwipe++;
            Thread.sleep(500); // Small delay between swipes
        } while (canSwipe < swipeCount);
    }

    /**
     * Alternative swipe method using W3C actions for iOS
     */
    public void swipeActionIOS(WebElement ele, String direction, int swipeCount) throws InterruptedException {
        int canSwipe = 0;

        do {
            // Get element location and size
            Point location = ele.getLocation();
            Dimension size = ele.getSize();

            // Calculate start and end points based on direction
            int startX, startY, endX, endY;

            switch (direction.toLowerCase()) {
                case "up":
                    startX = location.getX() + size.getWidth() / 2;
                    startY = location.getY() + size.getHeight() * 3 / 4;
                    endX = startX;
                    endY = location.getY() + size.getHeight() / 4;
                    break;
                case "down":
                    startX = location.getX() + size.getWidth() / 2;
                    startY = location.getY() + size.getHeight() / 4;
                    endX = startX;
                    endY = location.getY() + size.getHeight() * 3 / 4;
                    break;
                case "left":
                    startX = location.getX() + size.getWidth() * 3 / 4;
                    startY = location.getY() + size.getHeight() / 2;
                    endX = location.getX() + size.getWidth() / 4;
                    endY = startY;
                    break;
                case "right":
                    startX = location.getX() + size.getWidth() / 4;
                    startY = location.getY() + size.getHeight() / 2;
                    endX = location.getX() + size.getWidth() * 3 / 4;
                    endY = startY;
                    break;
                default:
                    throw new IllegalArgumentException("Invalid direction: " + direction);
            }

            // Create and perform the swipe action
            Actions actions = new Actions(driver);
            actions.moveToElement(ele, startX - location.getX(), startY - location.getY())
                    .clickAndHold()
                    .moveByOffset(endX - startX, endY - startY)
                    .release()
                    .perform();

            canSwipe++;
            Thread.sleep(500); // Small delay between swipes
        } while (canSwipe < swipeCount);
    }

    public void waitUntilElementFind(WebElement ele) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(1000));
        w.until(ExpectedConditions.visibilityOf(ele));
    }

    public void waitUtilAllElementFind(List<WebElement> ele) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(100));

        for (int attempt = 1; attempt <= 5; attempt++) {
            try {
                w.until(ExpectedConditions.invisibilityOfAllElements(ele));
                return;
            } catch (StaleElementReferenceException e) {
                System.out.println("Attempt " + attempt + ": stale element, retrying...");
            }
        }

        throw new StaleElementReferenceException("Element remained stale after 3 attempts: " + ele);

    }

    public WebElement waitUntilElementClickable(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(500));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void waitUntilElementClickable(WebElement ele) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(1000));

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(ele));
                return;
            } catch (StaleElementReferenceException e) {
                System.out.println("Attempt " + attempt + ": stale element, retrying...");
            }
        }

        throw new StaleElementReferenceException("Element remained stale after 3 attempts: " + ele);
    }

    public void waitUntilElementVisible(WebElement ele) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        for (int attempt = 1; attempt <= 10; attempt++) {
            try {
                WebElement element = wait.until(ExpectedConditions.visibilityOf(ele));
                element.click();
                return;
            } catch (StaleElementReferenceException e) {
                System.out.println("Attempt " + attempt + ": stale element, retrying...");
            }
        }

        throw new StaleElementReferenceException("Element remained stale after 10 attempts: " + ele);
    }

    public WebElement waitUntilElementVisible(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));
        wait.ignoring(StaleElementReferenceException.class);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Verifies if the deeplink navigation was successful
     *
     * @return
     */
    public boolean verifyDeeplinkNavigation(AppiumDriver driver, WebElement ele) {

        try {
            WebDriverWait wait = new WebDriverWait(driver, EXPLICIT_WAIT);

            // Wait until the target element is visible
            boolean elementDisplayed = wait.until(new ExpectedCondition<Boolean>() {
                public Boolean apply(WebDriver d) {
                    try {
                        // Replace the XPath with your actual locator or use `ele.isDisplayed()` if passing the element is correct
                        return d.findElement(By.xpath("(//XCUIElementTypeOther[@name='Login'])[6]")).isDisplayed();
                    } catch (NoSuchElementException e) {
                        return false;
                    }
                }
            });

            if (elementDisplayed) {
                System.out.println("Successfully navigated to the deeplink page");
                return true;
            }
        } catch (TimeoutException e) {
            System.err.println("Warning: Could not verify deeplink navigation (timeout)");
        } catch (Exception e) {
            System.err.println("Warning: Could not verify deeplink navigation - " + e.getMessage());
        }
        return false;
    }

    public void swipeUp(AppiumDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int startX = size.getWidth() / 2;
        int startY = (int) (size.getHeight() * 0.80);
        int endY = (int) (size.getHeight() * 0.20);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(new Pause(finger, Duration.ofMillis(150)));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(600),
                PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }

    public void swipeUpUntilEnd(AppiumDriver driver) {
        final int MAX_SWIPES = 2; // safety limit

        String previousPageSource = "";
        int swipes = 0;

        while (swipes < MAX_SWIPES) {
            String currentPageSource = driver.getPageSource();

            // If page source didn't change, we've probably reached the end
            if (currentPageSource.equals(previousPageSource)) {
                break;
            }

            previousPageSource = currentPageSource;
            swipeUp(driver);
            swipes++;
        }
    }

    public void swipeUntilElementVisible(AppiumDriver driver, WebElement element, int maxSwipes) {
        for (int i = 0; i < maxSwipes; i++) {
            try {
                if (element.isDisplayed() && element.isEnabled()) {
                    return;
                }
            } catch (Exception e) {
                // element not yet present / stale etc.
            }
            swipeUp(driver);
        }
        throw new RuntimeException("Element not visible after " + maxSwipes + " swipes");
    }

    public HashMap<String, String> userInfo() {
        int randomPhoneNo = (int) (Math.random() * 10000001);
        int randomEmailSeed = (int) (Math.random() * 10001);
        HashMap<String, String> userInfo = new HashMap<>();
        userInfo.put("username", randomString(10));
        userInfo.put("password", "Test1234@");
        userInfo.put("phone", Integer.toString(randomPhoneNo));
        userInfo.put("email", "qaautoapp" + "_" + BaseTest.productEntity + "_" + randomEmailSeed + "@yopmail.com");
        return userInfo;
    }

    public String randomString(int length) {
        char letter = RandomStringUtils.randomAlphabetic(1).charAt(0);
        char digit = RandomStringUtils.randomNumeric(1).charAt(0);
        String combinedString = "" + letter + digit + RandomStringUtils.randomAlphanumeric(length - 2);

        List<Character> characters = new ArrayList<>();
        for (char c : combinedString.toCharArray()) {
            characters.add(c);
        }

        Collections.shuffle(characters);

        StringBuilder shuffledString = new StringBuilder();
        for (char c : characters) {
            shuffledString.append(c);
        }

        return shuffledString.toString();
    }

    private static AndroidKey mapCharToAndroidKey(char c) {
        return switch (c) {
            case 'a', 'A' -> AndroidKey.A;
            case 'u', 'U' -> AndroidKey.U;
            case 't', 'T' -> AndroidKey.T;
            case 'o', 'O' -> AndroidKey.O;
            case 'l', 'L' -> AndroidKey.L;
            case '0' -> AndroidKey.DIGIT_0;
            case '1' -> AndroidKey.DIGIT_1;
            case '2' -> AndroidKey.DIGIT_2;
            case '3' -> AndroidKey.DIGIT_3;
            case '4' -> AndroidKey.DIGIT_4;
            case '5' -> AndroidKey.DIGIT_5;
            case '6' -> AndroidKey.DIGIT_6;
            case '7' -> AndroidKey.DIGIT_7;
            case '8' -> AndroidKey.DIGIT_8;
            case '9' -> AndroidKey.DIGIT_9;
            case '.' -> AndroidKey.PERIOD;
            default -> throw new IllegalArgumentException("Unsupported character for typing: " + c);
        };
    }

    public void typeWithAndroidKeys(AndroidDriver driver, WebElement element, String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        StaleElementReferenceException lastStale = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                tapElement(element);
                sleep(250);
                try {
                    element.clear();
                } catch (RuntimeException ignored) {
                }
                for (int i = 0; i < text.length(); i++) {
                    driver.pressKey(new KeyEvent(mapCharToAndroidKey(text.charAt(i))));
                    if (i == 0) {
                        // First pressKey is often swallowed while the RN field is still focusing.
                        sleep(80);
                    }
                }
                String typed = readableFieldText(element);
                if (firstCharacterDropped(text, typed) && attempt < 3) {
                    System.out.println("First character dropped when typing '" + text + "', field='" + typed + "'");
                    continue;
                }
                driver.pressKey(new KeyEvent(AndroidKey.ENTER));
                return;
            } catch (StaleElementReferenceException e) {
                lastStale = e;
            }
        }
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
        if (lastStale != null) {
            throw lastStale;
        }
    }

    private String readableFieldText(WebElement element) {
        try {
            String text = element.getText();
            if (text != null && !text.isBlank() && !"null".equalsIgnoreCase(text)) {
                return text.trim();
            }
        } catch (RuntimeException ignored) {
        }
        try {
            String attr = element.getAttribute("text");
            if (attr != null && !attr.isBlank() && !"null".equalsIgnoreCase(attr)) {
                return attr.trim();
            }
        } catch (RuntimeException ignored) {
        }
        return "";
    }

    private boolean firstCharacterDropped(String expected, String actual) {
        String exp = digitsOf(expected);
        String act = digitsOf(actual);
        if (exp.isEmpty()) {
            return false;
        }
        if (act.isEmpty()) {
            return true;
        }
        if (act.equals(exp)) {
            return false;
        }
        return exp.length() > 1 && act.equals(exp.substring(1));
    }

    private String digitsOf(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", "").replaceAll("[^0-9.]", "");
    }

    public void tapEmptySpace(AppiumDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        int y = (int) (size.getHeight() * 0.8);
        tapAt(x, y);
    }

    public void tapElement(WebElement element) {
        Point point = centerIfShown(element);
        if (point != null) {
            tapAt(point.getX(), point.getY());
            return;
        }
        Point location = element.getLocation();
        Dimension size = element.getSize();
        tapAt(location.getX() + Math.max(1, size.getWidth() / 2),
                location.getY() + Math.max(1, size.getHeight() / 2));
    }

    public void tapVisible(By locator) {
        tapVisible(locator, 15);
    }

    public void tapVisible(By locator, int seconds) {
        Point point = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> centerPointIfVisible(d, locator));
        tapAt(point.getX(), point.getY());
    }

    public void tapBottomMost(By locator, int seconds) {
        Point point = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> bottomCenterIfVisible(d, locator));
        tapAt(point.getX(), point.getY());
    }

    public void tapVisibleRight(By locator, int seconds) {
        Point point = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> rightCenterIfVisible(d, locator));
        tapAt(point.getX(), point.getY());
    }

    public void tapOnSameRowRight(By locator, int seconds) {
        Point point = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> centerPointIfVisible(d, locator));
        Dimension window = driver.manage().window().getSize();
        tapAt((int) (window.getWidth() * 0.87), point.getY());
    }

    private Point centerPointIfVisible(WebDriver d, By locator) {
        try {
            for (WebElement element : d.findElements(locator)) {
                Point point = centerIfShown(element);
                if (point != null) {
                    return point;
                }
            }
            return null;
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private Point rightCenterIfVisible(WebDriver d, By locator) {
        try {
            for (WebElement element : d.findElements(locator)) {
                Point center = centerIfShown(element);
                if (center == null) {
                    continue;
                }
                Dimension size = element.getSize();
                int shift = size.getWidth() > 0 ? Math.max(size.getWidth() / 2 + 16, 24) : 40;
                return new Point(center.getX() + shift, center.getY());
            }
            return null;
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private Point bottomCenterIfVisible(WebDriver d, By locator) {
        try {
            Point best = null;
            int maxY = Integer.MIN_VALUE;
            for (WebElement element : d.findElements(locator)) {
                Point point = centerIfShown(element);
                if (point == null) {
                    continue;
                }
                if (point.getY() >= maxY) {
                    maxY = point.getY();
                    best = point;
                }
            }
            return best;
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private Point centerIfShown(WebElement element) {
        try {
            // RN getLocation() is often 0,0 even when UiAutomator bounds are correct.
            // Parsed bounds that miss the app window must not fall through to that location.
            int[] bounds = elementBounds(element);
            if (bounds != null) {
                return pointInsideAppWindow(bounds);
            }
            if (!element.isDisplayed()) {
                return null;
            }
            Point location = element.getLocation();
            Dimension size = element.getSize();
            if (size.getWidth() <= 0 || size.getHeight() <= 0) {
                return null;
            }
            return pointInsideAppWindow(new int[] {
                    location.getX(),
                    location.getY(),
                    location.getX() + size.getWidth(),
                    location.getY() + size.getHeight()
            });
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    // left, top, right, bottom. Null when the node has no usable bounds.
    private int[] elementBounds(WebElement element) {
        String bounds = null;
        try {
            bounds = element.getAttribute("bounds");
        } catch (RuntimeException ignored) {
        }
        if (bounds == null || bounds.isBlank() || "null".equalsIgnoreCase(bounds)) {
            return null;
        }
        Matcher matcher = Pattern.compile("\\[(\\d+),(\\d+)]\\[(\\d+),(\\d+)]").matcher(bounds);
        if (!matcher.find()) {
            return null;
        }
        int left = Integer.parseInt(matcher.group(1));
        int top = Integer.parseInt(matcher.group(2));
        int right = Integer.parseInt(matcher.group(3));
        int bottom = Integer.parseInt(matcher.group(4));
        if (right <= left || bottom <= top) {
            return null;
        }
        return new int[] {left, top, right, bottom};
    }

    // UiAutomator bounds can extend through the system navigation bar. A center in that
    // bar switches to the previous app. Use the part of the element that is still inside
    // the app window, and skip a node that lies entirely outside it.
    private Point pointInsideAppWindow(int[] bounds) {
        if (bounds == null) {
            return null;
        }
        Dimension window;
        try {
            window = driver.manage().window().getSize();
        } catch (RuntimeException e) {
            return null;
        }
        int left = Math.max(bounds[0], 0);
        int top = Math.max(bounds[1], 0);
        int right = Math.min(bounds[2], window.getWidth());
        int bottom = Math.min(bounds[3], window.getHeight());
        if (right - left < 1 || bottom - top < 1) {
            return null;
        }
        int x = Math.min(Math.max((bounds[0] + bounds[2]) / 2, left), right - 1);
        int y = Math.min(Math.max((bounds[1] + bounds[3]) / 2, top), bottom - 1);
        return new Point(x, y);
    }

    private Point clampToAppWindow(int x, int y) {
        try {
            Dimension window = driver.manage().window().getSize();
            int maxX = Math.max(0, window.getWidth() - 1);
            int maxY = Math.max(0, window.getHeight() - 1);
            int clampedX = Math.min(Math.max(x, 0), maxX);
            int clampedY = Math.min(Math.max(y, 0), maxY);
            if (clampedX != x || clampedY != y) {
                System.out.println("Moved tap from " + x + "," + y + " into the app window at "
                        + clampedX + "," + clampedY);
            }
            return new Point(clampedX, clampedY);
        } catch (RuntimeException e) {
            return new Point(Math.max(0, x), Math.max(0, y));
        }
    }

    public void tapAt(int x, int y) {
        Point point = clampToAppWindow(x, y);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(
                Duration.ZERO,
                PointerInput.Origin.viewport(),
                point.getX(),
                point.getY()
        ));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(new Pause(finger, Duration.ofMillis(80)));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    public void dismissAndroidKeyboardSafely() {
        if (!(driver instanceof AndroidDriver androidDriver)) {
            return;
        }
        try {
            if (!androidDriver.isKeyboardShown()) {
                return;
            }
        } catch (Exception e) {
            return;
        }
        try {
            androidDriver.executeScript("mobile: hideKeyboard");
        } catch (Exception ignored) {
        }
    }

    public void bringAppToForeground() {
        if (!(driver instanceof AndroidDriver androidDriver)) {
            return;
        }
        try {
            String pkg = androidDriver.getCurrentPackage();
            if (pkg == null || pkg.isBlank()) {
                return;
            }
            String lower = pkg.toLowerCase(Locale.ROOT);
            if (!lower.contains("launcher") && !lower.contains("systemui")) {
                return;
            }
            String appPackage = androidDriver.getCapabilities().getCapability("appPackage") instanceof String value
                    ? value : androidDriver.getCapabilities().getCapability("appium:appPackage") instanceof String appiumValue
                    ? appiumValue : null;
            if (appPackage != null && !appPackage.isBlank()) {
                androidDriver.activateApp(appPackage);
            }
        } catch (Exception ignored) {
        }
    }

    public void swipe(AppiumDriver driver, Direction direction, int durationMs) {
        Dimension size = driver.manage().window().getSize();

        int startX, startY, endX, endY;

        switch (direction) {
            case UP:
                // swipe from bottom to top
                startX = size.getWidth() / 2;
                startY = (int) (size.getHeight() * 0.8);
                endX = startX;
                endY = (int) (size.getHeight() * 0.2);
                break;

            case DOWN:
                // swipe from top to bottom
                startX = size.getWidth() / 2;
                startY = (int) (size.getHeight() * 0.2);
                endX = startX;
                endY = (int) (size.getHeight() * 0.8);
                break;

            case LEFT:
                // swipe from right to left
                startY = size.getHeight() / 2;
                startX = (int) (size.getWidth() * 0.8);
                endX = (int) (size.getWidth() * 0.2);
                endY = startY;
                break;

            case RIGHT:
                // swipe from left to right
                startY = size.getHeight() / 2;
                startX = (int) (size.getWidth() * 0.2);
                endX = (int) (size.getWidth() * 0.8);
                endY = startY;
                break;

            default:
                throw new IllegalArgumentException("Unsupported direction: " + direction);
        }

        performSwipe(driver, startX, startY, endX, endY, durationMs);
    }

    private static void performSwipe(AppiumDriver driver,
                                     int startX, int startY,
                                     int endX, int endY,
                                     int durationMs) {

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        // Move finger to the start position
        swipe.addAction(finger.createPointerMove(
                Duration.ZERO,
                PointerInput.Origin.viewport(),
                startX,
                startY
        ));

        // Finger down
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

        // Move to end position over the given duration
        swipe.addAction(finger.createPointerMove(
                Duration.ofMillis(durationMs),
                PointerInput.Origin.viewport(),
                endX,
                endY
        ));

        // Finger up
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }

    public String normalizePriceToDecimals(String priceStr, String symbolDecimal) {
        String pattern = "%." + symbolDecimal + "f";
        if (priceStr == null) {
            return null;
        }
        if (getDecimalPlaces(priceStr) != Integer.parseInt(symbolDecimal)) {
            double value = Double.parseDouble(priceStr);
            return String.format(pattern, value);
        }

        return priceStr;
    }

    public int getDecimalPlaces(String numberStr) {
        if (numberStr == null) {
            return 0;
        }

        numberStr = numberStr.trim();

        int dotIndex = numberStr.indexOf('.');
        if (dotIndex < 0) {
            return 0;
        }

        String fractionalPart = numberStr.substring(dotIndex + 1);

        return fractionalPart.length();
    }

    public String getLabelValue(String label) {
        List<WebElement> text = driver.findElements(By.className("android.widget.TextView"));
        for (int i = 0; i < text.size(); i++) {
            if (text.get(i).getText().equalsIgnoreCase(label)) {
                return text.get(i + 1).getText().split(" ")[1].replace(",", "");
            }
        }
        return null;
    }

    public String getQuoteCurrency(String symbol) {
        if (symbol == null || symbol.length() < 3) {
            throw new IllegalArgumentException("Invalid symbol: " + symbol);
        }
        return symbol.substring(symbol.length() - 3);
    }

    public String getDialogueValue(String label) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);

        try {
            return wait.until(d -> {
                List<WebElement> elements = d.findElements(By.className("android.widget.TextView"));
                List<String> texts = new ArrayList<>();

                for (WebElement element : elements) {
                    texts.add(element.getText());
                }

                for (int i = 0; i < texts.size() - 1; i++) {
                    String currentLabel = texts.get(i);

                    if (currentLabel != null && currentLabel.equalsIgnoreCase("Status")) {
                        i+=1;
                    }

                    if (currentLabel != null && currentLabel.equalsIgnoreCase(label)) {
                        return normalizeDialogueValue(label, texts.get(i + 1));
                    }
                }

                return null;
            });
        } catch (TimeoutException e) {
            return null;
        }
    }

    public String normalizeDialogueValue(String label, String rawValue) {
        if (rawValue == null) {
            return null;
        }

        rawValue = rawValue.trim();

        if (label.equalsIgnoreCase("Volume")) {
            return rawValue.replace("Lots", "").trim();
        }

        if (isMarginLabel(label)) {
            return stripCurrencyAndComma(rawValue);
        }

        if (label.equalsIgnoreCase("Contract Value")) {
            String currency = getQuoteCurrency(AppMarketsPage.tradeSymbol);
            String[] parts = rawValue.split(currency);
            return parts.length > 1 ? parts[1].trim().replace(",", "") : rawValue.replace(",", "");
        }

        if (label.equalsIgnoreCase("Floating P/L")) {
            String token = rawValue.split(" ")[0].trim();
            return token.startsWith("+") ? token.substring(1) : token;
        }

        return rawValue;
    }

    private boolean isMarginLabel(String label) {
        return label.equalsIgnoreCase("Initial Margin")
                || label.equalsIgnoreCase("Estimated Margin")
                || label.equalsIgnoreCase("Est. Margin");
    }

    private String stripCurrencyAndComma(String rawValue) {
        String text = rawValue.replace('\u00A0', ' ').trim();
        String[] parts = text.split("\\s+");
        String amount = parts.length > 1 ? parts[parts.length - 1] : parts[0];
        amount = amount.replace(",", "");
        return amount.replaceFirst("(?i)^[A-Z]{3}", "");
    }

    public boolean dateValidator(String input) {
        DateTimeFormatter FORMATTER =
                DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
                        .withResolverStyle(ResolverStyle.STRICT);
        if (input == null) return false;
        try {
            LocalDateTime.parse(input, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public String getProductName(String symbol){
        return switch (symbol) {
            case "XAUUSD" -> "Gold";
            case "XAGUSD" -> "Silver";
            case "HKGHKD" -> "Hong Kong Gold";
            case "RKGCNH" -> "RMB Kilobar Gold";
            default -> "symbol not found";
        };
    }

    public String captureTransientText(Supplier<List<WebElement>> elementsSupplier, Duration timeout) {
        long endTime = System.currentTimeMillis() + timeout.toMillis();

        while (System.currentTimeMillis() < endTime) {
            try {
                List<WebElement> elements = elementsSupplier.get();
                if (elements != null && !elements.isEmpty()) {
                    for (WebElement element : elements) {
                        try {
                            String text = element.getText();
                            if (text != null && !text.trim().isEmpty()) {
                                return text.trim();
                            }
                        } catch (StaleElementReferenceException ignored) {
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while capturing transient text", e);
            }
        }

        throw new RuntimeException("Transient text not found within timeout");
    }

    public List<String> extractTextViewTexts(String xml) {
        List<String> texts = new ArrayList<>();
        Pattern pattern = Pattern.compile(
                "<android\\.widget\\.TextView[^>]*text=\"([^\"]*)\"[^>]*/?>"
        );
        Matcher matcher = pattern.matcher(xml);

        while (matcher.find()) {
            texts.add(matcher.group(1).trim());
        }

        return texts;
    }

    public void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void clickWithRetry(By locator, String name, int attempts) {
        for (int i = 1; i <= attempts; i++) {
            try {
                WebElement element = waitUntilElementVisible(locator);
                element.click();
                return;
            } catch (Exception e) {
                if (i == attempts) {
                    throw new TimeoutException("Failed to click " + name, e);
                }
                sleep(500);
            }
        }
    }

    public void waitUntilLaunchComplete(Duration timeout) {
        relaxUiAutomatorIdleWait();
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            recoverForegroundIfNeeded();
            dismissAndroidLaunchBlockers();
            if (isAndroidHomeChromeVisible()) {
                return;
            }
            sleep(500);
        }
        recoverForegroundIfNeeded();
        dismissAndroidLaunchBlockers();
        if (isAndroidHomeChromeVisible()) {
            return;
        }
        throw new TimeoutException(
                "App home chrome was not visible after launch wait of " + timeout.toSeconds()
                        + "s. currentPackage=" + currentAndroidPackage());
    }

    public void relaxUiAutomatorIdleWait() {
        if (!(driver instanceof AndroidDriver androidDriver)) {
            return;
        }
        try {
            androidDriver.setSetting("waitForIdleTimeout", 0);
            androidDriver.setSetting("waitForSelectorTimeout", 0);
        } catch (Exception e) {
            System.err.println("Could not relax UiAutomator wait settings: " + e.getMessage());
        }
    }

    public void dismissAndroidLaunchBlockers() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        for (By locator : launchBlockerLocators()) {
            if (tapFirstPresent(locator)) {
                return;
            }
        }
    }

    public boolean isAndroidHomeChromeVisible() {
        return firstOnScreen(androidHomeChromeLocator()) != null;
    }

    private void recoverForegroundIfNeeded() {
        bringAppToForeground();
        String pkg = currentAndroidPackage();
        if (pkg == null) {
            return;
        }
        String lower = pkg.toLowerCase(Locale.ROOT);
        if (lower.contains("permission") || lower.contains("packageinstaller")) {
            dismissAndroidLaunchBlockers();
        }
    }

    private String currentAndroidPackage() {
        if (!(driver instanceof AndroidDriver androidDriver)) {
            return null;
        }
        try {
            return androidDriver.getCurrentPackage();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private boolean tapFirstPresent(By locator) {
        WebElement element = firstOnScreen(locator);
        if (element == null) {
            return false;
        }
        try {
            System.out.println("Dismissing Android launch blocker: " + locator);
            element.click();
            sleep(400);
            return true;
        } catch (RuntimeException clickFailed) {
            try {
                Point location = element.getLocation();
                Dimension size = element.getSize();
                tapAt(location.getX() + Math.max(1, size.getWidth() / 2),
                        location.getY() + Math.max(1, size.getHeight() / 2));
                sleep(400);
                return true;
            } catch (RuntimeException ignored) {
                return false;
            }
        }
    }

    private WebElement firstOnScreen(By locator) {
        try {
            for (WebElement element : driver.findElements(locator)) {
                if (hasOnScreenBounds(element)) {
                    return element;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private boolean hasOnScreenBounds(WebElement element) {
        try {
            String displayed = element.getAttribute("displayed");
            if ("true".equalsIgnoreCase(displayed)) {
                return true;
            }
            String bounds = element.getAttribute("bounds");
            if (bounds != null && !bounds.isBlank() && !"null".equalsIgnoreCase(bounds)) {
                Matcher matcher = Pattern.compile("\\[(\\d+),(\\d+)]\\[(\\d+),(\\d+)]").matcher(bounds);
                if (matcher.find()) {
                    int width = Integer.parseInt(matcher.group(3)) - Integer.parseInt(matcher.group(1));
                    int height = Integer.parseInt(matcher.group(4)) - Integer.parseInt(matcher.group(2));
                    return width > 8 && height > 8;
                }
            }
            return element.isDisplayed();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private By androidHomeChromeLocator() {
        return By.xpath(
                "//*[@text='Home' or @content-desc='Home' or @text='Markets' or @content-desc='Markets'"
                        + " or @text='Me' or @content-desc='Me' or @text='Sign Up / Login'"
                        + " or @content-desc='Sign Up / Login' or @text='Login' or @content-desc='Login'"
                        + " or @text='Open a Live Trading Accounts']"
        );
    }

    private List<By> launchBlockerLocators() {
        return List.of(
                By.id("com.android.permissioncontroller:id/permission_allow_button"),
                By.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button"),
                By.id("com.android.packageinstaller:id/permission_allow_button"),
                By.xpath("//*[@text='While using the app' or @text='Allow' or @text='ALLOW'"
                        + " or @content-desc='Allow' or @text='Agree' or @text='AGREE' or @content-desc='Agree']")
        );
    }

}


