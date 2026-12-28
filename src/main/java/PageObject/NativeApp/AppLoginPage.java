package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BaseTest;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppLoginPage {
    private final AppiumDriver driver;
    public BiometricsPage biometricsPage;
    private final MobileAbstractComponents abs;

    private static final By SIGN_UP_LOGIN = By.xpath("//*[@text='Sign Up / Login' or @content-desc='Sign Up / Login']");
    private static final By HAVE_AN_ACCOUNT = By.xpath("//android.widget.TextView[contains(@text,'Have an account')]");
    private static final By LOGIN_TEXT = By.xpath(
            "//*[@text='Login' or @text='Log In' or @content-desc='Login' or @content-desc='Log In']");
    // EGM Markets exposes one clickable header; the login form also has a lower Login button.
    private static final By EGM_HEADER_LOGIN = By.xpath(
            "//android.view.ViewGroup[@content-desc='Login' and @clickable='true']");
    private static final By USERNAME_LABEL = By.xpath("//*[@text='Username']");
    private static final By PASSWORD_LABEL = By.xpath("//*[@text='Password']");
    private static final By SIGNUP_TITLE = By.xpath("//*[@text='Signup' or @text='Sign up']");
    private static final By EDIT_TEXT = By.className("android.widget.EditText");
    private static final By ME_TAB = By.xpath("//*[@text='Me']");
    private static final By LOGOUT = By.xpath("//*[@text='Logout' or @text='Log Out' or @text='Log out']");
    private static final By CONFIRM = By.xpath("//*[@text='Confirm' or @text='OK' or @text='Yes']");
    private static final Pattern ANDROID_BOUNDS = Pattern.compile("\\[(-?\\d+),(-?\\d+)]\\[(-?\\d+),(-?\\d+)]");

    public AppLoginPage(AppiumDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        abs = new MobileAbstractComponents(driver);
    }

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[5]")
    WebElement loginButtonAndroid;

    @FindBy(xpath = "(//XCUIElementTypeOther[@name=\"Login\"])[10]")
    WebElement loginButtonIos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]/android.widget.EditText")
    WebElement emailFieldAndroid;

    @FindBy(xpath = "//XCUIElementTypeTextField")
    WebElement emailFieldIos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[2]/android.widget.EditText")
    WebElement passwordFieldAndroid;

    @FindBy(xpath = "//XCUIElementTypeSecureTextField")
    WebElement passwordFieldIos;

    @FindBy(xpath = "(//android.widget.TextView[@text=\"Login\"])[2]")
    WebElement loginTitleAndroid;

    @FindBy(xpath = "//XCUIElementTypeStaticText[@name='Login']")
    WebElement loginTitleIos;

    public void loginAs(String username, String password) throws InterruptedException {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        openLoginPage();
        fillCredential(username, password);
        clickLogin();
        waitUntilLoggedIn();
    }

    private void waitUntilLoggedIn() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(45))
                    .until(d -> loggedInLandingVisible());
        } catch (TimeoutException e) {
            throw new TimeoutException("Logged-in landing page was not visible after login", e);
        }
    }

    private boolean loggedInLandingVisible() {
        if (isLoginFormVisibleNow()) {
            return false;
        }
        // EGM lands on Markets after login. Footer Markets alone is also present on Portfolio.
        if ("EGM".equalsIgnoreCase(BaseTest.productEntity)) {
            return displayedLabel("Watchlist") || displayedLabel("Product");
        }
        return abs.isAndroidHomeChromeVisible();
    }

    private boolean displayedLabel(String label) {
        Dimension window;
        try {
            window = driver.manage().window().getSize();
        } catch (RuntimeException e) {
            return false;
        }
        for (WebElement element : driver.findElements(By.xpath("//*[@text='" + label + "']"))) {
            try {
                String bounds = element.getAttribute("bounds");
                if (bounds == null || bounds.isBlank() || "null".equalsIgnoreCase(bounds)) {
                    if (element.isDisplayed()) {
                        return true;
                    }
                    continue;
                }
                Matcher matcher = ANDROID_BOUNDS.matcher(bounds);
                if (!matcher.find()) {
                    continue;
                }
                int left = Integer.parseInt(matcher.group(1));
                int top = Integer.parseInt(matcher.group(2));
                int right = Integer.parseInt(matcher.group(3));
                int bottom = Integer.parseInt(matcher.group(4));
                if (right <= left || bottom <= top) {
                    continue;
                }
                int centerX = (left + right) / 2;
                int centerY = (top + bottom) / 2;
                if (centerX >= 0 && centerX < window.getWidth()
                        && centerY >= 0 && centerY < window.getHeight()) {
                    return true;
                }
            } catch (RuntimeException ignored) {
            }
        }
        return false;
    }

    private void openLoginPage() {
        if (isLoginFormVisible(2) || openLoginFromGuestHome() || openLoginFromMeTab()) {
            return;
        }
        logoutLeftoverSession();
        if (isLoginFormVisible(5) || openLoginFromGuestHome() || openLoginFromMeTab()) {
            return;
        }
        throw new TimeoutException("Login page was not visible");
    }

    private boolean openLoginFromGuestHome() {
        if ("EGM".equalsIgnoreCase(BaseTest.productEntity)) {
            return openEgmLoginFromHeader();
        }
        if (tapIfPresent(SIGN_UP_LOGIN, 5)) {
            tapIfPresent(HAVE_AN_ACCOUNT, 10);
            return isLoginFormVisible(10);
        }
        if (tapIfPresent(HAVE_AN_ACCOUNT, 2)) {
            return isLoginFormVisible(10);
        }
        return false;
    }

    private boolean openEgmLoginFromHeader() {
        if (tapHeaderLogin()) {
            return true;
        }
        // A system heads-up notification can cover the header without appearing in the app hierarchy.
        dismissTopOverlay();
        if (isLoginFormVisible(2)) {
            return true;
        }
        return tapHeaderLogin();
    }

    private boolean tapHeaderLogin() {
        if (!tapIfPresent(EGM_HEADER_LOGIN, 8)) {
            return false;
        }
        return isLoginFormVisible(10);
    }

    private void dismissTopOverlay() {
        abs.dismissAndroidLaunchBlockers();
        Dimension size = driver.manage().window().getSize();
        // Stay inside the header band the notification covers. A vertical swipe starts below it and scrolls Markets.
        int y = Math.max(120, Math.min((int) (size.getHeight() * 0.07), 240));
        int startX = Math.max(1, (int) (size.getWidth() * 0.85));
        int endX = Math.max(1, (int) (size.getWidth() * 0.15));
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, y));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(200), PointerInput.Origin.viewport(), endX, y));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(swipe));
    }

    private boolean openLoginFromMeTab() {
        if (!tapIfPresent(ME_TAB, 5)) {
            return false;
        }
        if (!tapIfPresent(SIGN_UP_LOGIN, 8)) {
            return false;
        }
        tapIfPresent(HAVE_AN_ACCOUNT, 10);
        return isLoginFormVisible(10);
    }

    private void logoutLeftoverSession() {
        tapIfPresent(ME_TAB, 5);
        for (int swipe = 0; swipe < 3 && !tapIfPresent(LOGOUT, 2); swipe++) {
            abs.swipeUp(driver);
        }
        tapIfPresent(CONFIRM, 5);
    }

    private boolean isLoginFormVisible(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(d -> isLoginFormVisibleNow());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isLoginFormVisibleNow() {
        List<WebElement> fields = driver.findElements(EDIT_TEXT);
        if (fields.size() < 2 || driver.findElements(LOGIN_TEXT).isEmpty()) {
            return false;
        }
        // EGM login keeps a "Sign up" link under the form. Other entities use that text as the signup title.
        if (!driver.findElements(USERNAME_LABEL).isEmpty() && !driver.findElements(PASSWORD_LABEL).isEmpty()) {
            return true;
        }
        return driver.findElements(SIGNUP_TITLE).isEmpty();
    }

    private boolean tapIfPresent(By locator, int seconds) {
        try {
            abs.tapVisible(locator, seconds);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public BiometricsPage clickLogin() {
        if (driver instanceof AndroidDriver) {
            abs.dismissAndroidKeyboardSafely();
            abs.tapBottomMost(LOGIN_TEXT, 15);
        } else {
            loginButtonIos.click();
        }
        biometricsPage = new BiometricsPage(driver);
        return biometricsPage;
    }

    public void fillCredential(String email, String password) throws InterruptedException {
        if (driver instanceof AndroidDriver) {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            List<WebElement> fields = wait.until(d -> {
                List<WebElement> found = d.findElements(EDIT_TEXT);
                return found.size() >= 2 ? found : null;
            });
            fields.get(0).clear();
            fields.get(0).sendKeys(email);
            fields.get(1).clear();
            fields.get(1).sendKeys(password);
        } else {
            for (char c : email.toCharArray()) {
                emailFieldIos.sendKeys(String.valueOf(c));
            }
            passwordFieldIos.sendKeys(password);
            passwordFieldIos.sendKeys(Keys.RETURN);
        }
    }

    public boolean loginPageValidation() {
        if (driver instanceof AndroidDriver) {
            if (!isLoginFormVisible(15)) {
                throw new TimeoutException("Login form was not visible");
            }
            return true;
        }
        abs.waitUntilElementFind(loginTitleIos);
        return loginTitleIos.isDisplayed();
    }
}
