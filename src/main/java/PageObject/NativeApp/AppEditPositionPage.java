package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BaseTest;
import utils.GetPageElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppEditPositionPage {

    private final AppiumDriver driver;
    private final MobileAbstractComponents abs;
    private final GetPageElement getPageElement;
    public static String stopLossPrice;
    public static String takeProfitPrice;

    public static void resetCapturedOrderValues() {
        stopLossPrice = null;
        takeProfitPrice = null;
    }

    public AppEditPositionPage(AppiumDriver driver) {
        this.driver = driver;
        abs = new MobileAbstractComponents(driver);
        this.getPageElement = new GetPageElement(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(className = "android.widget.EditText")
    List<WebElement> inputFields;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[2]")
    WebElement stopLossPlusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[1]")
    WebElement stopLossMinusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[5]")
    WebElement takeProfitPlusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[4]")
    WebElement takeProfitMinusBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[3]")
    WebElement stopLossClearBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.view.ViewGroup[6]")
    WebElement takeProfitClearBtnAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.widget.EditText[1]")
    WebElement stopLossTextFieldAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.widget.EditText[2]")
    WebElement takeProfitTextFieldAos;

    @FindBy(className = "android.widget.TextView")
    List<WebElement> textMessages;

    @FindBy(xpath = "(//android.widget.TextView[@text=\"Edit Position\"])[1]")
    WebElement headerAos;

    @FindBy(xpath = "//android.view.ViewGroup[@resource-id=\"RNE__Overlay\"]/android.view.ViewGroup[13]")
    WebElement closeBtnAos;


    public String getDisplayedValue(String label, String symbolDecimal) {
        waitForEditPositionReady();
        if ("Product".equalsIgnoreCase(label)) {
            String productCode = displayedProductCode();
            if (productCode == null || productCode.isBlank()) {
                throw new NoSuchElementException("Could not find value on Edit Position for label: Product");
            }
            return productCode;
        }
        String uiLabel = getPageElement.mapUiLabel(label);
        String rawValue = getPageElement.readLabelValueFast(uiLabel);
        if ((rawValue == null || rawValue.isBlank()) && isVolumeLabel(label)) {
            rawValue = getPageElement.readLabelValueFast("Lots");
            if (rawValue != null && !rawValue.isBlank()) {
                uiLabel = "Lots";
            }
        }
        if (rawValue == null || rawValue.isBlank()) {
            throw new NoSuchElementException("Could not find value on Edit Position for label: " + uiLabel);
        }
        return getPageElement.normalizeByLabel(label, rawValue.trim(), symbolDecimal);
    }

    // Header shows the mapped product name with the trade symbol on the next line in the same column.
    public void assertTradeSymbolUnderProductName() {
        if (!(driver instanceof AndroidDriver)) {
            throw new AssertionError("Edit Position trade symbol placement is implemented for Android only");
        }
        waitForEditPositionReady();
        String symbol = AppMarketsPage.tradeSymbol == null ? "" : AppMarketsPage.tradeSymbol.trim();
        String productName = abs.getProductName(symbol);
        if (!mappedProductName(symbol, productName)) {
            throw new AssertionError("Product name was not mapped for trade symbol [" + symbol + "]");
        }
        ScreenText placed;
        try {
            placed = new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> symbolUnderProductName(symbol, productName));
        } catch (TimeoutException e) {
            placed = null;
        }
        if (placed == null) {
            List<ScreenText> titles = exactTexts("Edit Position");
            if (editPositionTitle(titles) == null) {
                throw new AssertionError("Edit Position header was not visible. Title nodes: " + titles);
            }
            throw new AssertionError("Trade symbol [" + symbol + "] was not underneath product name ["
                    + productName + "] on the edit position page");
        }
        getPageElement.logInfo("Edit Position shows " + productName + " above " + symbol
                + " at " + placed.left + "," + placed.top);
    }

    // Edit Position has no Product label. The code is the symbol line under the product name.
    private String displayedProductCode() {
        String symbol = AppMarketsPage.tradeSymbol == null ? "" : AppMarketsPage.tradeSymbol.trim();
        String productName = abs.getProductName(symbol);
        if (!mappedProductName(symbol, productName)) {
            return null;
        }
        ScreenText placed = symbolUnderProductName(symbol, productName);
        return placed == null ? null : placed.text();
    }

    private boolean mappedProductName(String symbol, String productName) {
        return !symbol.isBlank()
                && productName != null
                && !productName.isBlank()
                && !"symbol not found".equalsIgnoreCase(productName)
                && !productName.equalsIgnoreCase(symbol);
    }

    private ScreenText symbolUnderProductName(String symbol, String productName) {
        ScreenText title = editPositionTitle(exactTexts("Edit Position"));
        if (title == null) {
            return null;
        }
        int headerBottom = (int) (driver.manage().window().getSize().getHeight() * 0.45);
        List<ScreenText> names = exactTexts(productName);
        List<ScreenText> symbols = exactTexts(symbol);
        ScreenText bestName = null;
        ScreenText bestSymbol = null;
        int bestGap = Integer.MAX_VALUE;
        for (ScreenText name : names) {
            for (ScreenText code : symbols) {
                if (name.top >= headerBottom || code.top >= headerBottom) {
                    continue;
                }
                int titleTolerance = Math.max(1, title.height() / 8);
                if (name.top < title.bottom - titleTolerance) {
                    continue;
                }
                if (contains(name, code) || contains(code, name) || !sameColumn(name, code)) {
                    continue;
                }
                if (code.centerY() <= name.centerY()) {
                    continue;
                }
                int gap = code.top - name.bottom;
                int lineHeight = Math.max(name.height(), code.height());
                int gapTolerance = Math.max(1, lineHeight / 8);
                if (gap < -gapTolerance || gap > lineHeight) {
                    continue;
                }
                if (gap < bestGap || (gap == bestGap && bestName != null && name.top < bestName.top)) {
                    bestGap = gap;
                    bestName = name;
                    bestSymbol = code;
                }
            }
        }
        return bestSymbol == null ? null : bestSymbol;
    }

    // Full-width header titles stay in the top band. The bottom submit control is below that band.
    private ScreenText editPositionTitle(List<ScreenText> titles) {
        Dimension window = driver.manage().window().getSize();
        int maxHeaderY = (int) (window.getHeight() * 0.45);
        int topBand = (int) (window.getHeight() * 0.12);
        ScreenText best = null;
        for (ScreenText title : titles) {
            if (title.top >= maxHeaderY) {
                continue;
            }
            if (title.height() > 220 && title.top >= topBand) {
                continue;
            }
            if (best == null || title.height() < best.height()) {
                best = title;
            }
        }
        return best;
    }

    private List<ScreenText> exactTexts(String expected) {
        List<ScreenText> found = new ArrayList<>();
        String token = expected.replace("\"", "");
        By locator = By.xpath("//*[@text=\"" + token + "\" or @content-desc=\"" + token + "\"]");
        for (WebElement element : driver.findElements(locator)) {
            try {
                String text = exactNodeText(element, expected);
                if (text == null) {
                    continue;
                }
                int[] box = nodeBounds(element);
                if (box == null) {
                    continue;
                }
                ScreenText node = new ScreenText(text.trim(), box[0], box[1], box[2], box[3]);
                if (!alreadyCollected(found, node)) {
                    found.add(node);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return found;
    }

    private String exactNodeText(WebElement element, String expected) {
        String textAttr = elementAttribute(element, "text");
        String descAttr = elementAttribute(element, "content-desc");
        if (textAttr != null && textAttr.trim().equalsIgnoreCase(expected)) {
            return textAttr.trim();
        }
        if (descAttr != null && descAttr.trim().equalsIgnoreCase(expected)) {
            return descAttr.trim();
        }
        try {
            String visible = element.getText();
            if (visible != null && visible.trim().equalsIgnoreCase(expected)) {
                return visible.trim();
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private int[] nodeBounds(WebElement element) {
        int[] box = parseBounds(elementAttribute(element, "bounds"));
        if (box != null && box[2] > box[0] && box[3] > box[1]) {
            return box;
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

    private boolean alreadyCollected(List<ScreenText> found, ScreenText node) {
        for (ScreenText existing : found) {
            if (existing.left == node.left && existing.top == node.top
                    && existing.right == node.right && existing.bottom == node.bottom) {
                return true;
            }
        }
        return false;
    }

    private boolean contains(ScreenText outer, ScreenText inner) {
        boolean covers = outer.left <= inner.left && outer.top <= inner.top
                && outer.right >= inner.right && outer.bottom >= inner.bottom;
        return covers && (outer.height() > inner.height() || outer.width() > inner.width());
    }

    private boolean sameColumn(ScreenText name, ScreenText code) {
        int overlap = Math.min(name.right, code.right) - Math.max(name.left, code.left);
        if (overlap <= 0) {
            return false;
        }
        boolean centerInsideName = code.centerX() >= name.left && code.centerX() <= name.right;
        int narrower = Math.min(name.width(), code.width());
        return centerInsideName || overlap * 2 >= narrower;
    }

    private boolean isVolumeLabel(String label) {
        return "Volume".equals(label) || "Qty".equals(label) || "Lots".equals(label);
    }

    private void waitForEditPositionReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !d.findElements(By.xpath(
                            "//*[@text='Edit Position' or @content-desc='Edit Position']"
                    )).isEmpty());
        } catch (TimeoutException ignored) {
        }
    }

    public String getInputFieldValue(String inputFieldName) {
        if (driver instanceof AndroidDriver) {
            return priceField(inputFieldName).getText();
        }
        return inputFieldName;
    }

    public void adjustPrice(String ctaBtn, String priceType) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        hideAndroidKeyboard();
        revealPriceRow(priceType);
        Point point = priceStepperPoint(priceType, ctaBtn);
        getPageElement.logInfo("Tapping " + ctaBtn + " on " + priceType + " at " + point.getX() + "," + point.getY());
        abs.tapAt(point.getX(), point.getY());
    }

    private Point priceStepperPoint(String fieldName, String ctaBtn) {
        WebElement field = priceField(fieldName);
        int[] fieldBounds = parseBounds(elementAttribute(field, "bounds"));
        if (fieldBounds == null) {
            throw new NoSuchElementException("Could not read bounds for " + fieldName);
        }
        int fieldCenterY = (fieldBounds[1] + fieldBounds[3]) / 2;
        int fieldLeft = fieldBounds[0];
        int fieldRight = fieldBounds[2];
        // EIEHK is [minus] [field] [plus] [clear]. EBL_MT5 is [minus] [field] [clear] [plus].
        // EGM draws plus and clear over the field's right edge. The outer control is clear.
        List<StepperIcon> icons = isEgm()
                ? egmStepperIcons(fieldCenterY)
                : compactControlsOnRow(fieldCenterY);
        StepperIcon minus = minusIcon(icons, fieldLeft);
        StepperIcon plus = isEgm()
                ? egmPlusIcon(icons, fieldLeft, fieldRight)
                : plusIcon(icons, fieldRight);
        StepperIcon clear = isEgm()
                ? egmClearIcon(icons, fieldLeft, fieldRight, plus)
                : clearIcon(icons, fieldRight, plus);
        String action = normalizeStepperAction(ctaBtn);
        if ("plus".equals(action)) {
            if (plus != null) {
                return isEgm() ? controlCenter(plus.bounds) : insetControlCenter(plus.bounds, "plus");
            }
            Dimension window = driver.manage().window().getSize();
            int plusX = isEgm()
                    ? egmPlusFallbackX(fieldLeft, fieldRight, window.getWidth())
                    : Math.min(window.getWidth() - 24, fieldRight + 70);
            return new Point(plusX, fieldCenterY);
        }
        if ("minus".equals(action)) {
            if (minus != null) {
                return isEgm() ? controlCenter(minus.bounds) : insetControlCenter(minus.bounds, "minus");
            }
            return new Point(Math.max(8, fieldLeft - 48), fieldCenterY);
        }
        if ("clear".equals(action)) {
            if (clear != null) {
                return isEgm() ? controlCenter(clear.bounds) : insetControlCenter(clear.bounds, "clear");
            }
            return new Point(fieldRight + 28, fieldCenterY);
        }
        throw new IllegalArgumentException("Unsupported stepper button: " + ctaBtn);
    }

    private String normalizeStepperAction(String ctaBtn) {
        if (ctaBtn == null || ctaBtn.isBlank()) {
            throw new IllegalArgumentException("Stepper button was empty");
        }
        String text = ctaBtn.trim();
        if (text.equals("+") || text.equalsIgnoreCase("plus")) {
            return "plus";
        }
        if (text.equals("-") || text.equalsIgnoreCase("minus")) {
            return "minus";
        }
        if (text.equals("✕") || text.equals("×") || text.equalsIgnoreCase("x")
                || text.equals("?") || text.equalsIgnoreCase("clear")) {
            return "clear";
        }
        return text.toLowerCase(Locale.ROOT);
    }

    private List<StepperIcon> compactControlsOnRow(int rowCenterY) {
        List<StepperIcon> found = new ArrayList<>();
        List<By> locators = List.of(
                By.xpath("//android.widget.ScrollView//android.view.ViewGroup[@clickable='true']"),
                By.xpath("//android.view.ViewGroup[@clickable='true']")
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
                    if (width < 32 || width > 120 || height < 32 || height > 120) {
                        continue;
                    }
                    int centerY = (bounds[1] + bounds[3]) / 2;
                    if (Math.abs(centerY - rowCenterY) > 72) {
                        continue;
                    }
                    if (alreadyHasSimilarControl(found, bounds)) {
                        continue;
                    }
                    found.add(new StepperIcon(bounds, el));
                } catch (StaleElementReferenceException ignored) {
                }
            }
            if (!found.isEmpty()) {
                break;
            }
        }
        found.sort(Comparator.comparingInt(icon -> icon.bounds[0]));
        return found;
    }

    private StepperIcon minusIcon(List<StepperIcon> icons, int fieldLeft) {
        StepperIcon glyph = null;
        StepperIcon closest = null;
        for (StepperIcon icon : icons) {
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

    private StepperIcon plusIcon(List<StepperIcon> icons, int fieldRight) {
        List<StepperIcon> right = iconsRightOf(icons, fieldRight);
        for (StepperIcon icon : right) {
            if ("plus".equals(icon.glyphKind())) {
                return icon;
            }
        }
        if (right.size() >= 2) {
            return largerIcon(right);
        }
        return right.isEmpty() ? null : right.getFirst();
    }

    private StepperIcon clearIcon(List<StepperIcon> icons, int fieldRight, StepperIcon plus) {
        List<StepperIcon> right = iconsRightOf(icons, fieldRight);
        for (StepperIcon icon : right) {
            if ("clear".equals(icon.glyphKind())) {
                return icon;
            }
        }
        if (right.size() >= 2) {
            StepperIcon smaller = smallerIcon(right);
            if (plus == null || smaller.centerX() != plus.centerX()) {
                return smaller;
            }
        }
        return null;
    }

    private boolean isEgm() {
        return "EGM".equalsIgnoreCase(BaseTest.productEntity);
    }

    private Point controlCenter(int[] bounds) {
        return new Point((bounds[0] + bounds[2]) / 2, (bounds[1] + bounds[3]) / 2);
    }

    // When the field reaches the screen edge, plus sits inside the right side of the field.
    private int egmPlusFallbackX(int fieldLeft, int fieldRight, int windowWidth) {
        if (fieldRight >= windowWidth - 48) {
            return Math.max(fieldLeft + 24, fieldRight - 88);
        }
        return Math.min(windowWidth - 24, fieldRight + 36);
    }

    private List<StepperIcon> egmStepperIcons(int rowCenterY) {
        List<StepperIcon> found = new ArrayList<>();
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
                    found.add(new StepperIcon(bounds, el));
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        found.sort(Comparator.comparingInt(icon -> icon.bounds[0]));
        return found;
    }

    private StepperIcon egmPlusIcon(List<StepperIcon> icons, int fieldLeft, int fieldRight) {
        List<StepperIcon> candidates = egmActionCandidates(icons, fieldLeft, fieldRight);
        if (candidates.isEmpty()) {
            return null;
        }
        if (candidates.size() == 1 && !"plus".equals(candidates.getFirst().glyphKind())) {
            getPageElement.logInfo("EGM left the unlabeled single stepper to the field-side fallback at "
                    + candidates.getFirst().centerX() + "," + candidates.getFirst().centerY());
            return null;
        }
        // Plus sits beside the value. A wide parent can start further left and still center on clear.
        StepperIcon plus = candidates.getFirst();
        for (StepperIcon icon : candidates) {
            if (icon.centerX() < plus.centerX()) {
                plus = icon;
            }
        }
        getPageElement.logInfo("EGM plus uses the stepper nearest the field at "
                + plus.centerX() + "," + plus.centerY()
                + " among " + candidates.size());
        return plus;
    }

    private List<StepperIcon> egmActionCandidates(List<StepperIcon> icons, int fieldLeft, int fieldRight) {
        // EGM draws the buttons over the field's right edge, so a strict "right of field" check misses plus.
        int minCenterX = fieldRight - 168;
        List<StepperIcon> candidates = new ArrayList<>();
        for (StepperIcon icon : icons) {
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

    private StepperIcon egmClearIcon(List<StepperIcon> icons, int fieldLeft, int fieldRight, StepperIcon plus) {
        StepperIcon clear = null;
        int minCenterX = fieldRight - 168;
        for (StepperIcon icon : icons) {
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

    private List<StepperIcon> iconsRightOf(List<StepperIcon> icons, int fieldRight) {
        List<StepperIcon> right = new ArrayList<>();
        for (StepperIcon icon : icons) {
            if (icon.centerX() > fieldRight) {
                right.add(icon);
            }
        }
        return right;
    }

    private StepperIcon largerIcon(List<StepperIcon> icons) {
        StepperIcon best = icons.getFirst();
        for (StepperIcon icon : icons) {
            if (icon.area() > best.area()) {
                best = icon;
            }
        }
        return best;
    }

    private StepperIcon smallerIcon(List<StepperIcon> icons) {
        StepperIcon best = icons.getFirst();
        for (StepperIcon icon : icons) {
            if (icon.area() < best.area()) {
                best = icon;
            }
        }
        return best;
    }

    private Point insetControlCenter(int[] bounds, String action) {
        int centerY = (bounds[1] + bounds[3]) / 2;
        int width = bounds[2] - bounds[0];
        int x = switch (action) {
            case "plus" -> bounds[0] + Math.max((width * 2) / 3, width / 2);
            case "minus" -> bounds[0] + Math.min(width / 3, Math.max(12, width / 2));
            default -> (bounds[0] + bounds[2]) / 2;
        };
        return new Point(x, centerY);
    }

    private void revealPriceRow(String fieldName) {
        Dimension window = driver.manage().window().getSize();
        int minY = (int) (window.getHeight() * 0.18);
        int maxY = (int) (window.getHeight() * 0.72);
        for (int swipe = 0; swipe < 3; swipe++) {
            try {
                WebElement label = findDedicatedPriceLabel(fieldName);
                if (label == null) {
                    abs.swipeUp(driver);
                    continue;
                }
                int y = labelCenterY(label);
                if (y >= minY && y <= maxY) {
                    return;
                }
                if (y > maxY) {
                    abs.swipeUp(driver);
                }
            } catch (RuntimeException e) {
                abs.swipeUp(driver);
            }
        }
    }

    private void hideAndroidKeyboard() {
        abs.dismissAndroidKeyboardSafely();
    }

    private boolean alreadyHasSimilarControl(List<StepperIcon> found, int[] bounds) {
        int centerX = (bounds[0] + bounds[2]) / 2;
        int centerY = (bounds[1] + bounds[3]) / 2;
        for (StepperIcon existing : found) {
            if (Math.abs(existing.centerX() - centerX) <= 12
                    && Math.abs(existing.centerY() - centerY) <= 12) {
                return true;
            }
        }
        return false;
    }

    private static final class StepperIcon {
        private final int[] bounds;
        private final WebElement element;

        private StepperIcon(int[] bounds, WebElement element) {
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
            // Unlabeled clear stays a small mark. Plus already returned when both bars are present.
            for (int[] box : paths) {
                int width = box[2] - box[0];
                int height = box[3] - box[1];
                if (width <= 28 && height <= 28) {
                    return "clear";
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
                    int[] box = parseBoundsStatic(elementBounds(path));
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

        private static int[] parseBoundsStatic(String bounds) {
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

    public void fillInTextField(String textFieldName, String direction, String decimal, int priceDifVal) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        // Float sums such as 45.439 + 25 become 70.438995. Type the rounded decimal, not the raw sum.
        String enterPrice;
        switch (textFieldName) {
            case "Stop Loss" -> {
                float adjusted = direction.equalsIgnoreCase("BUY")
                        ? Float.parseFloat(getStopLossPrice(direction, decimal)) - priceDifVal
                        : Float.parseFloat(getStopLossPrice(direction, decimal)) + priceDifVal;
                enterPrice = abs.normalizePriceToDecimals(String.valueOf(adjusted), decimal);
                stopLossPrice = enterPrice;
            }
            case "Take Profit" -> {
                float adjusted = direction.equalsIgnoreCase("BUY")
                        ? Float.parseFloat(getTakeProfitPrice(direction, decimal)) + priceDifVal
                        : Float.parseFloat(getTakeProfitPrice(direction, decimal)) - priceDifVal;
                enterPrice = abs.normalizePriceToDecimals(String.valueOf(adjusted), decimal);
                takeProfitPrice = enterPrice;
            }
            default -> throw new IllegalStateException("Unexpected value: " + textFieldName);
        }
        typeIntoPriceField(textFieldName, enterPrice);
    }

    private void typeIntoPriceField(String textFieldName, String enterPrice) {
        WebElement field = priceField(textFieldName);
        try {
            field.clear();
        } catch (Exception ignored) {
            abs.tapElement(field);
        }
        field = priceField(textFieldName);
        abs.typeWithAndroidKeys((AndroidDriver) driver, field, enterPrice);
    }

    private WebElement priceField(String priceType) {
        abs.waitUntilElementVisible(By.xpath("//*[@text='Edit Position' or @content-desc='Edit Position']"));
        WebElement label = priceLabel(priceType);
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
            if (verticalGap < -20) {
                continue;
            }
            int score = Math.abs(verticalGap) * 100 + Math.abs(fieldBounds[0] - labelBounds[0]);
            if (score < bestScore) {
                bestScore = score;
                closest = field;
            }
        }

        if (closest == null) {
            throw new NoSuchElementException("Could not find EditText for price type: " + priceType);
        }
        return closest;
    }

    private WebElement priceLabel(String priceType) {
        priceLabelToken(priceType);
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(50))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> findDedicatedPriceLabel(priceType));
        } catch (TimeoutException e) {
            throw new NoSuchElementException("Could not find field label for price type: " + priceType, e);
        }
    }

    // EBL_MT5 and EIEHK keep the TextView text label. EGM puts the same label on content-desc.
    private WebElement findDedicatedPriceLabel(String priceType) {
        String labelToken = priceLabelToken(priceType);
        WebElement textMatch = null;
        for (WebElement el : driver.findElements(
                By.xpath("//android.widget.TextView[contains(@text,\"" + labelToken + "\")]"))) {
            if (isDedicatedPriceLabel(visibleLabelText(el), priceType)) {
                textMatch = el;
            }
        }
        if (textMatch != null) {
            return textMatch;
        }
        WebElement described = null;
        for (WebElement el : driver.findElements(By.xpath(
                "//*[contains(@text,\"" + labelToken + "\") or contains(@content-desc,\"" + labelToken + "\")]"))) {
            // getText() can be the field value while EGM keeps the name on content-desc.
            if (isDedicatedPriceLabel(safeText(el), priceType)
                    || isDedicatedPriceLabel(elementAttribute(el, "content-desc"), priceType)) {
                described = el;
            }
        }
        return described;
    }

    private String priceLabelToken(String priceType) {
        return switch (priceType) {
            case "Stop Loss" -> "Stop Loss";
            case "Take Profit" -> "Take Profit";
            default -> throw new IllegalStateException("Unexpected value: " + priceType);
        };
    }

    private boolean isDedicatedPriceLabel(String text, String priceType) {
        if (text == null || text.isBlank() || !text.contains(priceLabelToken(priceType))) {
            return false;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (text.contains("&") || lower.contains(" and ") || text.contains("/")) {
            return false;
        }
        String otherField = "Stop Loss".equals(priceType) ? "Take Profit" : "Stop Loss";
        return !text.contains(otherField);
    }

    private String visibleLabelText(WebElement element) {
        String text = safeText(element);
        if (!text.isBlank()) {
            return text;
        }
        String desc = elementAttribute(element, "content-desc");
        return desc == null ? "" : desc.trim();
    }

    private String safeText(WebElement element) {
        try {
            String text = element.getText();
            return text == null ? "" : text.trim();
        } catch (StaleElementReferenceException e) {
            return "";
        }
    }

    private int labelCenterY(WebElement label) {
        int[] box = parseBounds(elementAttribute(label, "bounds"));
        if (box != null) {
            return (box[1] + box[3]) / 2;
        }
        return label.getLocation().getY();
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
        String price = switch (direction) {
            case "BUY" -> editConstraintPrice(
                    "Stop Loss", "\u2264", "<=",
                    "//android.widget.TextView[contains(@text,\"Stop Loss (\u2264\")]");
            case "SELL" -> editConstraintPrice(
                    "Stop Loss", "\u2265", ">=",
                    "//android.widget.TextView[contains(@text,\"Stop Loss (\u2265\")]");
            default -> "";
        };
        String formattedPrice = abs.normalizePriceToDecimals(price, symbolDecimal);
        stopLossPrice = formattedPrice;
        return formattedPrice;
    }

    public String getTakeProfitPrice(String direction, String symbolDecimal) {
        String price = switch (direction) {
            case "BUY" -> editConstraintPrice(
                    "Take Profit", "\u2265", ">=",
                    "//android.widget.TextView[contains(@text,\"Take Profit (\u2265\")]");
            case "SELL" -> editConstraintPrice(
                    "Take Profit", "\u2264", "<=",
                    "//android.widget.TextView[contains(@text,\"Take Profit (\u2264\")]");
            default -> "";
        };
        String formattedPrice = abs.normalizePriceToDecimals(price, symbolDecimal);
        takeProfitPrice = formattedPrice;
        return formattedPrice;
    }

    // The TextView xpath is the EBL_MT5 / EIEHK label. EGM keeps the threshold on content-desc.
    private String editConstraintPrice(String fieldName, String sign, String altSign, String legacyXpath) {
        String legacy = legacyParentheticalPrice(legacyXpath, sign);
        if (legacy != null) {
            return legacy;
        }
        revealPriceRow(fieldName);
        WebElement label = priceLabel(fieldName);
        String combined = constraintNodeText(label) + " " + nearbyConstraintText(label);
        String price = extractConstraintNumber(combined, sign, altSign);
        if (price == null) {
            throw new NoSuchElementException(
                    "Could not read " + fieldName + " constraint from: " + combined);
        }
        getPageElement.logInfo("Read edit-position " + fieldName + " constraint price: " + price);
        return price;
    }

    private String legacyParentheticalPrice(String xpath, String sign) {
        List<WebElement> matches = driver.findElements(By.xpath(xpath));
        if (matches.isEmpty()) {
            return null;
        }
        String raw = matches.getFirst().getText();
        return Float.toString(Float.parseFloat(raw.split(sign)[1].trim().split("\\)")[0]));
    }

    private String nearbyConstraintText(WebElement label) {
        int[] labelBounds = parseBounds(elementAttribute(label, "bounds"));
        if (labelBounds == null) {
            return "";
        }
        int gap = 48;
        StringBuilder extra = new StringBuilder();
        int labelCenterY = (labelBounds[1] + labelBounds[3]) / 2;
        appendNearbyConstraintText(extra, labelBounds, labelCenterY, gap, By.className("android.widget.TextView"));
        appendNearbyConstraintText(extra, labelBounds, labelCenterY, gap, By.className("android.widget.EditText"));
        return extra.toString();
    }

    private void appendNearbyConstraintText(
            StringBuilder extra, int[] labelBounds, int labelCenterY, int gap, By locator) {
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
        appendNodeText(combined, visibleLabelText(element));
        appendNodeText(combined, elementAttribute(element, "text"));
        appendNodeText(combined, elementAttribute(element, "content-desc"));
        appendNodeText(combined, elementAttribute(element, "hint"));
        return combined.toString();
    }

    private void appendNodeText(StringBuilder combined, String value) {
        if (value == null || value.isBlank() || "null".equalsIgnoreCase(value)) {
            return;
        }
        combined.append(' ').append(value.trim());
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
        String afterSign = firstConstraintDigits(
                normalized.substring(Math.min(normalized.length(), idx + matchedToken.length())));
        if (afterSign != null) {
            return afterSign;
        }
        return lastConstraintDigits(normalized.substring(0, idx));
    }

    private String firstConstraintDigits(String text) {
        Matcher matcher = Pattern.compile("((?:\\d+[\\s,]*)+(?:[.,]\\d+)?)").matcher(text);
        if (!matcher.find()) {
            return null;
        }
        return matcher.group(1).replace(",", "").replace(" ", "");
    }

    private String lastConstraintDigits(String text) {
        Matcher matcher = Pattern.compile("((?:\\d+[\\s,]*)+(?:[.,]\\d+)?)").matcher(text);
        String last = null;
        while (matcher.find()) {
            last = matcher.group(1);
        }
        return last == null ? null : last.replace(",", "").replace(" ", "");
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

    public String getValidationValue(String label) {
        return switch (label) {
            case "Stop Loss Price", "Stop Loss" -> stopLossPrice;
            case "Take Profit Price", "Take Profit" -> takeProfitPrice;
            case "Direction" -> AppTradeView.selectedDirection;
            default -> null;
        };
    }

    public void tapsButton(String buttonName) {
        if (!(driver instanceof AndroidDriver)) {
            return;
        }
        // Keyboard covers the pinned submit bar after typing Stop Loss / Take Profit.
        hideAndroidKeyboard();
        TimeoutException lastError = null;
        for (By locator : submitButtonLocators(buttonName)) {
            try {
                // Header title is also "Edit Position"; tap the bottom-most control (the submit CTA).
                abs.tapBottomMost(locator, 10);
                System.out.println("Tapped edit-position page button: " + buttonName);
                return;
            } catch (TimeoutException e) {
                lastError = e;
            }
        }
        throw lastError != null
                ? lastError
                : new TimeoutException("Button was not visible on Edit Position: " + buttonName);
    }

    private List<By> submitButtonLocators(String buttonName) {
        return List.of(
                By.xpath("//*[@clickable='true' and @content-desc='" + buttonName + "']"),
                By.xpath("//android.view.ViewGroup[@clickable='true' and @content-desc='" + buttonName + "']"),
                By.xpath("//android.widget.TextView[@text='" + buttonName
                        + "']/parent::android.view.ViewGroup[@clickable='true']"),
                By.xpath("//*[@text='" + buttonName + "' or @content-desc='" + buttonName + "']")
        );
    }

    public boolean getTextMessage(String messageContent) {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        By error = By.xpath(
                "//*[@text='" + messageContent + "' or @content-desc='" + messageContent + "'"
                        + " or contains(@text,'" + messageContent + "')"
                        + " or contains(@content-desc,'" + messageContent + "')]");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        for (WebElement ele : d.findElements(error)) {
                            try {
                                String text = ele.getText();
                                String desc = elementAttribute(ele, "content-desc");
                                if (text != null && text.toLowerCase(Locale.ROOT)
                                        .contains(messageContent.toLowerCase(Locale.ROOT))) {
                                    return true;
                                }
                                if (desc != null && desc.toLowerCase(Locale.ROOT)
                                        .contains(messageContent.toLowerCase(Locale.ROOT))) {
                                    return true;
                                }
                            } catch (StaleElementReferenceException ignored) {
                            }
                        }
                        return false;
                    });
            hideAndroidKeyboard();
            return true;
        } catch (TimeoutException e) {
            hideAndroidKeyboard();
            return false;
        }
    }

    public boolean getHeader() {
        if (!(driver instanceof AndroidDriver)) {
            return false;
        }
        try {
            return waitForEditPositionHeader() != null;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getHeaderText() {
        WebElement header = waitForEditPositionHeader();
        if (header == null) {
            return "";
        }
        String text = header.getText();
        if (text == null || text.trim().isEmpty()) {
            text = elementAttribute(header, "text");
        }
        if (text == null || text.trim().isEmpty()) {
            text = elementAttribute(header, "content-desc");
        }
        return text == null ? "" : text.trim();
    }

    private WebElement waitForEditPositionHeader() {
        if (!(driver instanceof AndroidDriver)) {
            return null;
        }
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.ignoring(StaleElementReferenceException.class);
        return wait.until(d -> visibleEditPositionHeader());
    }

    private WebElement visibleEditPositionHeader() {
        return firstPageTitle("Edit Position");
    }

    private WebElement firstPageTitle(String title) {
        Dimension window = driver.manage().window().getSize();
        int maxHeaderY = (int) (window.getHeight() * 0.45);
        int maxHeaderWidth = (int) (window.getWidth() * 0.75);
        WebElement compact = null;
        WebElement any = null;
        int bestCompactY = Integer.MAX_VALUE;
        int bestAnyY = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@text='" + title + "' or @content-desc='" + title + "' or contains(@text,'" + title + "')]"
        ))) {
            try {
                String text = firstNonBlank(
                        el.getText(),
                        elementAttribute(el, "text"),
                        elementAttribute(el, "content-desc")
                );
                if (text == null || !text.trim().equals(title)) {
                    continue;
                }
                int[] box = parseBounds(elementAttribute(el, "bounds"));
                int top = box == null ? Integer.MAX_VALUE / 2 : box[1];
                int width = box == null ? 0 : box[2] - box[0];
                int height = box == null ? 0 : box[3] - box[1];
                if (top < bestAnyY) {
                    bestAnyY = top;
                    any = el;
                }
                if (box != null && top <= maxHeaderY && width <= maxHeaderWidth && height <= 140) {
                    if (top < bestCompactY) {
                        bestCompactY = top;
                        compact = el;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return compact != null ? compact : any;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private record ScreenText(String text, int left, int top, int right, int bottom) {
        private int centerX() {
            return (left + right) / 2;
        }

        private int centerY() {
            return (top + bottom) / 2;
        }

        private int width() {
            return Math.max(1, right - left);
        }

        private int height() {
            return Math.max(1, bottom - top);
        }
    }

    public void tapButtonOnDialogue(String btnName) {
        if (driver instanceof AndroidDriver) {
            switch (btnName) {
                case "x" -> {
                    abs.waitUntilElementClickable(closeBtnAos);
                    closeBtnAos.click();
                }
            }
        }
    }

}
