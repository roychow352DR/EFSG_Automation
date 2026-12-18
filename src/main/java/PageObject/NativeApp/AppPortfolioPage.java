package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import utils.BaseTest;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppPortfolioPage {

    private static final DateTimeFormatter HISTORY_TIMESTAMP =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    private final AppiumDriver driver;
    private final MobileAbstractComponents abs;
    private String lastHistoryTransactionDetail;
    // Section and option stored after a filtering selection.
    // History pages stay open until Done and require the SvgView checkmark.
    // A pending-order product option closes the page on tap.
    private String selectedFilteringSection;
    private String selectedFilteringOption;

    public AppPortfolioPage(AppiumDriver driver) {
        this.driver = driver;
        this.abs = new MobileAbstractComponents(driver);
        //    PageFactory.initElements(driver, this);
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    @FindBy(xpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout//android.view.ViewGroup[3]//android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[2]")
    WebElement applicationButtonAos;

    @FindBy(className = "android.view.ViewGroup")
    List<WebElement> buttons;

    @FindBy(xpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.ViewGroup/android.view.ViewGroup[3]" +
            "/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup/android.widget.TextView")
    WebElement titleAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup")
    List<WebElement> products;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup")
    WebElement checkedIconAos;

    @FindBy(xpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.ViewGroup" +
            "/android.view.ViewGroup[3]/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]" +
            "/android.view.ViewGroup/android.view.ViewGroup")
    WebElement backButtonAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[1]")
    WebElement arrowBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[1]")
    WebElement closeBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[1]/android.view.ViewGroup/android.view.ViewGroup[2]")
    WebElement editBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]")
    WebElement cancelBtnAos;

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]")
    WebElement confirmationDialogueAos;

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[14]")
    WebElement confirmBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.widget.TextView[6]")
    WebElement dateAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]")
    WebElement cancelOrderBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[3]")
    WebElement detailBtnAos;

    public void tapButtonOnPortfolioPage(String buttonName) {
        if (buttonName.equals("Open a Live Trading Accounts")) {
            abs.waitUntilElementFind(applicationButtonAos);
            applicationButtonAos.click();
        }
        else if (buttonName.equalsIgnoreCase("Cancel Order")) {
            confirmCancelOrder();
        }
    }

    public void clickButton(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitForPortfolioPage();
        TimeoutException lastError = null;
        for (By locator : portfolioButtonLocators(buttonName)) {
            try {
                abs.tapBottomMost(locator, 8);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Button was not visible on the portfolio page: " + buttonName);
    }

    public void waitUntilDisplayed() {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio landing is implemented for Android only");
        }
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Portfolio page was not visible")
                .until(d -> portfolioListChromeVisible() || openPositionsTabVisible());
    }

    private boolean openPositionsTabVisible() {
        Dimension window = driver.manage().window().getSize();
        int maxY = (int) (window.getHeight() * 0.70);
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@text='Open Positions' or @content-desc='Open Positions'"
                        + " or @text='Open\nPositions' or @content-desc='Open\nPositions']"
        ))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < maxY && size.getHeight() > 0 && size.getHeight() <= 140) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private void waitForPortfolioPage() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> portfolioListChromeVisible());
        } catch (TimeoutException ignored) {
        }
    }

    private boolean portfolioListChromeVisible() {
        Dimension window = driver.manage().window().getSize();
        int maxY = (int) (window.getHeight() * 0.70);
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@text='Show all' or @text='Show All' or @content-desc='Show all'"
                        + " or contains(@text,'Show last') or contains(@content-desc,'Show last')"
                        + " or @text='History' or @content-desc='History'"
                        + " or @text='Newest to Oldest' or @content-desc='Newest to Oldest']"
        ))) {
            try {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() < maxY && size.getHeight() <= 140) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private List<By> portfolioButtonLocators(String buttonName) {
        List<By> locators = List.of(
                By.xpath("//android.widget.TextView[@text='" + buttonName + "']"),
                By.xpath("//*[@text='" + buttonName + "']"),
                By.xpath("//*[contains(@text,'" + buttonName + "')]"),
                By.xpath("//*[contains(@content-desc,'" + buttonName + "')]")
        );
        if (!buttonName.equalsIgnoreCase("Show all")) {
            return locators;
        }
        return List.of(
                By.xpath("//android.widget.TextView[@text='Show all']"),
                By.xpath("//android.widget.TextView[@text='Show All']"),
                By.xpath("//*[@text='Show all' or @text='Show All']"),
                By.xpath("//*[contains(@text,'Show all') or contains(@text,'Show All')]"),
                By.xpath("//*[contains(@content-desc,'Show all') or contains(@content-desc,'Show All')]")
        );
    }

    public String getTitleAos() {
        if (!(driver instanceof AndroidDriver)) {
            return "";
        }
        WebElement heading = filteringHeading();
        String text = heading.getText();
        if (text == null || text.isBlank()) {
            text = elementAttribute(heading, "text");
        }
        return text == null ? "" : text.trim();
    }

    private WebElement filteringHeading() {
        List<By> locators = List.of(
                By.xpath("//android.widget.TextView[@text='Show']"),
                By.xpath("//*[@text='Show']"),
                By.xpath("//android.widget.TextView[@content-desc='Show']")
        );
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.ignoring(StaleElementReferenceException.class);
        TimeoutException lastError = null;
        for (By locator : locators) {
            try {
                return wait.until(d -> {
                    for (WebElement el : d.findElements(locator)) {
                        try {
                            String text = el.getText();
                            if (text == null || text.isBlank()) {
                                text = elementAttribute(el, "text");
                            }
                            if (text != null && text.trim().equals("Show") && el.isDisplayed()) {
                                return el;
                            }
                        } catch (StaleElementReferenceException ignored) {
                        }
                    }
                    return null;
                });
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Portfolio filtering heading was not visible");
    }

    public String getCheckedProduct() {
        if (!(driver instanceof AndroidDriver)) {
            return "No checked product found";
        }
        waitForFilteringPage();
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> selectedProductName());
        } catch (TimeoutException e) {
            throw new NoSuchElementException("Could not find the selected product on the portfolio filtering page");
        }
    }

    private String selectedProductName() {
        String fromState = productNameFromSelectedState();
        if (fromState != null) {
            return fromState;
        }
        String fromCheckmark = productNameBesideCheckmark();
        if (fromCheckmark != null) {
            return fromCheckmark;
        }
        if (!driver.findElements(By.xpath("//android.widget.TextView[@text='All']")).isEmpty()
                || !driver.findElements(By.xpath("//*[@content-desc='All']")).isEmpty()) {
            return "All";
        }
        return null;
    }

    private String productNameFromSelectedState() {
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@selected='true' or @checked='true' or @content-desc='All']"))) {
            try {
                String name = visibleProductLabel(el);
                if (name != null) {
                    return name;
                }
                int[] box = parseBounds(elementAttribute(el, "bounds"));
                String nearby = productLabelOnRow(box);
                if (nearby != null) {
                    return nearby;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private String productNameBesideCheckmark() {
        for (WebElement el : driver.findElements(By.xpath(
                "//android.widget.ScrollView//android.widget.TextView"))) {
            try {
                String name = visibleProductLabel(el);
                if (name == null) {
                    continue;
                }
                int[] labelBounds = parseBounds(elementAttribute(el, "bounds"));
                if (rowHasCheckmark(labelBounds)) {
                    return name;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private String visibleProductLabel(WebElement el) {
        String text = el.getText();
        if (text == null || text.isBlank()) {
            text = elementAttribute(el, "text");
        }
        if (text == null || text.isBlank()) {
            text = elementAttribute(el, "content-desc");
        }
        if (text == null) {
            return null;
        }
        text = text.trim();
        if (text.equals("Show") || text.toLowerCase().contains("show all") || text.length() > 40) {
            return null;
        }
        return text;
    }

    private String productLabelOnRow(int[] box) {
        if (box == null) {
            return null;
        }
        int centerY = (box[1] + box[3]) / 2;
        for (WebElement el : driver.findElements(By.className("android.widget.TextView"))) {
            try {
                int[] bounds = parseBounds(elementAttribute(el, "bounds"));
                if (bounds == null) {
                    continue;
                }
                int labelY = (bounds[1] + bounds[3]) / 2;
                if (Math.abs(labelY - centerY) > 40) {
                    continue;
                }
                String name = visibleProductLabel(el);
                if (name != null) {
                    return name;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private boolean rowHasCheckmark(int[] labelBounds) {
        if (labelBounds == null) {
            return false;
        }
        int labelY = (labelBounds[1] + labelBounds[3]) / 2;
        int labelRight = labelBounds[2];
        List<By> locators = List.of(
                By.className("android.widget.ImageView"),
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup[@clickable='true']")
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
                    if (width < 16 || width > 96 || height < 16 || height > 96) {
                        continue;
                    }
                    int centerY = (bounds[1] + bounds[3]) / 2;
                    int centerX = (bounds[0] + bounds[2]) / 2;
                    if (Math.abs(centerY - labelY) <= 40 && centerX > labelRight) {
                        return true;
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        return false;
    }

    public void tapBack() {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitForFilteringPage();
        Point point = headerBackPoint();
        abs.tapAt(point.getX(), point.getY());
    }

    private void waitForFilteringPage() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.xpath("//android.widget.TextView[@text='Show']")).isEmpty());
    }

    public void tapFilteringButton() {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio filtering is implemented for Android only");
        }
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Portfolio page was not visible")
                .until(d -> portfolioListChromeVisible());
        // The label is "Show all" or "Show last ...", depending on the current portfolio tab.
        abs.tapVisible(By.xpath(
                "//android.view.ViewGroup[@clickable='true' and starts-with(@content-desc,'Show')]"), 15);
        waitForFilteringPage();
    }

    public List<String> optionLabelsUnderSection(String section) {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio filtering is implemented for Android only");
        }
        waitForFilteringPage();
        String expected = section == null ? "" : section.trim();
        visibleSectionHeading(expected);
        // Page source keeps text and content-desc. Element attribute lookups omit them.
        return optionLabelsFromHierarchy(driver.getPageSource(), expected);
    }

    public String selectedOptionUnderSection(String section) {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio filtering is implemented for Android only");
        }
        waitForFilteringPage();
        String expected = section == null ? "" : section.trim();
        visibleSectionHeading(expected);
        // Android reports checked and selected as false on these rows.
        // The checkmark is an SvgView inside the option ViewGroup.
        // Scope the check to the named section because Action All is also checked on the same page.
        return selectedOptionFromHierarchy(driver.getPageSource(), expected);
    }

    private List<String> optionLabelsFromHierarchy(String source, String section) {
        Element heading = displayedSectionHeading(parseHierarchy(source), section);
        if (heading == null) {
            throw new NoSuchElementException("Filtering section was not visible: " + section);
        }
        List<String> labels = new ArrayList<>();
        boolean afterHeading = false;
        for (Node sibling = heading.getParentNode().getFirstChild(); sibling != null; sibling = sibling.getNextSibling()) {
            if (sibling.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element element = (Element) sibling;
            if (!afterHeading) {
                if (element == heading) {
                    afterHeading = true;
                }
                continue;
            }
            if (sectionHeadingText(element) != null) {
                break;
            }
            String label = optionText(element);
            if (label != null) {
                labels.add(label);
            }
        }
        return labels;
    }

    private String selectedOptionFromHierarchy(String source, String section) {
        Element heading = displayedSectionHeading(parseHierarchy(source), section);
        if (heading == null) {
            throw new NoSuchElementException("Filtering section was not visible: " + section);
        }
        List<String> selected = new ArrayList<>();
        boolean afterHeading = false;
        for (Node sibling = heading.getParentNode().getFirstChild(); sibling != null; sibling = sibling.getNextSibling()) {
            if (sibling.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element element = (Element) sibling;
            if (!afterHeading) {
                if (element == heading) {
                    afterHeading = true;
                }
                continue;
            }
            if (sectionHeadingText(element) != null) {
                break;
            }
            String label = optionText(element);
            if (label != null && containsSvgView(element)) {
                selected.add(label);
            }
        }
        if (selected.size() != 1) {
            throw new NoSuchElementException(
                    "Expected one selected option under " + section + " but saw " + selected);
        }
        return selected.get(0);
    }

    public void tapOptionUnderSection(String section, String option) {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio filtering is implemented for Android only");
        }
        selectedFilteringSection = null;
        selectedFilteringOption = null;
        String expectedSection = section == null ? "" : section.trim();
        String expectedOption = option == null ? "" : option.trim();
        if (expectedSection.isEmpty() || expectedOption.isEmpty()) {
            throw new NoSuchElementException(
                    "Filtering option was not visible under " + expectedSection + ": " + expectedOption);
        }
        waitForFilteringPage();
        visibleSectionHeading(expectedSection);
        By optionLocator = By.xpath(
                "//android.widget.TextView[@text=" + xpathLiteral(expectedSection)
                        + " or @content-desc=" + xpathLiteral(expectedSection) + "]"
                        + "/following-sibling::android.view.ViewGroup[@clickable='true' and (@content-desc="
                        + xpathLiteral(expectedOption) + " or @text=" + xpathLiteral(expectedOption) + ")]");
        try {
            abs.tapVisible(optionLocator, 10);
        } catch (TimeoutException e) {
            throw new NoSuchElementException(
                    "Filtering option was not visible under " + expectedSection + ": " + expectedOption);
        }
        // History filters stay open, so the SvgView checkmark must appear before the option is stored.
        // Pending-order product options close the page on tap. Do not call selectedOptionUnderSection here:
        // it waits for the Show heading and fails once that page is gone.
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> filteringSelectionSettled(expectedSection, expectedOption));
        } catch (TimeoutException e) {
            throw new NoSuchElementException(
                    "Filtering option was not selected under " + expectedSection + ": " + expectedOption);
        }
        selectedFilteringSection = expectedSection;
        selectedFilteringOption = expectedOption;
    }

    private boolean filteringSelectionSettled(String section, String option) {
        if (filteringShowHeadingPresent()) {
            try {
                return option.equals(selectedOptionFromHierarchy(driver.getPageSource(), section));
            } catch (NoSuchElementException | IllegalStateException e) {
                return false;
            }
        }
        return portfolioFilterChipVisible();
    }

    private boolean filteringShowHeadingPresent() {
        return !driver.findElements(By.xpath("//android.widget.TextView[@text='Show']")).isEmpty();
    }

    private boolean portfolioFilterChipVisible() {
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@clickable='true' and (@content-desc='Show all' or @content-desc='Show Custom Filter')]"))) {
            try {
                if (el.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    public void tapFilteringButtonNamed(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio filtering is implemented for Android only");
        }
        String expected = buttonName == null ? "" : buttonName.trim();
        if ("Default".equals(expected)) {
            tapDefaultOnFilteringPage();
            return;
        }
        if (!"Done".equals(expected)) {
            throw new NoSuchElementException("Unsupported filtering button: " + expected);
        }
        waitForFilteringPage();
        abs.tapVisible(By.xpath(
                "//android.view.ViewGroup[@clickable='true' and @content-desc='Done']"), 10);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> d.findElements(By.xpath("//android.widget.TextView[@text='Show']")).isEmpty());
        } catch (TimeoutException e) {
            throw new TimeoutException("Filtering page did not close after Done", e);
        }
    }

    // Default stays on the filtering page and restores Action All and Product All.
    // Clear the stored selection so a later history check does not reuse the pre-reset option.
    private void tapDefaultOnFilteringPage() {
        waitForFilteringPage();
        abs.tapVisible(By.xpath(
                "//android.view.ViewGroup[@clickable='true' and @content-desc='Default']"), 10);
        selectedFilteringSection = null;
        selectedFilteringOption = null;
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> filteringDefaultsSelected());
        } catch (TimeoutException e) {
            throw new TimeoutException("Filtering page did not return to All after Default", e);
        }
    }

    private boolean filteringDefaultsSelected() {
        if (!filteringShowHeadingPresent()) {
            return false;
        }
        try {
            String source = driver.getPageSource();
            return "All".equals(selectedOptionFromHierarchy(source, "Product"))
                    && "All".equals(selectedOptionFromHierarchy(source, "Action"));
        } catch (NoSuchElementException | IllegalStateException e) {
            return false;
        }
    }

    // Reads the history rows on screen after Done. There is no scroll.
    // A complete row needs the mapped product name, code, action, direction, volume, and timestamp.
    // Product compares the product code. Action compares the Open or Close label.
    // All accepts every value in that section. The product name only identifies the row.
    public void assertVisibleHistoryMatchesSelectedOption() {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio filtering is implemented for Android only");
        }
        if (selectedFilteringSection == null || selectedFilteringSection.isBlank()
                || selectedFilteringOption == null || selectedFilteringOption.isBlank()) {
            throw new AssertionError("No portfolio filtering option was selected");
        }
        String section = selectedFilteringSection;
        String option = selectedFilteringOption;
        if (!"Product".equalsIgnoreCase(section) && !"Action".equalsIgnoreCase(section)) {
            throw new AssertionError("Unsupported portfolio filtering section: " + section);
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (!portfolioListChromeVisible()) {
                            return false;
                        }
                        VisibleHistoryCheck check = readVisibleHistory(section, option);
                        return check.completeCount() > 0 || !check.foreignValues().isEmpty();
                    });
        } catch (TimeoutException ignored) {
            // The final read below reports a missing record or a mismatched value.
        }
        VisibleHistoryCheck check = readVisibleHistory(section, option);
        if (!check.foreignValues().isEmpty()) {
            throw new AssertionError("Visible history " + comparedHistoryField(section) + " " + check.foreignValues()
                    + " did not match the selected option " + option);
        }
        if (check.completeCount() < 1) {
            throw new AssertionError(
                    "No complete history record was visible for the selected option " + option);
        }
    }

    // Pending rows have no Open/Close action, so this does not reuse the history assertion.
    // Reads only the rows already inside the list area. Does not scroll.
    public void assertVisiblePendingOrdersMatchSelectedOption() {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Portfolio pending-order filtering is implemented for Android only");
        }
        if (selectedFilteringSection == null || selectedFilteringSection.isBlank()
                || selectedFilteringOption == null || selectedFilteringOption.isBlank()) {
            throw new AssertionError("No portfolio filtering option was selected");
        }
        String section = selectedFilteringSection;
        String option = selectedFilteringOption;
        if (!"Product".equalsIgnoreCase(section)) {
            throw new AssertionError("Unsupported portfolio filtering section: " + section);
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (!portfolioListChromeVisible()) {
                            return false;
                        }
                        VisiblePendingCheck check = readVisiblePendingOrders(option);
                        return check.completeCount() > 0 && check.foreignValues().isEmpty();
                    });
        } catch (TimeoutException ignored) {
            // The final read below reports a missing row or a mismatched product code.
        }
        VisiblePendingCheck check = readVisiblePendingOrders(option);
        if (!check.foreignValues().isEmpty()) {
            throw new AssertionError("Visible pending-order product code " + check.foreignValues()
                    + " did not match the selected option " + option);
        }
        if (check.completeCount() < 1) {
            throw new AssertionError(
                    "No complete pending order was visible for the selected option " + option);
        }
    }

    // Portfolio pending cards show Limit or Stop as their own text, above BUY/SELL and the target price.
    public boolean createdPendingOrderTypeDisplayed(String orderType) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        if (orderType == null || orderType.isBlank()) {
            return false;
        }
        String symbol = trimmedOrNull(AppMarketsPage.tradeSymbol);
        String direction = trimmedOrNull(AppTradeView.selectedDirection);
        String priceText = trimmedOrNull(AppInstrumentDetailsPage.stopOrderPrice);
        BigDecimal expectedPrice = priceText == null ? null : pendingDisplayedPrice(priceText);
        if (symbol == null || direction == null || expectedPrice == null) {
            System.out.println("Portfolio pending order type check is missing symbol, direction, or target price");
            return false;
        }
        String expectedType = orderType.trim();
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(20))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> topmostCreatedPendingOrder(symbol, direction, expectedType, expectedPrice) != null);
        } catch (TimeoutException e) {
            System.out.println("Portfolio pending order type " + expectedType
                    + " was not displayed for " + symbol + " " + direction + " at " + priceText);
            return false;
        }
    }

    // Cancels only the pending order created by this scenario.
    // Identity is the traded symbol, direction, displayed type, and pending price captured while placing the order.
    // A blank filter means the pending list is unfiltered. A stored filter must be All or the traded symbol.
    public void cancelCreatedPendingOrder() {
        if (!(driver instanceof AndroidDriver)) {
            throw new TimeoutException("Cancelling the created pending order is implemented for Android only");
        }
        String symbol = trimmedOrNull(AppMarketsPage.tradeSymbol);
        String direction = trimmedOrNull(AppTradeView.selectedDirection);
        String priceText = trimmedOrNull(AppInstrumentDetailsPage.stopOrderPrice);
        if (symbol == null || direction == null || priceText == null) {
            throw new IllegalStateException("Created pending order identity is blank");
        }
        String orderType = displayedPendingOrderType(AppInstrumentDetailsPage.stopOrderType);
        if (orderType == null) {
            throw new IllegalStateException("Created pending order type is not Stop or Limit");
        }
        BigDecimal expectedPrice = pendingDisplayedPrice(priceText);
        if (expectedPrice == null) {
            throw new IllegalStateException("Created pending order price is not numeric");
        }
        String filter = selectedFilteringOption == null ? "" : selectedFilteringOption.trim();
        if (!filter.isBlank() && !"All".equalsIgnoreCase(filter) && !symbol.equals(filter)) {
            throw new IllegalStateException(
                    "Stored pending-order filter [" + filter + "] does not match traded symbol [" + symbol + "]");
        }
        PendingRowMatch match = topmostCreatedPendingOrder(symbol, direction, orderType, expectedPrice);
        if (match == null) {
            throw new NoSuchElementException("Created pending order row was not visible");
        }
        Point cancel = leftmostCancelIcon(match.codes(), match.code());
        if (cancel == null) {
            throw new NoSuchElementException("Cancel icon was not visible on the created pending order row");
        }
        System.out.println("Tapping cancel on created pending order " + symbol + " " + direction
                + " " + orderType + " at " + cancel.getX() + "," + cancel.getY());
        abs.tapAt(cancel.getX(), cancel.getY());
        confirmCancelOrder();
    }

    private String comparedHistoryField(String section) {
        return "Action".equalsIgnoreCase(section) ? "action" : "product code";
    }

    private VisibleHistoryCheck readVisibleHistory(String section, String selected) {
        int listTop = listAreaTopY();
        int footerTop = footerTopY();
        List<HistoryText> texts = new ArrayList<>();
        for (HistoryText text : visibleHistoryTexts()) {
            int center = (text.top + text.bottom) / 2;
            if (center >= listTop && center < footerTop) {
                texts.add(text);
            }
        }
        List<HistoryText> codes = new ArrayList<>();
        for (HistoryText text : texts) {
            if (historyProductCode(text.text)) {
                codes.add(text);
            }
        }
        codes.sort(Comparator.comparingInt(HistoryText::top));
        boolean matchProduct = "Product".equalsIgnoreCase(section);
        boolean acceptAny = "All".equalsIgnoreCase(selected);
        int completeCount = 0;
        List<String> foreignValues = new ArrayList<>();
        for (int i = 0; i < codes.size(); i++) {
            HistoryText code = codes.get(i);
            int bandBottom = i + 1 < codes.size() ? codes.get(i + 1).top : footerTop;
            if (matchProduct) {
                if (!acceptAny && !selected.equals(code.text)) {
                    if (!foreignValues.contains(code.text)) {
                        foreignValues.add(code.text);
                    }
                    continue;
                }
            } else {
                HistoryText action = historyActionInBand(texts, code, bandBottom);
                if (action == null) {
                    continue;
                }
                if (!acceptAny && !selected.equals(action.text)) {
                    if (!foreignValues.contains(action.text)) {
                        foreignValues.add(action.text);
                    }
                    continue;
                }
            }
            if (completeHistoryRow(texts, code, bandBottom)) {
                completeCount++;
            }
        }
        return new VisibleHistoryCheck(completeCount, foreignValues);
    }

    // getProductName maps the traded symbols. Other six-letter labels, such as an account prefix, are not codes.
    private boolean historyProductCode(String text) {
        if (text == null || !text.matches("[A-Z]{6}")) {
            return false;
        }
        String name = abs.getProductName(text);
        return name != null && !name.isBlank() && !"symbol not found".equalsIgnoreCase(name);
    }

    private boolean completeHistoryRow(List<HistoryText> texts, HistoryText code, int bandBottom) {
        String name = abs.getProductName(code.text);
        if (name == null || name.isBlank() || "symbol not found".equalsIgnoreCase(name)) {
            return false;
        }
        int codeCenter = (code.top + code.bottom) / 2;
        boolean nameFound = false;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (name.equals(other.text)
                    && otherCenter < codeCenter && codeCenter - otherCenter <= px(80)) {
                nameFound = true;
                break;
            }
        }
        HistoryText action = historyActionInBand(texts, code, bandBottom);
        if (!nameFound || action == null) {
            return false;
        }
        int actionCenter = (action.top + action.bottom) / 2;
        boolean directionFound = false;
        boolean volumeFound = false;
        boolean timeFound = false;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            int delta = otherCenter - actionCenter;
            if (other.left >= action.right - px(8) && Math.abs(delta) <= px(16)) {
                if ("BUY".equalsIgnoreCase(other.text) || "SELL".equalsIgnoreCase(other.text)) {
                    directionFound = true;
                }
                if (normalizeHistoryVolume(other.text) != null) {
                    volumeFound = true;
                }
            }
            if (!timeFound && otherCenter > actionCenter && otherCenter < bandBottom
                    && historyTimestamp(other.text) != null) {
                timeFound = true;
            }
        }
        return directionFound && volumeFound && timeFound;
    }

    // Nearest Open or Close label below the product code and above the next row.
    private HistoryText historyActionInBand(List<HistoryText> texts, HistoryText code, int bandBottom) {
        int codeCenter = (code.top + code.bottom) / 2;
        HistoryText action = null;
        int actionGap = Integer.MAX_VALUE;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (("Open".equals(other.text) || "Close".equals(other.text))
                    && otherCenter > codeCenter && otherCenter < bandBottom && otherCenter - codeCenter < actionGap) {
                actionGap = otherCenter - codeCenter;
                action = other;
            }
        }
        return action;
    }

    private String xpathLiteral(String value) {
        if (value.indexOf('\'') < 0) {
            return "'" + value + "'";
        }
        if (value.indexOf('"') < 0) {
            return "\"" + value + "\"";
        }
        StringBuilder builder = new StringBuilder("concat(");
        String[] parts = value.split("'", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                builder.append(", \"'\", ");
            }
            builder.append('\'').append(parts[i]).append('\'');
        }
        builder.append(')');
        return builder.toString();
    }

    private boolean containsSvgView(Element element) {
        NodeList nodes = element.getElementsByTagName("*");
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && ((Element) node).getTagName().contains("SvgView")) {
                return true;
            }
        }
        return false;
    }

    private Document parseHierarchy(String source) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            try {
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            } catch (Exception ignored) {
            }
            try {
                factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            } catch (Exception ignored) {
            }
            factory.setExpandEntityReferences(false);
            return factory.newDocumentBuilder().parse(new InputSource(new StringReader(source)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not read the filtering page hierarchy", e);
        }
    }

    private Element displayedSectionHeading(Document document, String section) {
        NodeList nodes = document.getElementsByTagName("*");
        Element fallback = null;
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            if (!section.equals(sectionHeadingText(element))) {
                continue;
            }
            if (!"false".equals(element.getAttribute("displayed"))) {
                return element;
            }
            if (fallback == null) {
                fallback = element;
            }
        }
        return fallback;
    }

    private String sectionHeadingText(Element element) {
        if (element == null || !element.getTagName().contains("TextView")) {
            return null;
        }
        String text = firstHierarchyText(element.getAttribute("text"), element.getAttribute("content-desc"));
        return text == null || text.isBlank() ? null : text.trim();
    }

    private String optionText(Element element) {
        if (element == null || !element.getTagName().contains("ViewGroup")) {
            return null;
        }
        String described = firstHierarchyText(element.getAttribute("content-desc"), element.getAttribute("text"));
        if (described != null) {
            return described;
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            String text = sectionHeadingText((Element) child);
            if (text != null) {
                return text;
            }
        }
        return null;
    }

    private String firstHierarchyText(String primary, String secondary) {
        if (primary != null && !primary.isBlank()) {
            return primary.trim();
        }
        if (secondary != null && !secondary.isBlank()) {
            return secondary.trim();
        }
        return null;
    }

    private WebElement visibleSectionHeading(String section) {
        String expected = section == null ? "" : section.trim();
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        for (WebElement el : d.findElements(By.className("android.widget.TextView"))) {
                            String text = el.getText();
                            if (text == null || text.isBlank()) {
                                text = elementAttribute(el, "text");
                            }
                            if (text == null || !expected.equals(text.trim()) || !el.isDisplayed()) {
                                continue;
                            }
                            return el;
                        }
                        return null;
                    });
        } catch (TimeoutException e) {
            throw new NoSuchElementException("Filtering section was not visible: " + section);
        }
    }

    private Point headerBackPoint() {
        for (By locator : List.of(
                By.xpath("//*[@content-desc='Back']"),
                By.xpath("//*[@content-desc='Navigate up']"),
                By.xpath("//*[@content-desc='back']")
        )) {
            Point labeled = firstVisibleCenter(locator);
            if (labeled != null) {
                return labeled;
            }
        }
        Point chevron = topLeftClickableChevron();
        if (chevron != null) {
            return chevron;
        }
        Dimension window = driver.manage().window().getSize();
        return new Point(Math.max(40, window.getWidth() / 14), Math.max(80, (int) (window.getHeight() * 0.08)));
    }

    private Point topLeftClickableChevron() {
        Point best = null;
        int bestScore = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(
                By.xpath("//android.view.ViewGroup[@clickable='true']"))) {
            try {
                int[] bounds = parseBounds(elementAttribute(el, "bounds"));
                if (bounds == null) {
                    continue;
                }
                int width = bounds[2] - bounds[0];
                int height = bounds[3] - bounds[1];
                if (bounds[0] > 160 || bounds[1] > 400 || bounds[2] > 280) {
                    continue;
                }
                if (width < 40 || width > 160 || height < 40 || height > 220) {
                    continue;
                }
                int score = bounds[0] * 10 + bounds[1];
                if (score < bestScore) {
                    bestScore = score;
                    best = new Point((bounds[0] + bounds[2]) / 2, (bounds[1] + bounds[3]) / 2);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private Point firstVisibleCenter(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            int[] bounds = parseBounds(elementAttribute(el, "bounds"));
            if (bounds == null || bounds[2] <= bounds[0] || bounds[3] <= bounds[1]) {
                continue;
            }
            return new Point((bounds[0] + bounds[2]) / 2, (bounds[1] + bounds[3]) / 2);
        }
        return null;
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

    public boolean tabIsSelected(String tabName) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        Point tab = tabPoint(tabName);
        if (tab == null) {
            return false;
        }
        for (By locator : tabLocators(tabName)) {
            try {
                for (WebElement el : driver.findElements(locator)) {
                    Point location = el.getLocation();
                    Dimension size = el.getSize();
                    int centerX = location.getX() + Math.max(8, size.getWidth() / 2);
                    int centerY = location.getY() + Math.max(8, size.getHeight() / 2);
                    if (Math.abs(centerX - tab.getX()) > 40 || Math.abs(centerY - tab.getY()) > 40) {
                        continue;
                    }
                    String selected = el.getAttribute("selected");
                    if ("true".equalsIgnoreCase(selected)) {
                        return true;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    public void selectTab(String tabName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitForPortfolioPage();
        Point point = null;
        try {
            point = waitForTabPoint(tabName);
        } catch (RuntimeException e) {
            System.out.println("Portfolio tab lookup failed for " + tabName + ": " + e.getMessage());
        }
        if (point == null) {
            point = estimatedTabPoint(tabName);
        }
        abs.tapAt(point.getX(), point.getY());
    }

    private Point waitForTabPoint(String tabName) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .ignoring(NoSuchElementException.class)
                    .until(d -> tabPoint(tabName));
        } catch (TimeoutException e) {
            return null;
        }
    }

    private Point tabPoint(String tabName) {
        Dimension window = driver.manage().window().getSize();
        int maxHeight = Math.max(140, (int) (window.getHeight() * 0.16));
        int maxWidth = (int) (window.getWidth() * 0.70);
        int maxY = (int) (window.getHeight() * 0.65);
        Point best = null;
        int bestY = Integer.MAX_VALUE;
        for (By locator : tabLocators(tabName)) {
            List<WebElement> matches;
            try {
                matches = driver.findElements(locator);
            } catch (RuntimeException e) {
                continue;
            }
            for (WebElement el : matches) {
                try {
                    int[] box = visibleBox(el);
                    if (box == null) {
                        continue;
                    }
                    int width = box[2] - box[0];
                    int height = box[3] - box[1];
                    if (box[1] > maxY) {
                        continue;
                    }
                    if (height < 8 || height > maxHeight) {
                        continue;
                    }
                    if (width <= 0 || width > maxWidth) {
                        continue;
                    }
                    if (box[1] < bestY) {
                        bestY = box[1];
                        best = new Point(
                                box[0] + Math.max(8, width / 2),
                                box[1] + Math.max(8, height / 2)
                        );
                    }
                } catch (StaleElementReferenceException | NoSuchElementException ignored) {
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    private List<By> tabLocators(String tabName) {
        return switch (tabName) {
            case "History" -> List.of(
                    By.xpath("//*[@text='History' or @content-desc='History']"),
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"History\")")
            );
            case "Pending Orders" -> List.of(
                    By.xpath("//*[@text='Pending Orders' or @content-desc='Pending Orders'"
                            + " or @text='Pending\nOrders' or @content-desc='Pending\nOrders']"),
                    By.xpath("//android.widget.TextView[contains(@text,'Pending')]"),
                    By.xpath("//*[contains(@text,'Pending') or contains(@content-desc,'Pending')]"),
                    AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Pending\")")
            );
            default -> List.of(
                    By.xpath("//*[@text='Open Positions' or @content-desc='Open Positions'"
                            + " or @text='Open\nPositions' or @content-desc='Open\nPositions']"),
                    By.xpath("//android.widget.TextView[contains(@text,'Open')]"),
                    By.xpath("//*[contains(@text,'Open') or contains(@content-desc,'Open')]"),
                    AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Open\")")
            );
        };
    }

    private Point estimatedTabPoint(String tabName) {
        Dimension window = driver.manage().window().getSize();
        int y = Math.max(80, listAreaTopY() - 28);
        double ratio = switch (tabName) {
            case "History" -> 0.82;
            case "Pending Orders" -> 0.50;
            default -> 0.18;
        };
        return new Point((int) (window.getWidth() * ratio), y);
    }

    public void tapButtonOnRow(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        waitForPortfolioPage();
        if ("arrow".equalsIgnoreCase(buttonName)
                || ("detail".equalsIgnoreCase(buttonName) && !isEgmPortfolio())) {
            tapFirstRowDetailsCta(buttonName);
            return;
        }
        if (isEgmPortfolio() && isEgmPortfolioRowAction(buttonName)) {
            tapEgmPortfolioRowAction(buttonName);
            return;
        }
        Point point;
        try {
            point = new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> firstRowCtaPoint(buttonName));
        } catch (TimeoutException e) {
            point = estimatedCtaPoint(buttonName);
            System.out.println("Portfolio row CTA fallback for " + buttonName
                    + " at " + point.getX() + "," + point.getY());
        }
        abs.tapAt(point.getX(), point.getY());
        if ("cancel".equalsIgnoreCase(buttonName) && !confirmationDialogueVisible(2)) {
            Point retry = estimatedCtaPoint(buttonName);
            abs.tapAt(retry.getX(), retry.getY());
        } else if ("close".equalsIgnoreCase(buttonName)) {
            if (closeOrEditPositionVisible(5)) {
                if (editPositionLabelPresent() && !closePositionLabelPresent()) {
                    System.out.println("Portfolio close CTA opened Edit Position; skipping estimated close retry");
                }
            } else {
                Point retry = estimatedCtaPoint("close");
                abs.tapAt(retry.getX(), retry.getY());
            }
        } else if ("edit".equalsIgnoreCase(buttonName) && !editDestinationVisible(5)) {
            Point retry = estimatedCtaPoint("edit");
            abs.tapAt(retry.getX(), retry.getY());
        }
    }

    private boolean isEgmPortfolio() {
        return "EGM".equalsIgnoreCase(BaseTest.productEntity);
    }

    private boolean isEgmPortfolioRowAction(String buttonName) {
        return "close".equalsIgnoreCase(buttonName)
                || "edit".equalsIgnoreCase(buttonName)
                || "detail".equalsIgnoreCase(buttonName);
    }

    // EGM cards hide Modify and Close under the footer. Detail is the unlabeled chevron on the card's right.
    private void tapEgmPortfolioRowAction(String buttonName) {
        Point point = revealEgmPortfolioAction(buttonName);
        if (point == null) {
            throw new TimeoutException(egmMissingActionMessage(buttonName));
        }
        System.out.println("Tapping EGM portfolio " + egmActionName(buttonName)
                + " at " + point.getX() + "," + point.getY());
        abs.tapAt(point.getX(), point.getY());
        if (egmPortfolioDestinationOpened(buttonName, 5)) {
            return;
        }
        scrollPortfolioListUp();
        Point retry = revealEgmPortfolioAction(buttonName);
        if (retry == null) {
            throw new TimeoutException(egmDestinationMessage(buttonName));
        }
        System.out.println("Retrying EGM portfolio " + egmActionName(buttonName)
                + " at " + retry.getX() + "," + retry.getY());
        abs.tapAt(retry.getX(), retry.getY());
        if (!egmPortfolioDestinationOpened(buttonName, 5)) {
            throw new TimeoutException(egmDestinationMessage(buttonName));
        }
    }

    private Point revealEgmPortfolioAction(String buttonName) {
        for (int attempt = 0; attempt < 4; attempt++) {
            int[] box = topEgmPortfolioActionBox(buttonName);
            if (box != null && egmRowActionIsTappable(box)) {
                return new Point((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
            }
            scrollPortfolioListUp();
        }
        int[] box = topEgmPortfolioActionBox(buttonName);
        if (box == null || !egmRowActionIsTappable(box)) {
            return null;
        }
        return new Point((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
    }

    private int[] topEgmPortfolioActionBox(String buttonName) {
        if ("detail".equalsIgnoreCase(buttonName)) {
            return topEgmPortfolioDetailBox();
        }
        return topEgmPortfolioLabeledBox("edit".equalsIgnoreCase(buttonName) ? "Modify" : "Close");
    }

    private int[] topEgmPortfolioLabeledBox(String label) {
        int listTop = listAreaTopY();
        int[] best = null;
        int bestTop = Integer.MAX_VALUE;
        String lower = label.toLowerCase(Locale.ROOT);
        for (WebElement button : driver.findElements(By.xpath(
                "//*[@content-desc='" + label + "' or @content-desc='" + lower + "' or @text='" + label + "']"))) {
            try {
                int[] box = visibleBox(button);
                if (box == null || box[3] < listTop) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width < px(64) || height < px(28) || height > px(88)) {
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

    // Portfolio detail is a small unlabeled chevron on the right of the first card, not the center action button.
    private int[] topEgmPortfolioDetailBox() {
        int listTop = listAreaTopY();
        int minX = (int) (driver.manage().window().getSize().getWidth() * 0.75);
        int[] best = null;
        int bestTop = Integer.MAX_VALUE;
        for (WebElement chevron : driver.findElements(By.xpath(
                "//android.view.ViewGroup[@clickable='true'][.//com.horcrux.svg.SvgView]"))) {
            try {
                if (elementAttribute(chevron, "content-desc") != null || elementAttribute(chevron, "text") != null) {
                    continue;
                }
                int[] box = visibleBox(chevron);
                if (box == null || box[3] < listTop || box[0] < minX) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width < 8 || width > 96 || height < 8 || height > 96) {
                    continue;
                }
                if (insideEgmPortfolioLabeledButton(box) || insideCenterActionButton(box)) {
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

    private boolean insideEgmPortfolioLabeledButton(int[] box) {
        for (WebElement button : driver.findElements(By.xpath(
                "//*[@content-desc='Modify' or @content-desc='modify' or @text='Modify'"
                        + " or @content-desc='Close' or @content-desc='close' or @text='Close']"))) {
            try {
                int[] action = visibleBox(button);
                if (action != null
                        && box[0] >= action[0] && box[2] <= action[2]
                        && box[1] >= action[1] && box[3] <= action[3]) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return false;
    }

    private boolean insideCenterActionButton(int[] box) {
        int[] action = centerActionButtonBox(driver.manage().window().getSize().getHeight());
        if (action == null) {
            return false;
        }
        int centerX = (box[0] + box[2]) / 2;
        int centerY = (box[1] + box[3]) / 2;
        return centerX >= action[0] && centerX <= action[2]
                && centerY >= action[1] && centerY <= action[3];
    }

    private boolean egmPortfolioDestinationOpened(String buttonName, int seconds) {
        if ("edit".equalsIgnoreCase(buttonName)) {
            return editDestinationVisible(seconds);
        }
        if ("detail".equalsIgnoreCase(buttonName)) {
            return detailsPageVisible(seconds);
        }
        return closePositionPageOpened(seconds);
    }

    private String egmActionName(String buttonName) {
        if ("edit".equalsIgnoreCase(buttonName)) {
            return "Modify";
        }
        if ("detail".equalsIgnoreCase(buttonName)) {
            return "detail chevron";
        }
        return "Close";
    }

    private String egmMissingActionMessage(String buttonName) {
        if ("edit".equalsIgnoreCase(buttonName)) {
            return "EGM portfolio Modify button was not visible";
        }
        if ("detail".equalsIgnoreCase(buttonName)) {
            return "EGM portfolio detail chevron was not visible";
        }
        return "EGM portfolio Close button was not visible";
    }

    private String egmDestinationMessage(String buttonName) {
        if ("edit".equalsIgnoreCase(buttonName)) {
            return "Edit Position or Modify Order page did not open after tapping the EGM portfolio Modify button";
        }
        if ("detail".equalsIgnoreCase(buttonName)) {
            return "Position Details page did not open after tapping the EGM portfolio detail chevron";
        }
        return "Close Position page did not open after tapping the EGM portfolio Close button";
    }

    private boolean egmRowActionIsTappable(int[] box) {
        int centerY = (box[1] + box[3]) / 2;
        int limit = egmPortfolioTapLimitY();
        return centerY >= listAreaTopY() && box[3] <= limit;
    }

    // Footer labels sit in the bottom band. The center action button rises above them and covers the card.
    private int egmPortfolioTapLimitY() {
        Dimension window = driver.manage().window().getSize();
        int minFooterY = (int) (window.getHeight() * 0.72);
        int limit = window.getHeight() - px(72);
        for (String label : List.of("Home", "Markets", "Portfolio", "Discover", "Me")) {
            for (WebElement labelElement : driver.findElements(By.xpath(
                    "//*[@text='" + label + "' or @content-desc='" + label + "']"))) {
                try {
                    int[] box = visibleBox(labelElement);
                    if (box != null && box[1] >= minFooterY && box[1] < limit) {
                        limit = box[1];
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        int[] actionButton = centerActionButtonBox(limit);
        if (actionButton != null && actionButton[1] < limit) {
            limit = actionButton[1];
        }
        return limit - px(8);
    }

    private int[] centerActionButtonBox(int footerTop) {
        Dimension window = driver.manage().window().getSize();
        int midX = window.getWidth() / 2;
        int[] best = null;
        int bestArea = 0;
        for (WebElement element : driver.findElements(By.xpath("//*[@clickable='true']"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                int centerX = (box[0] + box[2]) / 2;
                int centerY = (box[1] + box[3]) / 2;
                if (Math.abs(centerX - midX) > px(48)) {
                    continue;
                }
                if (width < px(48) || width > px(120) || height < px(48) || height > px(120)) {
                    continue;
                }
                if (Math.abs(width - height) > px(16)) {
                    continue;
                }
                if (centerY < footerTop - px(96) || box[1] > window.getHeight()) {
                    continue;
                }
                int area = width * height;
                if (area > bestArea) {
                    bestArea = area;
                    best = box;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    // The equity card does not scroll. Drag the visible position row, left of and above the circular button.
    private void scrollPortfolioListUp() {
        Dimension window = driver.manage().window().getSize();
        int startX = (int) (window.getWidth() * 0.18);
        int aboveButtonY = egmPortfolioTapLimitY();
        int startY = Math.min(portfolioCardDragStartY(aboveButtonY), aboveButtonY);
        int endY = Math.max(px(72), startY - px(160));
        if (endY >= startY) {
            endY = Math.max(0, startY - px(40));
        }
        System.out.println("Dragging the portfolio position row up because the row button was not tappable, from "
                + startX + "," + startY + " to " + startX + "," + endY);
        ((JavascriptExecutor) driver).executeScript("mobile: dragGesture", Map.of(
                "startX", startX,
                "startY", startY,
                "endX", startX,
                "endY", endY,
                "speed", 1200
        ));
        try {
            Thread.sleep(400);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    // Use the lowest Buy, Sell, or Lots label that is still above the circular action button.
    private int portfolioCardDragStartY(int aboveButtonY) {
        int listTop = listAreaTopY();
        int best = -1;
        for (WebElement label : driver.findElements(By.xpath(
                "//*[@text='Buy' or @text='BUY' or @text='Sell' or @text='SELL' or @text='Lots'"
                        + " or @content-desc='Buy' or @content-desc='BUY' or @content-desc='Sell'"
                        + " or @content-desc='SELL' or @content-desc='Lots']"))) {
            try {
                int[] box = visibleBox(label);
                if (box == null) {
                    continue;
                }
                int centerY = (box[1] + box[3]) / 2;
                if (centerY < listTop || centerY > aboveButtonY) {
                    continue;
                }
                if (centerY > best) {
                    best = centerY;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        if (best > 0) {
            return best;
        }
        return Math.max(listTop + px(24), aboveButtonY - px(24));
    }

    private boolean closePositionPageOpened(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> closePositionLabelPresent());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void tapFirstRowDetailsCta(String buttonName) {
        waitForFirstPortfolioRow();
        List<Point> candidates = new ArrayList<>();
        addUniquePoint(candidates, firstRowCtaPoint(buttonName));
        addUniquePoint(candidates, firstRowArrowPoint());
        addUniquePoint(candidates, estimatedCtaPoint("detail"));
        for (Point point : candidates) {
            System.out.println("Tapping portfolio first-row " + buttonName + " CTA at "
                    + point.getX() + "," + point.getY());
            abs.tapAt(point.getX(), point.getY());
            if (detailsPageVisible(4)) {
                return;
            }
        }
        if ("arrow".equalsIgnoreCase(buttonName)) {
            throw new TimeoutException("Portfolio row arrow did not open Position Details");
        }
    }

    private void addUniquePoint(List<Point> points, Point point) {
        if (point == null) {
            return;
        }
        for (Point existing : points) {
            if (Math.abs(existing.getX() - point.getX()) <= px(8)
                    && Math.abs(existing.getY() - point.getY()) <= px(8)) {
                return;
            }
        }
        points.add(point);
    }

    private void waitForFirstPortfolioRow() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> firstPositionRowBounds() != null);
        } catch (TimeoutException ignored) {
        }
    }

    private Point firstRowArrowPoint() {
        int[] row = firstRowBand();
        int rowTop = row[1];
        int rowBottom = row[1] + row[3];
        int rowRight = row[2] > row[0] ? row[2] : driver.manage().window().getSize().getWidth();
        int minCenterX = rowRight / 2;
        int[] best = null;
        int bestRight = Integer.MIN_VALUE;
        for (WebElement el : clickableRowCandidates()) {
            try {
                int[] box = visibleBox(el);
                if (box == null) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                int centerX = (box[0] + box[2]) / 2;
                int centerY = (box[1] + box[3]) / 2;
                if (centerY < rowTop - px(8) || centerY > rowBottom + px(8)) {
                    continue;
                }
                if (centerX < minCenterX) {
                    continue;
                }
                if (width < px(12) || height < px(12) || width > px(180) || height > px(96)) {
                    continue;
                }
                if (box[2] > bestRight) {
                    bestRight = box[2];
                    best = box;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        if (best == null) {
            return null;
        }
        int width = best[2] - best[0];
        // Compact detail icon: tap center. Wide History PnL chip: tap the right-edge chevron.
        int x = width > px(80)
                ? best[2] - Math.min(px(16), Math.max(px(8), width / 10))
                : (best[0] + best[2]) / 2;
        int y = (best[1] + best[3]) / 2;
        return new Point(x, y);
    }

    private Point firstRowCtaPoint(String buttonName) {
        List<int[]> icons = firstRowIconsByGeometry();
        int index = ctaIndex(buttonName, icons.size());
        if (index < 0 || index >= icons.size()) {
            return null;
        }
        int[] box = icons.get(index);
        return new Point((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
    }

    private int ctaIndex(String buttonName, int count) {
        String name = buttonName == null ? "" : buttonName.trim().toLowerCase();
        if (count <= 0) {
            return -1;
        }
        if (name.equals("arrow") || name.equals("detail")) {
            return count - 1;
        }
        if (name.equals("close") || name.equals("cancel")) {
            return count >= 3 ? count - 3 : (count >= 2 ? 0 : -1);
        }
        if (name.equals("edit")) {
            return count >= 3 ? count - 2 : -1;
        }
        return -1;
    }

    private List<int[]> firstRowIconsByGeometry() {
        int[] row = firstRowBand();
        int rowTop = row[1];
        int rowBottom = row[1] + row[3];
        int minLeft = row[2] / 2;
        List<int[]> all = new ArrayList<>();
        for (WebElement el : clickableRowCandidates()) {
            try {
                int[] box = visibleBox(el);
                if (!isPortfolioRowCta(box, rowTop, rowBottom, minLeft)) {
                    continue;
                }
                all.add(box);
            } catch (StaleElementReferenceException ignored) {
            }
        }
        if (all.isEmpty()) {
            return List.of();
        }
        all.sort(Comparator.comparingInt(box -> box[1]));
        int clusterTop = all.getFirst()[1];
        int clusterSlack = px(24);
        List<int[]> clustered = new ArrayList<>();
        for (int[] box : all) {
            if (Math.abs(box[1] - clusterTop) <= clusterSlack) {
                clustered.add(box);
            }
        }
        return dedupeByX(clustered);
    }

    private int[] firstRowBand() {
        Dimension window = driver.manage().window().getSize();
        int maxHeight = Math.min(px(120), Math.max(px(72), (int) (window.getHeight() * 0.12)));
        int[] row = firstPositionRowBounds();
        if (row == null) {
            int top = listAreaTopY();
            return new int[]{0, top, window.getWidth(), maxHeight};
        }
        return new int[]{row[0], row[1], row[2], Math.min(row[3], maxHeight)};
    }

    private int[] firstPositionRowBounds() {
        int listTop = listAreaTopY();
        int footerTop = footerTopY();
        Dimension window = driver.manage().window().getSize();
        int[] fromProduct = firstRowBoundsFromLeftLabel(listTop, footerTop, window);
        if (fromProduct != null) {
            return fromProduct;
        }
        int[] best = null;
        int bestY = Integer.MAX_VALUE;
        List<By> markers = new ArrayList<>();
        String symbol = AppMarketsPage.tradeSymbol;
        if (symbol != null && !symbol.isBlank()) {
            markers.add(By.xpath("//*[@text='" + symbol + "']"));
        }
        markers.add(By.xpath(
                "//*[@text='BUY' or @text='SELL' or @text='Buy' or @text='Sell'"
                        + " or contains(@text,'BUY') or contains(@text,'SELL')]"));
        for (By locator : markers) {
            for (WebElement el : driver.findElements(locator)) {
                try {
                    int[] box = visibleBox(el);
                    if (box == null) {
                        continue;
                    }
                    int width = box[2] - box[0];
                    int height = box[3] - box[1];
                    if (box[1] < listTop - 10 || box[1] > footerTop - 40) {
                        continue;
                    }
                    if (height > 90 || width > (int) (window.getWidth() * 0.45)) {
                        continue;
                    }
                    if (box[1] < bestY) {
                        bestY = box[1];
                        int top = Math.max(listTop, box[1] - px(16));
                        int bottom = Math.min(footerTop - px(8), box[3] + px(72));
                        best = new int[]{0, top, window.getWidth(), Math.max(px(72), bottom - top)};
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

    private int[] firstRowBoundsFromLeftLabel(int listTop, int footerTop, Dimension window) {
        int maxLeft = (int) (window.getWidth() * 0.28);
        int[] best = null;
        int bestY = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath(
                "//android.widget.ScrollView//android.widget.TextView"))) {
            try {
                int[] box = visibleBox(el);
                if (box == null) {
                    continue;
                }
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (box[0] > maxLeft || box[1] < listTop - 10 || box[1] > footerTop - 80) {
                    continue;
                }
                if (height < 18 || height > 90 || width > (int) (window.getWidth() * 0.40)) {
                    continue;
                }
                if (box[1] < bestY) {
                    bestY = box[1];
                    int top = Math.max(listTop, box[1] - px(12));
                    int bottom = Math.min(footerTop - px(8), box[3] + px(80));
                    best = new int[]{0, top, window.getWidth(), Math.max(px(72), bottom - top)};
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return best;
    }

    private List<WebElement> clickableRowCandidates() {
        List<WebElement> found = new ArrayList<>();
        for (By locator : List.of(
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup[@clickable='true']"),
                By.className("android.widget.ImageView"),
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup"),
                By.xpath("//*[@clickable='true']")
        )) {
            found.addAll(driver.findElements(locator));
        }
        return found;
    }

    private boolean isPortfolioRowCta(int[] box, int listTop, int footerTop, int minLeft) {
        if (box == null) {
            return false;
        }
        int width = box[2] - box[0];
        int height = box[3] - box[1];
        int centerY = (box[1] + box[3]) / 2;
        if (width < px(12) || width > px(180) || height < px(12) || height > px(120)) {
            return false;
        }
        if (box[0] < minLeft) {
            return false;
        }
        return centerY >= listTop - px(8) && centerY <= footerTop + px(8);
    }

    private boolean closeOrEditPositionVisible(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> closePositionLabelPresent() || editPositionLabelPresent());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean closePositionLabelPresent() {
        try {
            return !driver.findElements(By.xpath(
                    "//*[@text='Close Position' or @content-desc='Close Position']"
            )).isEmpty();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private boolean editPositionLabelPresent() {
        try {
            return !driver.findElements(By.xpath(
                    "//*[@text='Edit Position' or @content-desc='Edit Position']"
            )).isEmpty();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    // Pending-order edit opens Modify Order. Open-position edit opens Edit Position.
    private boolean editDestinationVisible(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> editPositionLabelPresent() || compactModifyOrderHeaderPresent());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean compactModifyOrderHeaderPresent() {
        try {
            Dimension window = driver.manage().window().getSize();
            int maxHeaderY = (int) (window.getHeight() * 0.45);
            for (WebElement el : driver.findElements(By.xpath(
                    "//*[@text='Modify Order' or @content-desc='Modify Order']"))) {
                Point location = el.getLocation();
                Dimension size = el.getSize();
                if (location.getY() <= maxHeaderY && size.getHeight() <= 220) {
                    return true;
                }
            }
            return false;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private boolean detailsPageVisible(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !d.findElements(By.xpath(
                            "//*[@text='Position Details' or @content-desc='Position Details'"
                                    + " or @text='Position Detail' or @content-desc='Position Detail'"
                                    + " or contains(@text,'Pending Order Detail')"
                                    + " or contains(@content-desc,'Pending Order Detail')"
                                    + " or contains(@text,'Pending Order Details')"
                                    + " or contains(@content-desc,'Pending Order Details')"
                                    + " or @text='Pending Order\nDetails'"
                                    + " or @content-desc='Pending Order\nDetails']"
                    )).isEmpty());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private int[] visibleBox(WebElement element) {
        int[] fromBounds = parseBounds(elementAttribute(element, "bounds"));
        if (fromBounds != null && fromBounds[2] > fromBounds[0] && fromBounds[3] > fromBounds[1]) {
            return fromBounds;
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

    private Point estimatedCtaPoint(String buttonName) {
        Dimension window = driver.manage().window().getSize();
        String name = buttonName == null ? "" : buttonName.trim().toLowerCase();
        float dpFromRight = switch (name) {
            case "close", "cancel" -> 108f;
            case "edit" -> 68f;
            default -> 28f;
        };
        int[] row = firstRowBand();
        int x = Math.max(row[2] / 2, window.getWidth() - px(dpFromRight));
        int y = row[1] + Math.max(px(20), row[3] / 2);
        return new Point(x, y);
    }

    private List<int[]> dedupeByX(List<int[]> boxes) {
        boxes.sort(Comparator.comparingInt(box -> box[0]));
        List<int[]> unique = new ArrayList<>();
        for (int[] box : boxes) {
            if (unique.isEmpty()) {
                unique.add(box);
                continue;
            }
            int[] last = unique.getLast();
            int lastCenter = (last[0] + last[2]) / 2;
            int center = (box[0] + box[2]) / 2;
            if (Math.abs(center - lastCenter) <= px(16)) {
                if ((box[2] - box[0]) * (box[3] - box[1]) > (last[2] - last[0]) * (last[3] - last[1])) {
                    unique.set(unique.size() - 1, box);
                }
            } else {
                unique.add(box);
            }
        }
        return unique;
    }

    private int listAreaTopY() {
        for (By locator : List.of(
                By.xpath("//*[@content-desc='Show all' or @text='Show all' or @text='Show All']"),
                By.xpath("//*[contains(@content-desc,'Show last') or contains(@text,'Show last')]"),
                By.xpath("//*[@content-desc='Newest to Oldest' or @text='Newest to Oldest']"),
                By.xpath("//*[@text='History' or @content-desc='History']")
        )) {
            for (WebElement el : driver.findElements(locator)) {
                int[] box = parseBounds(elementAttribute(el, "bounds"));
                if (box != null && box[3] > box[1] && box[3] - box[1] <= 140) {
                    return box[3] + 8;
                }
            }
        }
        return (int) (driver.manage().window().getSize().getHeight() * 0.38);
    }

    private int footerTopY() {
        Dimension window = driver.manage().window().getSize();
        int minFooterY = (int) (window.getHeight() * 0.75);
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@content-desc='Home' or @text='Home']"))) {
            int[] box = parseBounds(elementAttribute(el, "bounds"));
            if (box != null && box[1] > minFooterY) {
                return box[1];
            }
        }
        return window.getHeight() - px(88);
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

    public boolean confirmationDialogueIsDisplayed() {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        return confirmationDialogueVisible(12);
    }

    private boolean confirmationDialogueVisible(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(Math.max(1, seconds)))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !confirmationDialogueNodes().isEmpty());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private List<WebElement> confirmationDialogueNodes() {
        return driver.findElements(By.xpath(
                "//*[@resource-id='RNE__Overlay']"
                        + " | //*[@text='Cancel Order']"
                        + " | //*[contains(@text,\"Don't Show Again\")]"
                        + " | //*[@text='Order Confirmation' or @text='Confirm Order']"
        ));
    }

    private void confirmCancelOrder() {
        By overlayCancel = By.xpath(
                "//*[@resource-id='RNE__Overlay']//*[@text='Cancel Order']"
        );
        By cancelLabel = By.xpath("//*[@text='Cancel Order']");
        try {
            abs.tapBottomMost(overlayCancel, 8);
        } catch (TimeoutException e) {
            abs.tapBottomMost(cancelLabel, 8);
        }
    }

    public String getDate(){
        if (driver instanceof AndroidDriver) {
            abs.waitUntilElementVisible(dateAos);
            return dateAos.getText();
        }
        return "";
    }
    public boolean isPendingOrderDateValid(){
        return abs.dateValidator(getDate());
    }

    public void cancelPendingOrder() {
        if (driver instanceof AndroidDriver) {
            tapButtonOnRow("cancel");
            confirmCancelOrder();
        }
    }

    public boolean isValueDisplayedCorrect(String label) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);

        try {
            return wait.until(d -> {
                String source = d.getPageSource();
                return source != null && source.contains(label);
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getValidationValue(String label) {
        return switch (label) {
            case "Direction" -> AppTradeView.selectedDirection;
            case "Product" -> AppMarketsPage.tradeSymbol;
            case "Status" -> "Pending";
            case "Product Name" -> abs.getProductName(AppMarketsPage.tradeSymbol);
            case "Order Type" -> AppInstrumentDetailsPage.stopOrderType.split(" ")[1];
            default -> null;
        };
    }

    // EBL history is one row per deal: Open keeps the traded side, Close uses the opposite side.
    // EIEHK history is one card per position: Open: and Close: share the original side and volume.
    public boolean historyPositionRecordVisible(String action) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        String expectedAction = "Close".equalsIgnoreCase(action) ? "Close" : "Open";
        String symbol = AppMarketsPage.tradeSymbol;
        String direction = expectedHistoryDirection(expectedAction);
        String volume = expectedHistoryVolume();
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(25))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> historyRowMatches(expectedAction, symbol, direction, volume));
        } catch (TimeoutException e) {
            System.out.println("Portfolio history " + expectedAction
                    + " record was not visible for symbol=" + symbol
                    + ", direction=" + direction
                    + ", volume=" + volume);
            String actionLabel = isEiehkHistory() ? expectedAction + ":" : expectedAction;
            for (HistoryText text : visibleHistoryTexts()) {
                if (text.text.equals(actionLabel) || text.text.equals(expectedAction) || text.text.equals(symbol)
                        || text.text.equalsIgnoreCase(direction) || text.text.startsWith("20")) {
                    System.out.println("Visible history text '" + text.text
                            + "' at " + text.left + "," + text.top);
                }
            }
            return false;
        }
    }

    public String lastHistoryTransactionDetail() {
        return lastHistoryTransactionDetail;
    }

    // Product Code, Product Name, Direction, Open Price, and Close Price each use their own expected value.
    public boolean historyTransactionItemDisplayed(String item) {
        lastHistoryTransactionDetail = null;
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        if (item != null && "Product Name".equalsIgnoreCase(item.trim())) {
            String name = expectedHistoryProductName();
            if (name == null) {
                return false;
            }
            return waitForHistoryResult(() -> latestHistoryShowsProductName(name));
        }
        if (item != null && "Direction".equalsIgnoreCase(item.trim())) {
            return waitForHistoryResult(this::latestHistoryShowsDirection);
        }
        if (item != null && "Open Price".equalsIgnoreCase(item.trim())) {
            return waitForHistoryResult(() -> latestHistoryShowsPrice("Open"));
        }
        if (item != null && "Close Price".equalsIgnoreCase(item.trim())) {
            return waitForHistoryResult(() -> latestHistoryShowsPrice("Close"));
        }
        String expectedCode = expectedHistoryProductCode(item);
        if (expectedCode == null) {
            return false;
        }
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(25))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> latestHistoryShowsProductCode(expectedCode).shown());
        } catch (TimeoutException e) {
            HistoryCodeResult result = latestHistoryShowsProductCode(expectedCode);
            lastHistoryTransactionDetail = result.detail();
            if (result.detail() != null) {
                System.out.println(result.detail());
            }
            logProductNameShownInsteadOfCode(expectedCode);
            return false;
        }
    }

    public boolean historyTransactionItemEquals(String item, String expected) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        if (item == null || !"Action".equalsIgnoreCase(item.trim())) {
            System.out.println("Unsupported portfolio history transaction item: " + item);
            return false;
        }
        String action = normalizeHistoryAction(expected);
        if (action == null) {
            System.out.println("Unsupported portfolio history action: " + expected);
            return false;
        }
        return waitForHistoryResult(() -> latestHistoryActionIs(action));
    }

    // Open and Close must both be today's local date. The full trimmed node text has to pass dateValidator
    // (strict uuuu-MM-dd HH:mm:ss). historyTimestamp substring(0, 19) is not a pass.
    // EBL: nearest date-like text under the action. EIEHK: date-like text to the right of Open: and Close:.
    public boolean historyTransactionTimeFormatValid() {
        lastHistoryTransactionDetail = null;
        if (!(driver instanceof AndroidDriver)) {
            lastHistoryTransactionDetail = "Transaction time format is implemented for Android only";
            return false;
        }
        return waitForHistoryResult(this::latestHistoryTransactionTimeFormat);
    }

    private boolean waitForHistoryResult(Supplier<HistoryCodeResult> check) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(25))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> check.get().shown());
        } catch (TimeoutException e) {
            HistoryCodeResult result = check.get();
            lastHistoryTransactionDetail = result.detail();
            if (result.detail() != null) {
                System.out.println(result.detail());
            }
            return false;
        }
    }

    // History prices are read from text and content-desc via visibleHistoryLabels.
    // EBL: a plain decimal on the Price line to the right counts, and a plain decimal under Price still counts.
    // Signed P/L (plus, minus, parentheses, or percent) is ignored. The nearest plain decimal wins.
    // EIEHK: Open: stays about 8dp to 40dp below the symbol. Close: uses about 16dp to 140dp.
    // The close price is the plain decimal on the Close: line left of the timestamp, or inside "Close: 4144.50".
    // An open-only card may have no Close: line. EBL close uses the opposite side; EIEHK keeps the original side.
    // Open compares executedPrice from the order confirmation. Close compares closeExecutedPrice from Current Price.
    private HistoryCodeResult latestHistoryShowsPrice(String action) {
        String symbol = trimmedHistorySymbol();
        String volume = expectedHistoryVolume();
        if (symbol == null || volume == null || volume.isBlank()) {
            return new HistoryCodeResult(false, "Portfolio history symbol or volume is missing");
        }
        String expected = "Close".equals(action)
                ? AppInstrumentDetailsPage.closeExecutedPrice
                : AppInstrumentDetailsPage.executedPrice;
        List<HistoryText> texts = visibleHistoryTexts();
        if (isEiehkHistory()) {
            return latestEiehkHistoryPrice(texts, symbol, volume, action, expected);
        }
        return latestEblHistoryPrice(texts, symbol, volume, action, expected);
    }

    private HistoryCodeResult latestEblHistoryPrice(List<HistoryText> texts, String symbol, String volume,
                                                     String action, String expectedPrice) {
        List<HistoryFact> facts = eblSymbolFacts(texts, symbol, volume);
        HistoryFact target = latestDirectedFact(facts, action);
        String direction = expectedHistoryDirection(action);
        if (target == null) {
            return historyPriceMissing(action, symbol, volume, direction, expectedPrice);
        }
        if ("Close".equals(action)) {
            HistoryFact open = latestDirectedFact(facts, "Open");
            if (open == null) {
                return new HistoryCodeResult(false,
                        "Latest history Close record for " + symbol
                                + " has no Open row; expected price '" + expectedPrice + "'");
            }
            if (target.timestamp.isBefore(open.timestamp)) {
                return new HistoryCodeResult(false,
                        "Latest history Close " + target.timestamp + " is before Open " + open.timestamp
                                + "; expected price '" + expectedPrice + "'");
            }
        }
        String displayed = eblPriceOnRow(texts, visibleHistoryLabels(), target);
        return historyPriceResult(action, symbol, target.timestamp, expectedPrice, displayed);
    }

    private HistoryCodeResult latestEiehkHistoryPrice(List<HistoryText> texts, String symbol, String volume,
                                                       String action, String expectedPrice) {
        List<EiehkCard> cards = directedEiehkCards(eiehkSymbolCards(texts, symbol, volume), action);
        List<HistoryText> labels = visibleHistoryLabels();
        String direction = expectedHistoryDirection(action);
        if ("Close".equals(action)) {
            EiehkCard latest = latestEiehkCloseCard(cards);
            if (latest == null) {
                return historyPriceMissing(action, symbol, volume, direction, expectedPrice);
            }
            String displayed = eiehkLinePrice(texts, labels, latest, "Close:");
            return historyPriceResult(action, symbol, latest.closeTime, expectedPrice, displayed);
        }
        EiehkCard latest = latestEiehkCard(cards);
        if (latest == null) {
            return historyPriceMissing(action, symbol, volume, direction, expectedPrice);
        }
        String displayed = eiehkLinePrice(texts, labels, latest, "Open:");
        return historyPriceResult(action, symbol, latest.openTime, expectedPrice, displayed);
    }

    private HistoryFact latestDirectedFact(List<HistoryFact> facts, String action) {
        String direction = expectedHistoryDirection(action);
        if (direction == null || direction.isBlank()) {
            return null;
        }
        List<HistoryFact> matching = new ArrayList<>();
        for (HistoryFact fact : facts) {
            if (direction.equalsIgnoreCase(fact.direction)) {
                matching.add(fact);
            }
        }
        return latestFact(matching, action);
    }

    private List<EiehkCard> directedEiehkCards(List<EiehkCard> cards, String action) {
        String direction = expectedHistoryDirection(action);
        List<EiehkCard> matching = new ArrayList<>();
        if (direction == null || direction.isBlank()) {
            return matching;
        }
        for (EiehkCard card : cards) {
            if (direction.equalsIgnoreCase(card.direction)) {
                matching.add(card);
            }
        }
        return matching;
    }

    private EiehkCard latestEiehkCloseCard(List<EiehkCard> cards) {
        return cards.stream()
                .filter(card -> card.closeTime != null && !card.closeTime.isBefore(card.openTime))
                .max(Comparator.comparing(EiehkCard::closeTime)
                        .thenComparing(Comparator.comparingInt(EiehkCard::top).reversed()))
                .orElse(null);
    }

    private String eblPriceOnRow(List<HistoryText> texts, List<HistoryText> labels, HistoryFact row) {
        HistoryText action = historyTextAt(texts, row.action, row.top);
        if (action == null) {
            return null;
        }
        int actionCenter = (action.top + action.bottom) / 2;
        int bandTop = action.top - px(56);
        int bandBottom = action.top + px(72);
        HistoryText priceLabel = null;
        int bestGap = Integer.MAX_VALUE;
        for (HistoryText text : labels) {
            if (!"Price".equals(text.text) || text.left < action.right - px(8)) {
                continue;
            }
            int center = (text.top + text.bottom) / 2;
            if (center < bandTop || center > bandBottom) {
                continue;
            }
            int gap = Math.abs(center - actionCenter);
            if (gap < bestGap) {
                bestGap = gap;
                priceLabel = text;
            }
        }
        if (priceLabel == null) {
            return null;
        }
        return plainPriceUnderLabel(labels, priceLabel);
    }

    // Same-line prices sit to the right of Price (vertical gap can be 0). Prices below stay within 64dp.
    private String plainPriceUnderLabel(List<HistoryText> texts, HistoryText label) {
        int labelCenterY = (label.top + label.bottom) / 2;
        HistoryText best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (HistoryText text : texts) {
            if (!isPlainHistoryPrice(text.text)) {
                continue;
            }
            int centerY = (text.top + text.bottom) / 2;
            int verticalGap = centerY - labelCenterY;
            boolean sameLineRight = Math.abs(verticalGap) <= px(12)
                    && text.left >= label.right - px(4);
            boolean under = verticalGap > 0 && verticalGap <= px(64)
                    && horizontallyAligned(label, text);
            if (!sameLineRight && !under) {
                continue;
            }
            int distance = sameLineRight
                    ? Math.abs(verticalGap) + Math.max(0, text.left - label.right)
                    : verticalGap;
            if (best == null || distance < bestDistance
                    || (distance == bestDistance && text.left < best.left)) {
                bestDistance = distance;
                best = text;
            }
        }
        return best == null ? null : best.text;
    }

    private boolean horizontallyAligned(HistoryText label, HistoryText value) {
        int slack = px(48);
        return value.left <= label.right + slack && value.right >= label.left - slack;
    }

    private String eiehkLinePrice(List<HistoryText> texts, List<HistoryText> labels, EiehkCard card, String label) {
        HistoryText symbol = historyTextAt(texts, card.identifier, card.top);
        if (symbol == null) {
            return null;
        }
        String embedded = embeddedCaptionPrice(labels, symbol, label);
        if (embedded != null) {
            return embedded;
        }
        HistoryText actionLabel = eiehkActionLabel(labels, symbol, label);
        if (actionLabel == null) {
            return null;
        }
        return plainPriceOnLabelLine(labels, actionLabel);
    }

    // Open: stays about 8dp to 40dp below the symbol. Close: is about 16dp to 140dp for a taller card.
    private int eiehkCaptionMinDelta(String label) {
        return "Close:".equals(label) ? px(16) : px(8);
    }

    private int eiehkCaptionMaxDelta(String label) {
        return "Close:".equals(label) ? px(140) : px(40);
    }

    private boolean historyActionCaption(String text, String caption) {
        if (text == null || caption == null) {
            return false;
        }
        String value = text.trim();
        return value.equals(caption) || value.startsWith(caption);
    }

    private String embeddedCaptionPrice(List<HistoryText> labels, HistoryText identifier, String label) {
        int identifierCenter = (identifier.top + identifier.bottom) / 2;
        int minDelta = eiehkCaptionMinDelta(label);
        int maxDelta = eiehkCaptionMaxDelta(label);
        for (HistoryText other : labels) {
            int delta = (other.top + other.bottom) / 2 - identifierCenter;
            if (other.left > identifier.right || delta < minDelta || delta > maxDelta) {
                continue;
            }
            String price = plainDecimalAfterCaption(other.text, label);
            if (price != null) {
                return price;
            }
        }
        return null;
    }

    private String plainDecimalAfterCaption(String text, String caption) {
        if (text == null || caption == null || !text.startsWith(caption) || text.length() == caption.length()) {
            return null;
        }
        String rest = text.substring(caption.length()).trim();
        if (rest.contains("+") || rest.contains("-") || rest.contains("(") || rest.contains(")")
                || rest.contains("%")) {
            return null;
        }
        Matcher matcher = Pattern.compile("\\d+(?:,\\d{3})*(?:\\.\\d+)?").matcher(rest);
        if (!matcher.find()) {
            return null;
        }
        String number = matcher.group().replace(",", "");
        return isPlainHistoryPrice(number) ? number : null;
    }

    // Same vertical window as eiehkActionTimestamp. Open does not require a Close: line.
    private HistoryText eiehkActionLabel(List<HistoryText> texts, HistoryText identifier, String label) {
        int identifierCenter = (identifier.top + identifier.bottom) / 2;
        int minDelta = eiehkCaptionMinDelta(label);
        int maxDelta = eiehkCaptionMaxDelta(label);
        HistoryText prefix = null;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            int delta = otherCenter - identifierCenter;
            if (!historyActionCaption(other.text, label) || other.left > identifier.right
                    || delta < minDelta || delta > maxDelta) {
                continue;
            }
            if (label.equals(other.text)) {
                return other;
            }
            if (prefix == null) {
                prefix = other;
            }
        }
        return prefix;
    }

    private String plainPriceOnLabelLine(List<HistoryText> texts, HistoryText label) {
        int labelCenter = (label.top + label.bottom) / 2;
        Integer timestampLeft = null;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (other.left > label.left
                    && Math.abs(otherCenter - labelCenter) <= px(12)
                    && historyTimestamp(other.text) != null) {
                timestampLeft = other.left;
                break;
            }
        }
        HistoryText best = null;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (Math.abs(otherCenter - labelCenter) > px(12) || other.left <= label.right - px(4)) {
                continue;
            }
            if (timestampLeft != null && other.left >= timestampLeft) {
                continue;
            }
            if (!isPlainHistoryPrice(other.text)) {
                continue;
            }
            if (best == null || other.left < best.left) {
                best = other;
            }
        }
        return best == null ? null : best.text;
    }

    private HistoryText historyTextAt(List<HistoryText> texts, String text, int top) {
        for (HistoryText candidate : texts) {
            if (text.equals(candidate.text) && candidate.top == top) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isPlainHistoryPrice(String text) {
        if (text == null) {
            return false;
        }
        String value = text.trim();
        if (value.contains("+") || value.contains("-") || value.contains("(") || value.contains(")")
                || value.contains("%")) {
            return false;
        }
        return value.replace(",", "").matches("\\d+(\\.\\d+)?");
    }

    private HistoryCodeResult historyPriceMissing(String action, String symbol, String volume,
                                                   String direction, String expectedPrice) {
        return new HistoryCodeResult(false,
                "Latest history " + action + " record for " + symbol
                        + " volume " + volume + " direction " + direction
                        + " was not visible; expected price '" + expectedPrice
                        + "', displayed price was not read");
    }

    private HistoryCodeResult historyPriceResult(String action, String symbol, LocalDateTime timestamp,
                                                  String expectedRaw, String displayedRaw) {
        BigDecimal expected = historyPriceNumber(expectedRaw);
        BigDecimal displayed = historyPriceNumber(displayedRaw);
        if (expected != null && displayed != null && expected.compareTo(displayed) == 0) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history " + action + " record for " + symbol + " at " + timestamp
                        + " displayed price '" + displayedRaw + "' instead of expected price '"
                        + expectedRaw + "'");
    }

    private BigDecimal historyPriceNumber(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.replace(",", "").trim();
        if (text.startsWith("+")) {
            text = text.substring(1).trim();
        }
        if (!text.matches("\\d+(\\.\\d+)?")) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String normalizeHistoryAction(String expected) {
        if (expected == null) {
            return null;
        }
        String text = expected.trim();
        if (text.endsWith(":")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        if ("Open".equalsIgnoreCase(text)) {
            return "Open";
        }
        if ("Close".equalsIgnoreCase(text)) {
            return "Close";
        }
        return null;
    }

    private String expectedHistoryProductCode(String item) {
        if (item == null || !"Product Code".equalsIgnoreCase(item.trim())) {
            System.out.println("Unsupported portfolio history transaction item: " + item);
            return null;
        }
        String symbol = AppMarketsPage.tradeSymbol;
        if (symbol == null || symbol.isBlank()) {
            System.out.println("Portfolio history product code is missing");
            return null;
        }
        return symbol.trim();
    }

    private void logProductNameShownInsteadOfCode(String symbol) {
        String productName = abs.getProductName(symbol);
        if (productName == null || productName.isBlank()
                || "symbol not found".equalsIgnoreCase(productName)
                || productName.equalsIgnoreCase(symbol)) {
            return;
        }
        int listTop = listAreaTopY();
        boolean codeVisible = false;
        boolean nameVisible = false;
        for (HistoryText text : visibleHistoryTexts()) {
            if (text.top < listTop) {
                continue;
            }
            if (symbol.equals(text.text)) {
                codeVisible = true;
            }
            if (productName.equalsIgnoreCase(text.text)) {
                nameVisible = true;
            }
        }
        if (!codeVisible && nameVisible) {
            System.out.println("Portfolio history shows product name '" + productName
                    + "' instead of product code '" + symbol + "'");
        }
    }

    private HistoryCodeResult latestHistoryShowsProductCode(String symbol) {
        String volume = expectedHistoryVolume();
        String openDirection = expectedHistoryDirection("Open");
        String closeDirection = expectedHistoryDirection("Close");
        if (volume == null || volume.isBlank() || openDirection.isBlank() || closeDirection.isBlank()) {
            return new HistoryCodeResult(false, "Portfolio history direction or volume is missing");
        }
        List<HistoryText> texts = visibleHistoryTexts();
        if (isEiehkHistory()) {
            return latestEiehkCardShowsCode(texts, symbol, openDirection, volume);
        }
        return latestEblRowsShowCode(texts, symbol, openDirection, closeDirection, volume);
    }

    private HistoryCodeResult latestEblRowsShowCode(List<HistoryText> texts, String symbol,
                                                     String openDirection, String closeDirection, String volume) {
        int listTop = listAreaTopY();
        String today = LocalDate.now().toString();
        List<HistoryCandidate> opens = new ArrayList<>();
        List<HistoryCandidate> closes = new ArrayList<>();
        for (HistoryText actionText : texts) {
            if (actionText.top < listTop) {
                continue;
            }
            if ("Open".equals(actionText.text)) {
                addCandidate(opens, eblActionCandidate(texts, actionText, openDirection, volume, today));
            } else if ("Close".equals(actionText.text)) {
                addCandidate(closes, eblActionCandidate(texts, actionText, closeDirection, volume, today));
            }
        }
        HistoryCandidate open = latestCandidate(opens);
        HistoryCandidate close = latestCandidate(closes);
        if (open == null || close == null) {
            return new HistoryCodeResult(false,
                    "Latest portfolio history Open/Close rows were not visible for volume " + volume);
        }
        if (close.timestamp.isBefore(open.timestamp)) {
            return new HistoryCodeResult(false,
                    "Latest history Close " + close.timestamp + " is before Open " + open.timestamp);
        }
        if (symbol.equals(open.identifier) && symbol.equals(close.identifier)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history Open shows '" + open.identifier
                        + "' and Close shows '" + close.identifier
                        + "' instead of product code '" + symbol + "'");
    }

    private HistoryCodeResult latestEiehkCardShowsCode(List<HistoryText> texts, String symbol,
                                                        String openDirection, String volume) {
        int listTop = listAreaTopY();
        String today = LocalDate.now().toString();
        List<HistoryCandidate> cards = new ArrayList<>();
        for (HistoryText directionText : texts) {
            if (directionText.top < listTop || !openDirection.equalsIgnoreCase(directionText.text)) {
                continue;
            }
            HistoryText identifier = eiehkIdentifierLeftOf(texts, directionText);
            if (identifier == null || !eiehkVolumeOnIdentifierLine(texts, identifier, volume)) {
                continue;
            }
            LocalDateTime openTime = eiehkActionTimestamp(texts, identifier, "Open:", today);
            LocalDateTime closeTime = eiehkActionTimestamp(texts, identifier, "Close:", today);
            if (openTime == null || closeTime == null || closeTime.isBefore(openTime)) {
                continue;
            }
            cards.add(new HistoryCandidate(identifier.text, closeTime, identifier.top));
        }
        HistoryCandidate latest = latestCandidate(cards);
        if (latest == null) {
            return new HistoryCodeResult(false,
                    "Latest EIEHK history card with Open and Close was not visible for volume " + volume);
        }
        if (symbol.equals(latest.identifier)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history card shows '" + latest.identifier
                        + "' instead of product code '" + symbol + "'");
    }

    private void addCandidate(List<HistoryCandidate> candidates, HistoryCandidate candidate) {
        if (candidate != null) {
            candidates.add(candidate);
        }
    }

    private HistoryCandidate latestCandidate(List<HistoryCandidate> candidates) {
        return candidates.stream()
                .max(Comparator.comparing(HistoryCandidate::timestamp)
                        .thenComparing(Comparator.comparingInt(HistoryCandidate::top).reversed()))
                .orElse(null);
    }

    private HistoryCandidate eblActionCandidate(List<HistoryText> texts, HistoryText actionText,
                                                 String direction, String volume, String today) {
        int centerY = (actionText.top + actionText.bottom) / 2;
        boolean directionFound = false;
        boolean volumeFound = false;
        LocalDateTime timestamp = null;
        int dateGap = Integer.MAX_VALUE;
        HistoryText identifier = null;
        int identifierGap = Integer.MAX_VALUE;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            int delta = otherCenter - centerY;
            if (direction.equalsIgnoreCase(other.text)
                    && other.left >= actionText.right - px(8)
                    && Math.abs(delta) <= px(16)) {
                directionFound = true;
            }
            if (volume.equals(normalizeHistoryVolume(other.text))
                    && other.left >= actionText.right - px(8)
                    && Math.abs(delta) <= px(16)) {
                volumeFound = true;
            }
            if (delta > 0 && delta <= px(56) && delta < dateGap) {
                LocalDateTime parsed = historyTimestamp(other.text);
                if (parsed != null && today.equals(parsed.toLocalDate().toString())) {
                    dateGap = delta;
                    timestamp = parsed;
                }
            }
            if (other.left < actionText.left && delta < 0 && -delta <= px(56) && -delta < identifierGap) {
                identifierGap = -delta;
                identifier = other;
            }
        }
        if (!directionFound || !volumeFound || timestamp == null
                || identifier == null || identifier.text.isBlank()) {
            return null;
        }
        return new HistoryCandidate(identifier.text, timestamp, actionText.top);
    }

    private HistoryText eiehkIdentifierLeftOf(List<HistoryText> texts, HistoryText directionText) {
        int directionCenter = (directionText.top + directionText.bottom) / 2;
        HistoryText best = null;
        int bestRight = Integer.MIN_VALUE;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (other.left < directionText.left
                    && directionText.left >= other.right - px(8)
                    && Math.abs(otherCenter - directionCenter) <= px(16)
                    && other.right > bestRight) {
                bestRight = other.right;
                best = other;
            }
        }
        return best;
    }

    private boolean eiehkVolumeOnIdentifierLine(List<HistoryText> texts, HistoryText identifier, String volume) {
        int identifierCenter = (identifier.top + identifier.bottom) / 2;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (volume.equals(normalizeHistoryVolume(other.text))
                    && other.left > identifier.right
                    && Math.abs(otherCenter - identifierCenter) <= px(16)) {
                return true;
            }
        }
        return false;
    }

    private LocalDateTime eiehkActionTimestamp(List<HistoryText> texts, HistoryText identifier,
                                                String label, String today) {
        LocalDateTime timestamp = eiehkCaptionTimestamp(texts, identifier, label, today);
        if (timestamp != null) {
            return timestamp;
        }
        return eiehkCaptionTimestamp(visibleHistoryLabels(), identifier, label, today);
    }

    private LocalDateTime eiehkCaptionTimestamp(List<HistoryText> texts, HistoryText identifier,
                                                 String label, String today) {
        int identifierCenter = (identifier.top + identifier.bottom) / 2;
        int minDelta = eiehkCaptionMinDelta(label);
        int maxDelta = eiehkCaptionMaxDelta(label);
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            int delta = otherCenter - identifierCenter;
            if (!historyActionCaption(other.text, label) || other.left > identifier.right
                    || delta < minDelta || delta > maxDelta) {
                continue;
            }
            LocalDateTime parsed = historyTimestamp(historyDateTextOnSameLine(texts, other, today));
            if (parsed != null && today.equals(parsed.toLocalDate().toString())) {
                return parsed;
            }
        }
        return null;
    }

    private String historyDateTextOnSameLine(List<HistoryText> texts, HistoryText label, String today) {
        int labelCenter = (label.top + label.bottom) / 2;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (other.left > label.left
                    && Math.abs(otherCenter - labelCenter) <= px(12)
                    && other.text.startsWith(today)) {
                return other.text;
            }
        }
        return null;
    }

    private LocalDateTime historyTimestamp(String text) {
        if (text == null || text.length() < 19) {
            return null;
        }
        try {
            return LocalDateTime.parse(text.substring(0, 19), HISTORY_TIMESTAMP);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private String expectedHistoryProductName() {
        String symbol = AppMarketsPage.tradeSymbol;
        if (symbol == null || symbol.isBlank()) {
            System.out.println("Portfolio history product code is missing");
            return null;
        }
        String name = abs.getProductName(symbol.trim());
        if (name == null || name.isBlank()
                || "symbol not found".equalsIgnoreCase(name)
                || name.equalsIgnoreCase(symbol.trim())) {
            System.out.println("Portfolio history product name is missing for " + symbol);
            return null;
        }
        return name;
    }

    private HistoryCodeResult latestHistoryShowsProductName(String name) {
        String volume = expectedHistoryVolume();
        if (volume == null || volume.isBlank()) {
            return new HistoryCodeResult(false, "Portfolio history volume is missing");
        }
        String symbol = trimmedHistorySymbol();
        if (symbol == null) {
            return new HistoryCodeResult(false, "Portfolio history product code is missing");
        }
        List<HistoryText> texts = visibleHistoryTexts();
        if (isEiehkHistory()) {
            return latestEiehkCardShowsName(texts, symbol, name, volume);
        }
        return latestEblRowsShowName(texts, symbol, name, volume);
    }

    private HistoryCodeResult latestEblRowsShowName(List<HistoryText> texts, String symbol,
                                                     String name, String volume) {
        List<HistoryFact> facts = eblSymbolFacts(texts, symbol, volume);
        HistoryFact open = latestFact(facts, "Open");
        HistoryFact close = latestFact(facts, "Close");
        if (open == null || close == null) {
            return new HistoryCodeResult(false,
                    "Latest portfolio history Open/Close rows were not visible for product name " + name);
        }
        if (close.timestamp.isBefore(open.timestamp)) {
            return new HistoryCodeResult(false,
                    "Latest history Close " + close.timestamp + " is before Open " + open.timestamp);
        }
        List<HistoryText> labels = visibleHistoryLabels();
        boolean openShowsName = rowShowsProductName(labels, open, name);
        boolean closeShowsName = rowShowsProductName(labels, close, name);
        if (openShowsName && closeShowsName) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history rows did not show product name '" + name
                        + "' from getProductName. Open identifier '" + open.identifier
                        + "', Close identifier '" + close.identifier + "'");
    }

    private HistoryCodeResult latestEiehkCardShowsName(List<HistoryText> texts, String symbol,
                                                        String name, String volume) {
        EiehkCard latest = latestEiehkCard(eiehkSymbolCards(texts, symbol, volume));
        if (latest == null) {
            return new HistoryCodeResult(false,
                    "Latest EIEHK history card was not visible for product name " + name);
        }
        if (latest.closeTime == null) {
            return new HistoryCodeResult(false,
                    "Latest EIEHK history card has no Close for product name " + name);
        }
        if (latest.closeTime.isBefore(latest.openTime)) {
            return new HistoryCodeResult(false,
                    "Latest history Close " + latest.closeTime + " is before Open " + latest.openTime);
        }
        if (cardShowsProductName(visibleHistoryLabels(), latest, name)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history card did not show product name '" + name
                        + "' from getProductName. Identifier '" + latest.identifier + "'");
    }

    private HistoryCodeResult latestHistoryShowsDirection() {
        String symbol = trimmedHistorySymbol();
        String volume = expectedHistoryVolume();
        String openDirection = expectedHistoryDirection("Open");
        String closeDirection = expectedHistoryDirection("Close");
        if (symbol == null || volume == null || volume.isBlank()
                || openDirection.isBlank() || closeDirection.isBlank()) {
            return new HistoryCodeResult(false, "Portfolio history symbol, direction, or volume is missing");
        }
        List<HistoryText> texts = visibleHistoryTexts();
        if (isEiehkHistory()) {
            return latestEiehkDirection(texts, symbol, openDirection, closeDirection, volume);
        }
        return latestEblDirection(texts, symbol, openDirection, closeDirection, volume);
    }

    private HistoryCodeResult latestHistoryActionIs(String expectedAction) {
        String symbol = trimmedHistorySymbol();
        String volume = expectedHistoryVolume();
        if (symbol == null || volume == null || volume.isBlank()) {
            return new HistoryCodeResult(false, "Portfolio history symbol or volume is missing");
        }
        List<HistoryText> texts = visibleHistoryTexts();
        if (isEiehkHistory()) {
            return latestEiehkAction(texts, symbol, volume, expectedAction);
        }
        return latestEblAction(texts, symbol, volume, expectedAction);
    }

    private String trimmedHistorySymbol() {
        String symbol = AppMarketsPage.tradeSymbol;
        if (symbol == null || symbol.isBlank()) {
            return null;
        }
        return symbol.trim();
    }

    private HistoryCodeResult latestEblDirection(List<HistoryText> texts, String symbol,
                                                  String openDirection, String closeDirection, String volume) {
        List<HistoryFact> facts = eblSymbolFacts(texts, symbol, volume);
        HistoryFact open = latestFact(facts, "Open");
        HistoryFact close = latestFact(facts, "Close");
        if (open == null) {
            return new HistoryCodeResult(false,
                    "Latest portfolio history Open row was not visible for " + symbol);
        }
        boolean closed = close != null && !close.timestamp.isBefore(open.timestamp);
        HistoryFact target = closed ? close : open;
        String expected = closed ? closeDirection : openDirection;
        if (target.direction == null) {
            return new HistoryCodeResult(false,
                    "Latest history " + target.action + " direction was not readable for " + symbol);
        }
        if (expected.equalsIgnoreCase(target.direction)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history " + target.action + " direction is '" + target.direction
                        + "' instead of '" + expected + "'");
    }

    private HistoryCodeResult latestEblAction(List<HistoryText> texts, String symbol,
                                               String volume, String expectedAction) {
        List<HistoryFact> facts = eblSymbolFacts(texts, symbol, volume);
        HistoryFact latest = latestFact(facts, null);
        if (latest == null) {
            return new HistoryCodeResult(false,
                    "Latest portfolio history row was not visible for " + symbol);
        }
        if ("Close".equals(expectedAction)) {
            HistoryFact open = latestFact(facts, "Open");
            if (!"Close".equals(latest.action)) {
                return new HistoryCodeResult(false,
                        "Latest history action is '" + latest.action + "' instead of Close");
            }
            if (open == null) {
                return new HistoryCodeResult(false,
                        "Latest history Close has no Open row for " + symbol);
            }
            if (latest.timestamp.isBefore(open.timestamp)) {
                return new HistoryCodeResult(false,
                        "Latest history Close " + latest.timestamp + " is before Open " + open.timestamp);
            }
            return new HistoryCodeResult(true, null);
        }
        if ("Open".equals(latest.action)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history action is '" + latest.action + "' instead of Open");
    }

    private List<HistoryFact> eblSymbolFacts(List<HistoryText> texts, String symbol, String volume) {
        int listTop = listAreaTopY();
        String today = LocalDate.now().toString();
        List<HistoryFact> facts = new ArrayList<>();
        for (HistoryText actionText : texts) {
            if (actionText.top < listTop
                    || (!"Open".equals(actionText.text) && !"Close".equals(actionText.text))) {
                continue;
            }
            HistoryFact fact = eblSymbolFact(texts, actionText, symbol, volume, today);
            if (fact != null) {
                facts.add(fact);
            }
        }
        return facts;
    }

    private HistoryFact eblSymbolFact(List<HistoryText> texts, HistoryText actionText,
                                       String symbol, String volume, String today) {
        int centerY = (actionText.top + actionText.bottom) / 2;
        boolean volumeFound = false;
        LocalDateTime timestamp = null;
        int dateGap = Integer.MAX_VALUE;
        HistoryText identifier = null;
        int identifierGap = Integer.MAX_VALUE;
        String direction = null;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            int delta = otherCenter - centerY;
            if (("BUY".equalsIgnoreCase(other.text) || "SELL".equalsIgnoreCase(other.text))
                    && other.left >= actionText.right - px(8)
                    && Math.abs(delta) <= px(16)) {
                direction = other.text.trim().toUpperCase();
            }
            if (volume.equals(normalizeHistoryVolume(other.text))
                    && other.left >= actionText.right - px(8)
                    && Math.abs(delta) <= px(16)) {
                volumeFound = true;
            }
            if (delta > 0 && delta <= px(56) && delta < dateGap) {
                LocalDateTime parsed = historyTimestamp(other.text);
                if (parsed != null && today.equals(parsed.toLocalDate().toString())) {
                    dateGap = delta;
                    timestamp = parsed;
                }
            }
            if (other.left < actionText.left && delta < 0 && -delta <= px(56) && -delta < identifierGap) {
                identifierGap = -delta;
                identifier = other;
            }
        }
        if (!volumeFound || timestamp == null || identifier == null || !symbol.equals(identifier.text)) {
            return null;
        }
        return new HistoryFact(actionText.text, identifier.text, direction, timestamp, actionText.top);
    }

    private HistoryFact latestFact(List<HistoryFact> facts, String action) {
        return facts.stream()
                .filter(fact -> action == null || action.equals(fact.action))
                .max(Comparator.comparing(HistoryFact::timestamp)
                        .thenComparing(Comparator.comparingInt(HistoryFact::top).reversed()))
                .orElse(null);
    }

    private HistoryCodeResult latestEiehkDirection(List<HistoryText> texts, String symbol,
                                                    String openDirection, String closeDirection, String volume) {
        EiehkCard latest = latestEiehkCard(eiehkSymbolCards(texts, symbol, volume));
        if (latest == null) {
            return new HistoryCodeResult(false,
                    "Latest EIEHK history card was not visible for " + symbol);
        }
        boolean closed = latest.closeTime != null && !latest.closeTime.isBefore(latest.openTime);
        String expected = closed ? closeDirection : openDirection;
        if (latest.direction == null) {
            return new HistoryCodeResult(false,
                    "Latest history card direction was not readable for " + symbol);
        }
        if (expected.equalsIgnoreCase(latest.direction)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history card direction is '" + latest.direction + "' instead of '" + expected + "'");
    }

    private HistoryCodeResult latestEiehkAction(List<HistoryText> texts, String symbol,
                                                 String volume, String expectedAction) {
        EiehkCard latest = latestEiehkCard(eiehkSymbolCards(texts, symbol, volume));
        if (latest == null) {
            return new HistoryCodeResult(false,
                    "Latest EIEHK history card was not visible for " + symbol);
        }
        boolean closed = latest.closeTime != null && !latest.closeTime.isBefore(latest.openTime);
        String actual = closed ? "Close" : "Open";
        if (expectedAction.equals(actual)) {
            return new HistoryCodeResult(true, null);
        }
        return new HistoryCodeResult(false,
                "Latest history action is '" + actual + "' instead of " + expectedAction);
    }

    private EiehkCard latestEiehkCard(List<EiehkCard> cards) {
        return cards.stream()
                .max(Comparator.comparing(EiehkCard::openTime)
                        .thenComparing(Comparator.comparingInt(EiehkCard::top).reversed()))
                .orElse(null);
    }

    private List<EiehkCard> eiehkSymbolCards(List<HistoryText> texts, String symbol, String volume) {
        int listTop = listAreaTopY();
        String today = LocalDate.now().toString();
        List<HistoryText> labels = visibleHistoryLabels();
        List<EiehkCard> cards = new ArrayList<>();
        for (HistoryText symbolText : texts) {
            if (symbolText.top < listTop || !symbol.equals(symbolText.text)) {
                continue;
            }
            LocalDateTime openTime = eiehkActionTimestamp(texts, symbolText, "Open:", today);
            if (openTime == null) {
                continue;
            }
            if (!eiehkVolumeOnIdentifierLine(texts, symbolText, volume)
                    && !eiehkValueInCard(labels, symbolText, volume)) {
                continue;
            }
            String direction = eiehkDirectionOnIdentifierLine(texts, symbolText);
            if (direction == null) {
                direction = eiehkDirectionInCard(labels, symbolText);
            }
            LocalDateTime closeTime = eiehkActionTimestamp(texts, symbolText, "Close:", today);
            cards.add(new EiehkCard(symbolText.text, direction, openTime, closeTime, symbolText.top));
        }
        return cards;
    }

    private String eiehkDirectionInCard(List<HistoryText> labels, HistoryText symbolText) {
        int bandTop = symbolText.top - px(8);
        int bandBottom = symbolText.bottom + px(56);
        for (HistoryText label : labels) {
            int center = (label.top + label.bottom) / 2;
            if (center < bandTop || center > bandBottom || label.left < symbolText.left) {
                continue;
            }
            String side = historySide(label.text);
            if (side != null) {
                return side;
            }
        }
        return null;
    }

    private boolean eiehkValueInCard(List<HistoryText> labels, HistoryText symbolText, String volume) {
        int bandTop = symbolText.top - px(8);
        int bandBottom = symbolText.bottom + px(56);
        for (HistoryText label : labels) {
            int center = (label.top + label.bottom) / 2;
            if (center < bandTop || center > bandBottom || label.left <= symbolText.left) {
                continue;
            }
            if (volume.equals(normalizeHistoryVolume(label.text))) {
                return true;
            }
        }
        return false;
    }

    private String historySide(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        if ("BUY".equalsIgnoreCase(value)) {
            return "BUY";
        }
        if ("SELL".equalsIgnoreCase(value)) {
            return "SELL";
        }
        return null;
    }

    private String eiehkDirectionOnIdentifierLine(List<HistoryText> texts, HistoryText identifier) {
        int identifierCenter = (identifier.top + identifier.bottom) / 2;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (("BUY".equalsIgnoreCase(other.text) || "SELL".equalsIgnoreCase(other.text))
                    && other.left >= identifier.right - px(8)
                    && Math.abs(otherCenter - identifierCenter) <= px(16)) {
                return other.text.trim().toUpperCase();
            }
        }
        return null;
    }

    private String expectedHistoryDirection(String action) {
        String openDirection = AppTradeView.selectedDirection == null
                ? ""
                : AppTradeView.selectedDirection.trim().toUpperCase();
        if ("Close".equals(action) && !isEiehkHistory()) {
            return switch (openDirection) {
                case "BUY" -> "SELL";
                case "SELL" -> "BUY";
                default -> openDirection;
            };
        }
        return openDirection;
    }

    private boolean isEiehkHistory() {
        return "EIEHK".equalsIgnoreCase(BaseTest.productEntity);
    }

    private String expectedHistoryVolume() {
        return normalizeHistoryVolume(AppInstrumentDetailsPage.lotSize);
    }

    private boolean historyRowMatches(String action, String symbol, String direction, String volume) {
        if (symbol == null || symbol.isBlank() || direction == null || direction.isBlank()
                || volume == null || volume.isBlank()) {
            return false;
        }
        if (isEiehkHistory()) {
            return eiehkHistoryRowMatches(action, symbol, direction, volume);
        }
        return eblHistoryRowMatches(action, symbol, direction, volume);
    }

    private boolean eblHistoryRowMatches(String action, String symbol, String direction, String volume) {
        int listTop = listAreaTopY();
        String today = LocalDate.now().toString();
        List<HistoryText> texts = visibleHistoryTexts();
        for (HistoryText actionText : texts) {
            if (!action.equals(actionText.text) || actionText.top < listTop) {
                continue;
            }
            int centerY = (actionText.top + actionText.bottom) / 2;
            boolean symbolFound = false;
            boolean directionFound = false;
            boolean volumeFound = false;
            boolean datedToday = false;
            for (HistoryText other : texts) {
                int otherCenter = (other.top + other.bottom) / 2;
                int delta = otherCenter - centerY;
                if (symbol.equals(other.text)
                        && other.left < actionText.left
                        && delta < 0
                        && -delta <= px(56)) {
                    symbolFound = true;
                }
                if (direction.equalsIgnoreCase(other.text)
                        && other.left >= actionText.right - px(8)
                        && Math.abs(delta) <= px(16)) {
                    directionFound = true;
                }
                if (volume.equals(normalizeHistoryVolume(other.text))
                        && other.left >= actionText.right - px(8)
                        && Math.abs(delta) <= px(16)) {
                    volumeFound = true;
                }
                if (other.text.startsWith(today)
                        && delta > 0
                        && delta <= px(56)) {
                    datedToday = true;
                }
            }
            if (symbolFound && directionFound && volumeFound && datedToday) {
                return true;
            }
        }
        return false;
    }

    private boolean eiehkHistoryRowMatches(String action, String symbol, String direction, String volume) {
        String label = "Close".equals(action) ? "Close:" : "Open:";
        int listTop = listAreaTopY();
        String today = LocalDate.now().toString();
        int minDelta = eiehkCaptionMinDelta(label);
        int maxDelta = eiehkCaptionMaxDelta(label);
        List<HistoryText> texts = visibleHistoryTexts();
        List<HistoryText> labels = visibleHistoryLabels();
        for (HistoryText symbolText : texts) {
            if (!symbol.equals(symbolText.text) || symbolText.top < listTop) {
                continue;
            }
            int symbolCenter = (symbolText.top + symbolText.bottom) / 2;
            boolean directionFound = false;
            boolean volumeFound = false;
            boolean actionDatedToday = false;
            for (HistoryText other : texts) {
                int otherCenter = (other.top + other.bottom) / 2;
                int delta = otherCenter - symbolCenter;
                if (direction.equalsIgnoreCase(other.text)
                        && other.left >= symbolText.right - px(8)
                        && Math.abs(delta) <= px(16)) {
                    directionFound = true;
                }
                if (volume.equals(normalizeHistoryVolume(other.text))
                        && other.left > symbolText.right
                        && Math.abs(delta) <= px(16)) {
                    volumeFound = true;
                }
                if (historyActionCaption(other.text, label)
                        && other.left <= symbolText.right
                        && delta >= minDelta
                        && delta <= maxDelta
                        && historyDateOnSameLine(texts, other, today)) {
                    actionDatedToday = true;
                }
            }
            if (!actionDatedToday) {
                actionDatedToday = eiehkCaptionDatedToday(labels, symbolText, label, today);
            }
            if (directionFound && volumeFound && actionDatedToday) {
                return true;
            }
        }
        return false;
    }

    private boolean eiehkCaptionDatedToday(List<HistoryText> nodes, HistoryText symbolText, String label,
                                            String today) {
        int symbolCenter = (symbolText.top + symbolText.bottom) / 2;
        int minDelta = eiehkCaptionMinDelta(label);
        int maxDelta = eiehkCaptionMaxDelta(label);
        for (HistoryText other : nodes) {
            int delta = (other.top + other.bottom) / 2 - symbolCenter;
            if (historyActionCaption(other.text, label)
                    && other.left <= symbolText.right
                    && delta >= minDelta
                    && delta <= maxDelta
                    && historyDateOnSameLine(nodes, other, today)) {
                return true;
            }
        }
        return false;
    }

    private boolean historyDateOnSameLine(List<HistoryText> texts, HistoryText label, String today) {
        int labelCenter = (label.top + label.bottom) / 2;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (other.left > label.left
                    && Math.abs(otherCenter - labelCenter) <= px(12)
                    && other.text.startsWith(today)) {
                return true;
            }
        }
        return false;
    }

    private List<HistoryText> visibleHistoryTexts() {
        List<HistoryText> texts = new ArrayList<>();
        for (WebElement element : driver.findElements(By.className("android.widget.TextView"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null) {
                    continue;
                }
                String text = elementAttribute(element, "text");
                if (text == null) {
                    continue;
                }
                texts.add(new HistoryText(text.trim(), box[0], box[1], box[2], box[3]));
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return texts;
    }

    private List<HistoryText> visibleHistoryLabels() {
        List<HistoryText> labels = new ArrayList<>();
        for (WebElement element : driver.findElements(By.className("android.widget.TextView"))) {
            try {
                int[] box = visibleBox(element);
                if (box == null) {
                    continue;
                }
                addHistoryLabel(labels, elementAttribute(element, "text"), box);
                String description = elementAttribute(element, "content-desc");
                String text = elementAttribute(element, "text");
                if (description != null && (text == null || !description.trim().equalsIgnoreCase(text.trim()))) {
                    addHistoryLabel(labels, description, box);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return labels;
    }

    private void addHistoryLabel(List<HistoryText> labels, String value, int[] box) {
        if (value == null || value.isBlank()) {
            return;
        }
        labels.add(new HistoryText(value.trim(), box[0], box[1], box[2], box[3]));
    }

    private boolean rowShowsProductName(List<HistoryText> labels, HistoryFact row, String name) {
        int bandTop = row.top - px(56);
        int bandBottom = row.top + px(72);
        return productNameInBand(labels, name, bandTop, bandBottom);
    }

    private boolean cardShowsProductName(List<HistoryText> labels, EiehkCard card, String name) {
        int bandTop = card.top - px(56);
        int bandBottom = card.top + px(80);
        return productNameInBand(labels, name, bandTop, bandBottom);
    }

    private boolean productNameInBand(List<HistoryText> labels, String name, int bandTop, int bandBottom) {
        for (HistoryText label : labels) {
            int center = (label.top + label.bottom) / 2;
            if (center >= bandTop && center <= bandBottom && name.equalsIgnoreCase(label.text)) {
                return true;
            }
        }
        return false;
    }

    private String normalizeHistoryVolume(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.replaceAll("(?i)\\s*lots?", "").trim().replace(",", "");
        if (!text.matches("\\d+(\\.\\d+)?")) {
            return null;
        }
        return new BigDecimal(text).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private HistoryCodeResult latestHistoryTransactionTimeFormat() {
        String symbol = trimmedHistorySymbol();
        String volume = expectedHistoryVolume();
        String openDirection = expectedHistoryDirection("Open");
        String closeDirection = expectedHistoryDirection("Close");
        if (symbol == null || volume == null || volume.isBlank()
                || openDirection == null || openDirection.isBlank()
                || closeDirection == null || closeDirection.isBlank()) {
            return new HistoryCodeResult(false, "Portfolio history symbol, direction, or volume is missing");
        }
        List<HistoryText> texts = visibleHistoryTexts();
        LocalDate today = LocalDate.now();
        if (isEiehkHistory()) {
            return latestEiehkHistoryTimeFormat(texts, symbol, volume, openDirection, today);
        }
        return latestEblHistoryTimeFormat(texts, symbol, volume, openDirection, closeDirection, today);
    }

    private HistoryCodeResult latestEblHistoryTimeFormat(List<HistoryText> texts, String symbol, String volume,
                                                          String openDirection, String closeDirection,
                                                          LocalDate today) {
        int listTop = listAreaTopY();
        List<HistoryTimeSample> samples = new ArrayList<>();
        for (HistoryText actionText : texts) {
            if (actionText.top < listTop) {
                continue;
            }
            String action;
            String direction;
            if ("Open".equals(actionText.text)) {
                action = "Open";
                direction = openDirection;
            } else if ("Close".equals(actionText.text)) {
                action = "Close";
                direction = closeDirection;
            } else {
                continue;
            }
            if (!eblHistoryTimeRowMatches(texts, actionText, symbol, volume, direction)) {
                continue;
            }
            String displayed = eblDateLikeTimeBelow(texts, actionText);
            samples.add(new HistoryTimeSample(
                    action, displayed, strictTodayHistoryTimestamp(displayed, today), actionText.top));
        }
        return historyTimeFormatResult(samples, symbol, volume);
    }

    // Same symbol, volume, and direction windows as eblSymbolFact. Direction comes from expectedHistoryDirection.
    private boolean eblHistoryTimeRowMatches(List<HistoryText> texts, HistoryText actionText, String symbol,
                                              String volume, String direction) {
        int centerY = (actionText.top + actionText.bottom) / 2;
        boolean volumeFound = false;
        boolean directionFound = false;
        HistoryText identifier = null;
        int identifierGap = Integer.MAX_VALUE;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            int delta = otherCenter - centerY;
            if (direction.equalsIgnoreCase(other.text)
                    && other.left >= actionText.right - px(8)
                    && Math.abs(delta) <= px(16)) {
                directionFound = true;
            }
            if (volume.equals(normalizeHistoryVolume(other.text))
                    && other.left >= actionText.right - px(8)
                    && Math.abs(delta) <= px(16)) {
                volumeFound = true;
            }
            if (other.left < actionText.left && delta < 0 && -delta <= px(56) && -delta < identifierGap) {
                identifierGap = -delta;
                identifier = other;
            }
        }
        return volumeFound && directionFound && identifier != null && symbol.equals(identifier.text);
    }

    // Nearest text under the action whose body contains a date separator and ':'.
    private String eblDateLikeTimeBelow(List<HistoryText> texts, HistoryText actionText) {
        int centerY = (actionText.top + actionText.bottom) / 2;
        HistoryText best = null;
        int bestDelta = Integer.MAX_VALUE;
        for (HistoryText other : texts) {
            int delta = (other.top + other.bottom) / 2 - centerY;
            if (delta > 0 && delta <= px(56) && delta < bestDelta && dateLikeHistoryTime(other.text)) {
                bestDelta = delta;
                best = other;
            }
        }
        return best == null ? null : best.text.trim();
    }

    private HistoryCodeResult latestEiehkHistoryTimeFormat(List<HistoryText> texts, String symbol, String volume,
                                                            String direction, LocalDate today) {
        int listTop = listAreaTopY();
        List<HistoryText> labels = visibleHistoryLabels();
        List<EiehkHistoryTimeCard> cards = new ArrayList<>();
        for (HistoryText symbolText : texts) {
            if (symbolText.top < listTop || !symbol.equals(symbolText.text)) {
                continue;
            }
            if (!eiehkVolumeOnIdentifierLine(texts, symbolText, volume)
                    && !eiehkValueInCard(labels, symbolText, volume)) {
                continue;
            }
            String cardDirection = eiehkDirectionOnIdentifierLine(texts, symbolText);
            if (cardDirection == null) {
                cardDirection = eiehkDirectionInCard(labels, symbolText);
            }
            if (cardDirection == null || !direction.equalsIgnoreCase(cardDirection)) {
                continue;
            }
            String openTime = eiehkRawActionTime(texts, labels, symbolText, "Open:");
            String closeTime = eiehkRawActionTime(texts, labels, symbolText, "Close:");
            cards.add(new EiehkHistoryTimeCard(
                    new HistoryTimeSample(
                            "Open", openTime, strictTodayHistoryTimestamp(openTime, today), symbolText.top),
                    new HistoryTimeSample(
                            "Close", closeTime, strictTodayHistoryTimestamp(closeTime, today), symbolText.top)));
        }
        EiehkHistoryTimeCard selected = selectEiehkHistoryTimeCard(cards);
        if (selected == null) {
            return historyTimeFormatResult(new ArrayList<>(), symbol, volume);
        }
        List<HistoryTimeSample> samples = new ArrayList<>();
        samples.add(selected.openSample);
        samples.add(selected.closeSample);
        return historyTimeFormatResult(samples, symbol, volume);
    }

    // One card supplies both times. A strict today Open uses latestValidHistoryTime ordering.
    private EiehkHistoryTimeCard selectEiehkHistoryTimeCard(List<EiehkHistoryTimeCard> cards) {
        if (cards == null || cards.isEmpty()) {
            return null;
        }
        List<HistoryTimeSample> opens = new ArrayList<>();
        for (EiehkHistoryTimeCard card : cards) {
            opens.add(card.openSample);
        }
        HistoryTimeSample strictOpen = latestValidHistoryTime(opens, "Open");
        if (strictOpen != null) {
            for (EiehkHistoryTimeCard card : cards) {
                if (card.openSample == strictOpen) {
                    return card;
                }
            }
        }
        EiehkHistoryTimeCard withOpenText = null;
        EiehkHistoryTimeCard smallest = null;
        for (EiehkHistoryTimeCard card : cards) {
            if (smallest == null || card.openSample.top < smallest.openSample.top) {
                smallest = card;
            }
            if (card.openSample.displayedTime != null && !card.openSample.displayedTime.isBlank()
                    && (withOpenText == null || card.openSample.top < withOpenText.openSample.top)) {
                withOpenText = card;
            }
        }
        return withOpenText != null ? withOpenText : smallest;
    }

    // Texts first, then visibleHistoryLabels, matching the eiehkActionTimestamp fallback.
    private String eiehkRawActionTime(List<HistoryText> texts, List<HistoryText> labels, HistoryText identifier,
                                       String caption) {
        String fromTexts = eiehkCaptionDateLikeTime(texts, identifier, caption);
        if (fromTexts != null) {
            return fromTexts;
        }
        return eiehkCaptionDateLikeTime(labels, identifier, caption);
    }

    private String eiehkCaptionDateLikeTime(List<HistoryText> nodes, HistoryText identifier, String caption) {
        int identifierCenter = (identifier.top + identifier.bottom) / 2;
        int minDelta = eiehkCaptionMinDelta(caption);
        int maxDelta = eiehkCaptionMaxDelta(caption);
        for (HistoryText other : nodes) {
            int delta = (other.top + other.bottom) / 2 - identifierCenter;
            if (!historyActionCaption(other.text, caption) || other.left > identifier.right
                    || delta < minDelta || delta > maxDelta) {
                continue;
            }
            String displayed = dateLikeTextRightOfCaption(nodes, other);
            if (displayed != null) {
                return displayed;
            }
        }
        return null;
    }

    private String dateLikeTextRightOfCaption(List<HistoryText> nodes, HistoryText caption) {
        int captionCenter = (caption.top + caption.bottom) / 2;
        HistoryText best = null;
        for (HistoryText other : nodes) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (other.left > caption.left
                    && Math.abs(otherCenter - captionCenter) <= px(12)
                    && dateLikeHistoryTime(other.text)
                    && (best == null || other.left < best.left)) {
                best = other;
            }
        }
        return best == null ? null : best.text.trim();
    }

    private boolean dateLikeHistoryTime(String text) {
        if (text == null) {
            return false;
        }
        String value = text.trim();
        return (value.indexOf('-') >= 0 || value.indexOf('/') >= 0) && value.indexOf(':') >= 0;
    }

    // dateValidator rejects extra characters, a slash date, and a missing seconds field.
    private LocalDateTime strictTodayHistoryTimestamp(String displayed, LocalDate today) {
        if (displayed == null || displayed.isBlank() || today == null) {
            return null;
        }
        String trimmed = displayed.trim();
        if (!abs.dateValidator(trimmed)) {
            return null;
        }
        try {
            LocalDateTime parsed = LocalDateTime.parse(trimmed, HISTORY_TIMESTAMP);
            if (!today.equals(parsed.toLocalDate())) {
                return null;
            }
            return parsed;
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private HistoryCodeResult historyTimeFormatResult(List<HistoryTimeSample> samples, String symbol, String volume) {
        HistoryTimeSample open = latestValidHistoryTime(samples, "Open");
        HistoryTimeSample close = latestValidHistoryTime(samples, "Close");
        if (open != null && close != null) {
            if (close.parsedToday.isBefore(open.parsedToday)) {
                return new HistoryCodeResult(false,
                        "Latest history Close time '" + close.displayedTime
                                + "' is before Open time '" + open.displayedTime + "'");
            }
            return new HistoryCodeResult(true, null);
        }
        String openDetail = actionTimeProblem(samples, "Open", symbol, volume);
        String closeDetail = actionTimeProblem(samples, "Close", symbol, volume);
        if (openDetail == null) {
            return new HistoryCodeResult(false, closeDetail);
        }
        if (closeDetail == null) {
            return new HistoryCodeResult(false, openDetail);
        }
        return new HistoryCodeResult(false, openDetail + ". " + closeDetail);
    }

    // Latest parsed today time, then the smaller top. comparingInt(top).reversed() selects the smaller top, matching latestFact.
    private HistoryTimeSample latestValidHistoryTime(List<HistoryTimeSample> samples, String action) {
        return samples.stream()
                .filter(sample -> action.equals(sample.action) && sample.parsedToday != null)
                .max(Comparator.comparing((HistoryTimeSample sample) -> sample.parsedToday)
                        .thenComparing(Comparator.comparingInt((HistoryTimeSample sample) -> sample.top).reversed()))
                .orElse(null);
    }

    // A date-like candidate that is not a strict today timestamp is reported from the smallest top.
    private String actionTimeProblem(List<HistoryTimeSample> samples, String action, String symbol, String volume) {
        boolean seen = false;
        HistoryTimeSample bad = null;
        for (HistoryTimeSample sample : samples) {
            if (!action.equals(sample.action)) {
                continue;
            }
            seen = true;
            if (sample.parsedToday != null) {
                return null;
            }
            if (sample.displayedTime != null && !sample.displayedTime.isBlank()
                    && (bad == null || sample.top < bad.top)) {
                bad = sample;
            }
        }
        if (bad != null) {
            return "Portfolio history " + action + " time '" + bad.displayedTime
                    + "' is not a strict uuuu-MM-dd HH:mm:ss timestamp for today";
        }
        if (!seen) {
            return "Portfolio history " + action + " record was not visible for " + symbol
                    + " volume " + volume;
        }
        return "Portfolio history " + action + " time was not read for " + symbol + " volume " + volume;
    }

    private record HistoryText(String text, int left, int top, int right, int bottom) {
    }

    private record HistoryCandidate(String identifier, LocalDateTime timestamp, int top) {
    }

    private record HistoryCodeResult(boolean shown, String detail) {
    }

    private record HistoryFact(String action, String identifier, String direction, LocalDateTime timestamp, int top) {
    }

    private record EiehkCard(String identifier, String direction, LocalDateTime openTime,
                             LocalDateTime closeTime, int top) {
    }

    private record HistoryTimeSample(String action, String displayedTime, LocalDateTime parsedToday, int top) {
    }

    private record EiehkHistoryTimeCard(HistoryTimeSample openSample, HistoryTimeSample closeSample) {
    }

    private record VisibleHistoryCheck(int completeCount, List<String> foreignValues) {
    }

    private record VisiblePendingCheck(int completeCount, List<String> foreignValues) {
    }

    private record PendingRowMatch(HistoryText code, List<HistoryText> codes) {
    }

    private VisiblePendingCheck readVisiblePendingOrders(String selected) {
        int listTop = listAreaTopY();
        int footerTop = footerTopY();
        List<HistoryText> texts = pendingTextsInList(listTop, footerTop);
        List<HistoryText> codes = pendingProductCodes(texts);
        boolean acceptAny = selected != null && "All".equalsIgnoreCase(selected);
        int completeCount = 0;
        List<String> foreignValues = new ArrayList<>();
        for (int i = 0; i < codes.size(); i++) {
            HistoryText code = codes.get(i);
            int bandBottom = i + 1 < codes.size() ? codes.get(i + 1).top : footerTop;
            if (!acceptAny && (selected == null || !selected.equals(code.text))) {
                if (!foreignValues.contains(code.text)) {
                    foreignValues.add(code.text);
                }
                continue;
            }
            if (completePendingOrderRow(texts, code, bandBottom)) {
                completeCount++;
            }
        }
        return new VisiblePendingCheck(completeCount, foreignValues);
    }

    // A complete pending row shows the mapped product name above the code, plus direction,
    // volume, numeric price, and a strict timestamp under the code. A missing field does not pass.
    private boolean completePendingOrderRow(List<HistoryText> texts, HistoryText code, int bandBottom) {
        String name = abs.getProductName(code.text);
        if (name == null || name.isBlank() || "symbol not found".equalsIgnoreCase(name)) {
            return false;
        }
        int codeCenter = (code.top + code.bottom) / 2;
        boolean nameFound = false;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (name.equals(other.text)
                    && otherCenter < codeCenter
                    && codeCenter - otherCenter <= px(80)) {
                nameFound = true;
                break;
            }
        }
        if (!nameFound) {
            return false;
        }
        int bandTop = code.top - px(16);
        boolean directionFound = false;
        boolean timeFound = false;
        int volumeOnly = 0;
        int priceOnly = 0;
        int numericValue = 0;
        for (HistoryText other : texts) {
            if (sameHistoryText(other, code)) {
                continue;
            }
            int otherCenter = (other.top + other.bottom) / 2;
            if (otherCenter < bandTop || otherCenter >= bandBottom) {
                continue;
            }
            if ("BUY".equalsIgnoreCase(other.text) || "SELL".equalsIgnoreCase(other.text)) {
                directionFound = true;
            }
            if (otherCenter > codeCenter && abs.dateValidator(other.text)) {
                timeFound = true;
            }
            boolean volume = normalizeHistoryVolume(other.text) != null;
            boolean price = pendingDisplayedPrice(other.text) != null;
            if (volume && price) {
                numericValue++;
            } else if (volume) {
                volumeOnly++;
            } else if (price) {
                priceOnly++;
            }
        }
        // A plain number matches both volume and price. One node must not satisfy both fields.
        boolean volumeFound = volumeOnly + numericValue >= 1;
        boolean priceFound = priceOnly + numericValue >= 1;
        boolean volumeAndPriceAreDistinct = volumeOnly + priceOnly + numericValue >= 2;
        return directionFound && timeFound && volumeFound && priceFound && volumeAndPriceAreDistinct;
    }

    private PendingRowMatch topmostCreatedPendingOrder(String symbol, String direction, String orderType,
                                                        BigDecimal expectedPrice) {
        int listTop = listAreaTopY();
        int footerTop = footerTopY();
        List<HistoryText> texts = pendingTextsInList(listTop, footerTop);
        List<HistoryText> codes = pendingProductCodes(texts);
        for (int i = 0; i < codes.size(); i++) {
            HistoryText code = codes.get(i);
            if (!symbol.equals(code.text)) {
                continue;
            }
            int bandBottom = i + 1 < codes.size() ? codes.get(i + 1).top : footerTop;
            if (pendingRowMatchesIdentity(texts, code, bandBottom, direction, orderType, expectedPrice)) {
                return new PendingRowMatch(code, codes);
            }
        }
        return null;
    }

    private boolean pendingRowMatchesIdentity(List<HistoryText> texts, HistoryText code, int bandBottom,
                                               String direction, String orderType, BigDecimal expectedPrice) {
        if (direction == null || orderType == null || expectedPrice == null) {
            return false;
        }
        int bandTop = code.top - px(16);
        boolean directionFound = false;
        boolean typeFound = false;
        boolean priceFound = false;
        for (HistoryText other : texts) {
            int otherCenter = (other.top + other.bottom) / 2;
            if (otherCenter < bandTop || otherCenter >= bandBottom) {
                continue;
            }
            if (direction.equalsIgnoreCase(other.text)) {
                directionFound = true;
            }
            if (orderType.equalsIgnoreCase(other.text)) {
                typeFound = true;
            }
            BigDecimal displayed = pendingDisplayedPrice(other.text);
            if (displayed != null && displayed.compareTo(expectedPrice) == 0) {
                priceFound = true;
            }
        }
        return directionFound && typeFound && priceFound;
    }

    // Leftmost icon-sized clickable on the right side of this row. No estimated coordinate.
    private Point leftmostCancelIcon(List<HistoryText> codes, HistoryText code) {
        int listTop = listAreaTopY();
        int footerTop = footerTopY();
        int windowTop = Math.max(listTop, code.top - px(80));
        int windowBottom = footerTop;
        int codeCenter = (code.top + code.bottom) / 2;
        int previousCenter = Integer.MIN_VALUE;
        int nextCenter = Integer.MAX_VALUE;
        for (HistoryText other : codes) {
            if (other.top > code.top && other.top < windowBottom) {
                windowBottom = other.top;
            }
            int center = (other.top + other.bottom) / 2;
            if (center < codeCenter && center > previousCenter) {
                previousCenter = center;
            } else if (center > codeCenter && center < nextCenter) {
                nextCenter = center;
            }
        }
        if (windowBottom <= windowTop) {
            return null;
        }
        int minLeft = driver.manage().window().getSize().getWidth() / 2;
        List<int[]> icons = new ArrayList<>();
        for (WebElement el : clickableRowCandidates()) {
            try {
                int[] box = visibleBox(el);
                if (!pendingCancelIconBox(box, minLeft)) {
                    continue;
                }
                int centerY = (box[1] + box[3]) / 2;
                if (centerY < windowTop || centerY >= windowBottom) {
                    continue;
                }
                int distance = Math.abs(centerY - codeCenter);
                if (previousCenter != Integer.MIN_VALUE && Math.abs(centerY - previousCenter) <= distance) {
                    continue;
                }
                if (nextCenter != Integer.MAX_VALUE && Math.abs(centerY - nextCenter) <= distance) {
                    continue;
                }
                icons.add(box);
            } catch (StaleElementReferenceException ignored) {
            }
        }
        List<int[]> unique = dedupePendingIcons(icons);
        if (unique.isEmpty()) {
            return null;
        }
        int[] cancel = unique.get(0);
        return new Point((cancel[0] + cancel[2]) / 2, (cancel[1] + cancel[3]) / 2);
    }

    private List<int[]> dedupePendingIcons(List<int[]> boxes) {
        List<int[]> unique = new ArrayList<>();
        for (int[] box : boxes) {
            int matchIndex = -1;
            for (int i = 0; i < unique.size(); i++) {
                int[] existing = unique.get(i);
                int existingCenterX = (existing[0] + existing[2]) / 2;
                int centerX = (box[0] + box[2]) / 2;
                int existingCenterY = (existing[1] + existing[3]) / 2;
                int centerY = (box[1] + box[3]) / 2;
                if (Math.abs(centerX - existingCenterX) <= px(16)
                        && Math.abs(centerY - existingCenterY) <= px(16)) {
                    matchIndex = i;
                    break;
                }
            }
            if (matchIndex < 0) {
                unique.add(box);
                continue;
            }
            int[] match = unique.get(matchIndex);
            int matchArea = (match[2] - match[0]) * (match[3] - match[1]);
            int area = (box[2] - box[0]) * (box[3] - box[1]);
            if (area > matchArea) {
                unique.set(matchIndex, box);
            }
        }
        unique.sort(Comparator.comparingInt((int[] box) -> box[0]).thenComparingInt(box -> box[1]));
        return unique;
    }

    private boolean pendingCancelIconBox(int[] box, int minLeft) {
        if (box == null || box[0] < minLeft) {
            return false;
        }
        int width = box[2] - box[0];
        int height = box[3] - box[1];
        return width >= px(12) && width <= px(96) && height >= px(12) && height <= px(96);
    }

    private List<HistoryText> pendingTextsInList(int listTop, int footerTop) {
        List<HistoryText> texts = new ArrayList<>();
        for (HistoryText text : visibleHistoryTexts()) {
            int center = (text.top + text.bottom) / 2;
            if (center >= listTop && center < footerTop) {
                texts.add(text);
            }
        }
        return texts;
    }

    private List<HistoryText> pendingProductCodes(List<HistoryText> texts) {
        List<HistoryText> codes = new ArrayList<>();
        for (HistoryText text : texts) {
            if (historyProductCode(text.text)) {
                codes.add(text);
            }
        }
        codes.sort(Comparator.comparingInt(HistoryText::top));
        return codes;
    }

    private boolean sameHistoryText(HistoryText left, HistoryText right) {
        return left.left == right.left && left.top == right.top
                && left.right == right.right && left.bottom == right.bottom
                && left.text.equals(right.text);
    }

    private String trimmedOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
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

    private BigDecimal pendingDisplayedPrice(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.replace(",", "").trim();
        if (!text.matches("\\d+(\\.\\d+)?")) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
