package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BaseTest;

import java.time.Duration;
import java.util.List;

public class AppFooter {

    private final AppiumDriver driver;
    private final MobileAbstractComponents abs;

    public AppFooter(AppiumDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        this.abs = new MobileAbstractComponents(driver);
    }

    public void tapFooterButton(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            tapIosFooterButton(buttonName);
            return;
        }
        for (By locator : footerLocators(buttonName)) {
            try {
                abs.tapBottomMost(locator, 8);
                return;
            } catch (TimeoutException ignored) {
            }
        }
        tapFooterByIndex(buttonName);
    }

    private void tapIosFooterButton(String buttonName) {
        if (buttonName == null || buttonName.isBlank()) {
            throw new IllegalArgumentException("Footer button name was blank");
        }
        TimeoutException lastError = null;
        for (By locator : iosFooterLocators(buttonName)) {
            try {
                WebElement button = new WebDriverWait(driver, Duration.ofSeconds(12))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> firstIosElementOnScreen(locator));
                tapIosElement(button);
                System.out.println("Tapped iOS footer button: " + buttonName);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("iOS footer button was not visible: " + buttonName);
    }

    private List<By> iosFooterLocators(String buttonName) {
        String literal = iosPredicateLiteral(buttonName);
        return List.of(
                AppiumBy.accessibilityId(buttonName),
                AppiumBy.iOSNsPredicateString(
                        "type == 'XCUIElementTypeButton' AND (name == " + literal
                                + " OR label == " + literal + ")")
        );
    }

    private List<By> footerLocators(String buttonName) {
        return List.of(
                By.xpath("//android.widget.TextView[@text='" + buttonName + "']"),
                By.xpath("//*[@text='" + buttonName + "']"),
                By.xpath("//android.widget.TextView[@text='" + buttonName + "']/parent::android.view.ViewGroup"),
                positionalFooterLocator(buttonName)
        );
    }

    private By positionalFooterLocator(String buttonName) {
        int index = footerSlot(buttonName);
        return By.xpath(
                "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]"
                        + "//android.view.ViewGroup[2]/android.view.View/android.view.View[" + index + "]/android.view.ViewGroup"
        );
    }

    private void tapFooterByIndex(String buttonName) {
        int index = footerSlot(buttonName);
        if (index == 0) {
            throw new TimeoutException("Footer button was not visible: " + buttonName);
        }
        Dimension window = driver.manage().window().getSize();
        // EGM uses five footer slots: Markets, Portfolio, center action, Discover, Me.
        // Other entities keep the four-slot Home / Markets / Portfolio / Me layout.
        int slotCount = isEgm() ? 5 : 4;
        int x = window.getWidth() * (index * 2 - 1) / (slotCount * 2);
        int y = (int) (window.getHeight() * 0.96);
        abs.tapAt(x, y);
    }

    private int footerSlot(String buttonName) {
        if (isEgm()) {
            return switch (buttonName) {
                case "Markets" -> 1;
                case "Portfolio" -> 2;
                case "Discover" -> 4;
                case "Me" -> 5;
                default -> 0;
            };
        }
        return switch (buttonName) {
            case "Home" -> 1;
            case "Markets" -> 2;
            case "Portfolio" -> 3;
            case "Me" -> 4;
            default -> 0;
        };
    }

    private boolean isEgm() {
        return "EGM".equalsIgnoreCase(BaseTest.productEntity);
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
}
