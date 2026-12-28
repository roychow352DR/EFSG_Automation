package PageObject.NativeApp;

import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BaseTest;
import utils.GetPageElement;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppPositionDetailsPage {

    private final AppiumDriver driver;
    private final MobileAbstractComponents abs;
    private final GetPageElement getPageElement;

    public AppPositionDetailsPage(AppiumDriver driver) {
        this.driver = driver;
        abs = new MobileAbstractComponents(driver);
        this.getPageElement = new GetPageElement(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    @FindBy(xpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.ViewGroup" +
            "/android.view.ViewGroup[3]/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]" +
            "/android.view.ViewGroup/android.view.ViewGroup/android.widget.TextView")
    WebElement headerAos;

    @FindBy(xpath = "//android.widget.ScrollView/android.view.ViewGroup/android.view.ViewGroup[2]/android.widget.TextView")
    WebElement productAos;

    public String getHeader() {
        if (!(driver instanceof AndroidDriver)) {
            return "";
        }
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> resolvedPositionDetailsTitle());
    }

    private String resolvedPositionDetailsTitle() {
        WebElement header = visiblePositionDetailsHeader();
        if (header != null) {
            String text = firstNonBlank(
                    safeText(header),
                    elementAttribute(header, "text"),
                    elementAttribute(header, "content-desc")
            );
            if (text != null && text.toLowerCase().contains("position detail")) {
                return "Position Details";
            }
        }
        String source = pageSource();
        if (source != null && (source.contains("Position Details") || source.contains("Position Detail"))) {
            return "Position Details";
        }
        if (looksLikePositionDetailsPage()) {
            return "Position Details";
        }
        return null;
    }

    private WebElement visiblePositionDetailsHeader() {
        Dimension window = driver.manage().window().getSize();
        int maxHeaderY = (int) (window.getHeight() * 0.50);
        WebElement compact = null;
        WebElement any = null;
        int bestCompactY = Integer.MAX_VALUE;
        int bestAnyY = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath(
                "//*[@text='Position Details' or @content-desc='Position Details'"
                        + " or @text='Position Detail' or @content-desc='Position Detail'"
                        + " or contains(@text,'Position Detail') or contains(@content-desc,'Position Detail')]"
        ))) {
            try {
                String text = firstNonBlank(
                        safeText(el),
                        elementAttribute(el, "text"),
                        elementAttribute(el, "content-desc")
                );
                if (text == null || !text.toLowerCase().contains("position detail")) {
                    continue;
                }
                Point location = el.getLocation();
                Dimension size = el.getSize();
                int top = location.getY();
                if (top < bestAnyY) {
                    bestAnyY = top;
                    any = el;
                }
                if (top <= maxHeaderY && size.getHeight() <= 180 && top < bestCompactY) {
                    bestCompactY = top;
                    compact = el;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return compact != null ? compact : any;
    }

    private boolean looksLikePositionDetailsPage() {
        boolean hasDirection = hasText("Direction");
        boolean hasOpenPrice = hasText("Open Price");
        boolean hasVolume = hasText("Volume") || hasText("Lots");
        boolean hasPositionId = hasText("Position ID");
        return (hasDirection && hasOpenPrice) || (hasDirection && hasVolume) || hasPositionId;
    }

    private boolean hasText(String value) {
        return !driver.findElements(By.xpath(
                "//*[@text='" + value + "' or contains(@text,'" + value + "')"
                        + " or @content-desc='" + value + "' or contains(@content-desc,'" + value + "')]"
        )).isEmpty();
    }

    private String pageSource() {
        try {
            return driver.getPageSource();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String safeText(WebElement element) {
        try {
            String text = element.getText();
            return text == null || text.isBlank() ? null : text.trim();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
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


    public String getDetailValue(String label) {
        ensurePositionDetailsSnapshot(requiresContractInputs(label));
        String egmPriceLabel = egmPriceLabel(label);
        String uiLabel = egmPriceLabel != null ? egmPriceLabel : getPageElement.mapPositionDetailsLabel(label);
        String rawValue = egmPriceLabel != null
                ? readEgmPrice(getPageElement.cachedPageSource(), egmPriceLabel)
                : getPageElement.readLabelValueFast(uiLabel);
        if (rawValue == null || rawValue.isBlank()) {
            throw new NoSuchElementException("Could not find value on Position Details for label: " + uiLabel);
        }
        return normalizeDetailValue(label, rawValue);
    }

    // The title can appear before the rows. Cache a dump that already contains
    // Volume or Contract Value so later reads reuse it instead of querying a live tree.
    // Contract value needs Volume and the price row in that same dump.
    private void ensurePositionDetailsSnapshot(boolean contractInputs) {
        if (snapshotReady(getPageElement.cachedPageSource(), contractInputs)) {
            return;
        }
        getPageElement.clearPageSourceCache();
        waitForPositionDetailsTitle();
        prepareDetailsDump();
        getPageElement.capturePageSource();
        long deadline = System.nanoTime() + Duration.ofSeconds(8).toNanos();
        while (!snapshotReady(getPageElement.cachedPageSource(), contractInputs)
                && System.nanoTime() < deadline) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
            getPageElement.capturePageSource();
        }
    }

    // Accept text or content-desc, including singular "Position Detail".
    // Do not require the first @text node to be displayed, and do not treat
    // Direction or Volume on the previous screen as this title.
    private void waitForPositionDetailsTitle() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> positionDetailsTitlePresent());
        } catch (TimeoutException e) {
            throw new TimeoutException("Position Details title was not found within 10 seconds", e);
        }
    }

    private boolean positionDetailsTitlePresent() {
        if (visiblePositionDetailsHeader() != null) {
            return true;
        }
        String source = pageSource();
        return source != null && (source.contains("Position Details") || source.contains("Position Detail"));
    }

    // Match GetPageElement dump settings so the cached source keeps content-desc values.
    private void prepareDetailsDump() {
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
            System.out.println("Could not update accessibility dump settings: " + e.getMessage());
        }
    }

    // Contract Value, price, and Volume have to share one dump. A header-only
    // capture still matches a later Contract Value row and would split the reads.
    private boolean requiresContractInputs(String label) {
        return "Contract Value".equalsIgnoreCase(label)
                || "Open Price".equalsIgnoreCase(label)
                || "Close Price".equalsIgnoreCase(label)
                || "Volume".equalsIgnoreCase(label)
                || "Lots".equalsIgnoreCase(label);
    }

    private boolean snapshotReady(String source, boolean contractInputs) {
        if (source == null || source.isBlank()) {
            return false;
        }
        boolean volume = hasXmlLabel(source, "Volume") || hasXmlLabel(source, "Lots");
        if (contractInputs) {
            if (isEgm()) {
                return volume && (readEgmPrice(source, "Open") != null || readEgmPrice(source, "Close") != null);
            }
            boolean price = hasXmlLabel(source, "Open Price") || hasXmlLabel(source, "Close Price");
            return volume && price;
        }
        return volume || hasXmlLabel(source, "Contract Value");
    }

    private boolean hasXmlLabel(String source, String label) {
        return source.contains("text=\"" + label + "\"")
                || source.contains("content-desc=\"" + label + "\"");
    }

    public String normalizeDetailValue(String label, String rawValue) {
        if (rawValue == null) {
            return null;
        }
        rawValue = rawValue.trim();

        if (label.equalsIgnoreCase("Volume")) {
            return rawValue.replace("Lots", "").trim();
        }

        if (label.equalsIgnoreCase("Initial Margin")) {
            String[] parts = rawValue.split("USD");
            return parts.length > 1 ? parts[1].trim().replace(",", "") : rawValue.replace(",", "");
        }

        if (label.equalsIgnoreCase("Contract Value")) {
            // Quote-currency amounts may use NBSP or NNBSP after the currency code.
            String amount = rawValue.replace('\u00A0', ' ').replace('\u202F', ' ').trim();
            String currency = abs.getQuoteCurrency(AppMarketsPage.tradeSymbol);
            String[] parts = amount.split(currency);
            return parts.length > 1 ? parts[1].trim().replace(",", "") : amount.replace(",", "").trim();
        }

        return rawValue;
    }

    private boolean isEgm() {
        return "EGM".equalsIgnoreCase(BaseTest.productEntity);
    }

    // EGM labels the fill prices Open and Close on Position Details.
    private String egmPriceLabel(String label) {
        if (!isEgm()) {
            return null;
        }
        if ("Open Price".equalsIgnoreCase(label)) {
            return "Open";
        }
        if ("Close Price".equalsIgnoreCase(label)) {
            return "Close";
        }
        return null;
    }

    // Action and Status also show Open or Close as values. Only the label-column node
    // below Contract Value is the price row.
    private String readEgmPrice(String source, String priceLabel) {
        if (source == null || source.isBlank()) {
            return null;
        }
        List<SnapshotNode> nodes = detailsSnapshotNodes(source);
        SnapshotNode anchor = null;
        for (SnapshotNode node : nodes) {
            if ("Contract Value".equals(node.text())) {
                anchor = node;
                break;
            }
        }
        if (anchor == null) {
            return null;
        }
        int columnSlop = Math.max(16, anchor.height() / 2);
        SnapshotNode labelNode = null;
        for (SnapshotNode node : nodes) {
            if (priceLabel.equals(node.text())
                    && node.top() >= anchor.bottom()
                    && Math.abs(node.left() - anchor.left()) <= columnSlop
                    && (labelNode == null || node.top() < labelNode.top())) {
                labelNode = node;
            }
        }
        if (labelNode == null) {
            return null;
        }
        SnapshotNode valueNode = null;
        for (SnapshotNode node : nodes) {
            boolean sameRow = Math.abs(node.centerY() - labelNode.centerY()) <= Math.max(28, labelNode.height() / 2);
            if (sameRow && node.left() >= labelNode.right()
                    && EGM_PRICE.matcher(node.text()).matches()
                    && (valueNode == null || node.left() < valueNode.left())) {
                valueNode = node;
            }
        }
        return valueNode == null ? null : valueNode.text().replace(",", "");
    }

    // Nodes before the details title can belong to the screen underneath.
    private List<SnapshotNode> detailsSnapshotNodes(String source) {
        List<SnapshotNode> nodes = new ArrayList<>();
        int headerIndex = -1;
        Matcher tag = SNAPSHOT_TAG.matcher(source);
        while (tag.find()) {
            String element = tag.group();
            String text = firstNonBlank(snapshotAttribute(element, "text"), snapshotAttribute(element, "content-desc"));
            if (text == null) {
                continue;
            }
            Matcher bounds = SNAPSHOT_BOUNDS.matcher(element);
            if (!bounds.find()) {
                continue;
            }
            SnapshotNode node = new SnapshotNode(text,
                    Integer.parseInt(bounds.group(1)), Integer.parseInt(bounds.group(2)),
                    Integer.parseInt(bounds.group(3)), Integer.parseInt(bounds.group(4)));
            if (node.height() <= 0 || node.right() <= node.left()) {
                continue;
            }
            if (headerIndex < 0 && ("Position Details".equals(text)
                    || "Position Detail".equals(text)
                    || "Open Position Details".equals(text))) {
                headerIndex = nodes.size();
            }
            nodes.add(node);
        }
        return headerIndex < 0 ? List.of() : nodes.subList(headerIndex + 1, nodes.size());
    }

    private String snapshotAttribute(String element, String name) {
        String marker = " " + name + "=\"";
        int start = element.indexOf(marker);
        if (start < 0) {
            return null;
        }
        start += marker.length();
        int end = element.indexOf('"', start);
        return end < 0 ? null : element.substring(start, end);
    }

    private static final Pattern SNAPSHOT_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern SNAPSHOT_BOUNDS = Pattern.compile(" bounds=\"\\[(\\d+),(\\d+)]\\[(\\d+),(\\d+)]\"");
    private static final Pattern EGM_PRICE = Pattern.compile("\\d[\\d,]*(?:\\.\\d+)?");

    private record SnapshotNode(String text, int left, int top, int right, int bottom) {
        int height() {
            return bottom - top;
        }

        int centerY() {
            return top + height() / 2;
        }
    }

    public String getContractValue(int contractSize) {
        ensurePositionDetailsSnapshot(true);
        String priceLabel = historyContractPriceLabel();
        String priceText = getDetailValue(priceLabel);
        String volumeText = getDetailValue("Volume");
        if (priceText == null || volumeText == null) {
            throw new NoSuchElementException(
                    "Could not read " + priceLabel + " or Volume on Position Details");
        }
        BigDecimal price = new BigDecimal(priceText.trim());
        BigDecimal lotSize = new BigDecimal(volumeText.trim());
        BigDecimal contract = BigDecimal.valueOf(contractSize);

        System.out.println("contract price label: " + priceLabel);
        System.out.println("contract price: " + price);
        System.out.println("lot size: " + lotSize);
        System.out.println("contract: " + contract);

        BigDecimal contractValue = price
                .multiply(lotSize).multiply(contract)
                .setScale(2);

        return contractValue.toPlainString();
    }

    // Open history and live open positions use Open Price. Close history uses Close Price.
    private String historyContractPriceLabel() {
        String action = optionalDetailValue("Action");
        if (action != null && action.equalsIgnoreCase("Close")) {
            return "Close Price";
        }
        return "Open Price";
    }

    private String optionalDetailValue(String label) {
        try {
            return getDetailValue(label);
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    public String getDefaultInitialMargin() {
        BigDecimal initialMargin = new BigDecimal(getDetailValue("Initial Margin").trim());
        BigDecimal lotSize = new BigDecimal(getDetailValue("Volume").trim());

        BigDecimal defaultInitialMargin = initialMargin
                .divide(lotSize)
                .setScale(2);

        return defaultInitialMargin.toPlainString();
    }

    public String getValidationValue(String label) {
        return switch (label) {
            // case "Stop Loss Price", "Stop Loss" -> stopLossPrice;
            //  case "Take Profit Price", "Take Profit" -> takeProfitPrice;
            case "Direction" -> AppTradeView.selectedDirection;
            //  case "Volume", "Lots" -> lotSize;
            //  case "Stop Order Price" -> stopOrderPrice;
            //  case "Validity" -> validity;
            //   case "Est. Margin", "Estimated Margin" -> estMargin;
            case "Product" -> AppMarketsPage.tradeSymbol;
            case "Status","Action" -> "Open";
            case "Product Name" -> abs.getProductName(AppMarketsPage.tradeSymbol);
            default -> null;
        };
    }

    // Close-history Action is Close. Product Name comes from the symbol display name.
    // EBL close direction is the opposite side. EIEHK close direction keeps the traded side.
    // Open-history callers keep getValidationValue.
    public String getCloseHistoryValidationValue(String label) {
        if (label == null) {
            return null;
        }
        return switch (label) {
            case "Product" -> AppMarketsPage.tradeSymbol;
            case "Product Name" -> abs.getProductName(AppMarketsPage.tradeSymbol);
            case "Direction" -> closeHistoryDirection();
            case "Action" -> "Close";
            default -> null;
        };
    }

    // EBL history is one row per deal, so a close uses the opposite side.
    // EIEHK keeps the original side. A blank traded side stays blank.
    private String closeHistoryDirection() {
        String openDirection = AppTradeView.selectedDirection == null
                ? ""
                : AppTradeView.selectedDirection.trim().toUpperCase();
        if ("EIEHK".equalsIgnoreCase(BaseTest.productEntity)) {
            return openDirection;
        }
        return switch (openDirection) {
            case "BUY" -> "SELL";
            case "SELL" -> "BUY";
            default -> openDirection;
        };
    }

    public boolean isOpenPositionDateValid(){
        return abs.dateValidator(getDetailValue("Open Position Time"));
    }
}
