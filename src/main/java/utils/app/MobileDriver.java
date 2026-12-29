package utils.app;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import AbstractComponent.MobileAbstractComponents;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.ScreenOrientation;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * MobileDriver class handles the initialization and configuration of mobile automation drivers.
 * It supports both Android and iOS platforms with configurable options and capabilities.
 */
public class MobileDriver {
    private static final String APPIUM_SERVER_URL = "http://127.0.0.1:4723";
    // private static final String APPIUM_JS_PATH = "//usr//local//lib//node_modules//appium//build//lib//main.js";
    private static final String APPIUM_JS_PATH = resolveAppiumJsPath();
    private static final Duration IMPLICIT_WAIT = Duration.ZERO;
    private static final Duration APP_READY_WAIT = Duration.ofSeconds(60);
    private static final Duration ANDROID_FOREGROUND_WAIT = Duration.ofSeconds(15);
    private static final Duration APPIUM_SERVER_READY_WAIT = Duration.ofSeconds(2);
    private static final Duration APPIUM_STATUS_POLL = Duration.ofMillis(200);
    private static final int ANDROID_ADB_TIMEOUT_MS = 180_000;
    private static final Duration ADB_DEVICES_WAIT = Duration.ofSeconds(15);
    private static final Duration XCTRACE_DEVICES_WAIT = Duration.ofSeconds(30);
    private static final Pattern IOS_DEVICE_LINE = Pattern.compile(
            "^(.+?) \\(([^)]+)\\) \\(([0-9A-Fa-f]{8}-[0-9A-Fa-f]{16}|[0-9A-Fa-f]{40})\\)$");
    // Package is entity-specific; the RN launcher class is still CopyMaster MainActivity.
    private static final String ANDROID_LAUNCH_ACTIVITY = "com.mfinance.copymaster.MainActivity";
    private static final Duration WDA_LAUNCH_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration IOS_REAL_DEVICE_WDA_LAUNCH_TIMEOUT = Duration.ofSeconds(120);
    private static final String DEFAULT_XCODE_SIGNING_ID = "Apple Development";
    private static final Duration SIGNING_LOOKUP_WAIT = Duration.ofSeconds(15);
    private static final Pattern CODESIGNING_IDENTITY_LINE = Pattern.compile(
            "^\\s*\\d+\\)\\s+[0-9A-Fa-f]+\\s+\"(Apple Development:[^\"]+)\"\\s*$");
    // private static final Pattern CERTIFICATE_OU = Pattern.compile("(?:^|,)\\s*OU\\s*=\\s*([^,]+)");
    private static final Pattern CERTIFICATE_OU = Pattern.compile("(?:^|[,/])\\s*OU\\s*=\\s*([^,/]+)");
    private static final String UIAUTOMATOR2_SERVER_PACKAGE = "io.appium.uiautomator2.server";
    private static final String UIAUTOMATOR2_SERVER_TEST_PACKAGE = "io.appium.uiautomator2.server.test";
    private static final String IOS_BUNDLE_ID = "com.efsg.eiehktrading.ios.sit";
    private static final String IOS_DEEPLINK = "eunify.eiehk.uat://app/tabDirectory?screen=Tab_Me";

    // Loading indicator locators
    private static final String IOS_LOADING_INDICATOR = "//XCUIElementTypeActivityIndicator";
    private static final String ANDROID_LOADING_INDICATOR = "//android.widget.ProgressBar";

    public static AppiumDriver driver;
    public AppiumDriverLocalService service;
    public static UiAutomator2Options aosOptions;
    public static XCUITestOptions iosOptions;

    /**
     * Waits for the loading indicator to disappear
     * @param driver AppiumDriver instance
     * @param timeout Duration to wait
     * @return true if loading completed, false if timeout
     */
    private boolean waitForLoadingToComplete(AppiumDriver driver, Duration timeout) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, timeout);
            String loadingIndicator = driver instanceof IOSDriver ? IOS_LOADING_INDICATOR : ANDROID_LOADING_INDICATOR;

            try {
                // Wait for loading indicator to be visible (with shorter timeout)
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
                shortWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(loadingIndicator)));

                // Then wait for it to disappear
                wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(loadingIndicator)));
                return true;
            } catch (TimeoutException | NoSuchElementException e) {
                // If loading indicator is not found, app might be already loaded
                return true;
            } catch (WebDriverException e) {
                // Handle connection issues - app might have crashed or connection lost
                System.out.println("Connection issue while checking loading indicator: " + e.getMessage());
                // Don't fail - app might still be usable
                return true;
            }
        } catch (Exception e) {
            // Handle any other exceptions gracefully
            System.out.println("Could not check loading indicator (app may already be ready): " + e.getMessage());
            return true; // Assume app is ready if we can't check
        }
    }

    /**
     * Waits for the app to be ready for interaction
     * @param driver AppiumDriver instance
     */
    private void waitForAppReady(AppiumDriver driver) {
        try {
            // Give the app some time to fully launch
            // We avoid doing any driver operations here that might cause session loss
            System.out.println("Waiting for app to launch...");
            Thread.sleep(5000);

            // Note: We intentionally skip active readiness checks here to avoid session loss.
            // The actual test steps will handle element finding and readiness verification.
            // This approach is safer as it doesn't perform operations that might invalidate the session.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Warning: Interrupted while waiting for app to be ready");
        } catch (Exception e) {
            System.err.println("Warning: Error while waiting for app to be ready: " + e.getMessage());
            // Don't throw exception - app might still be usable even if readiness check fails
        }
    }

    private void activateAndroidApp(AppiumDriver sessionDriver, String androidPackage) {
        if (androidPackage == null || androidPackage.isBlank()) {
            throw new IllegalArgumentException("Cannot activate Android app because the package is empty");
        }
        if (!(sessionDriver instanceof InteractsWithApps apps)) {
            throw new IllegalStateException("Android driver cannot activate " + androidPackage);
        }
        System.out.println("Activating Android app: " + androidPackage);
        apps.activateApp(androidPackage);
    }

    private boolean isRecoverableSessionError(Throwable error) {
        String message = String.valueOf(error.getMessage()).toLowerCase(Locale.ROOT);
        if (message.contains("socket hang up")
                || message.contains("could not proxy")
                || message.contains("cannot be proxied")
                || message.contains("instrumentation process is not running")
                || message.contains("instrumentation process cannot be initialized")
                || message.contains("cannot start the")
                || message.contains("not in the foreground")) {
            return true;
        }
        Throwable cause = error.getCause();
        return cause != null && cause != error && isRecoverableSessionError(cause);
    }

    private void quitQuietly() {
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (Exception ignored) {
        } finally {
            driver = null;
        }
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Resolves the adb executable from ANDROID_HOME or ANDROID_SDK_ROOT.
     * Falls back to {@code adb} on PATH.
     */
    public static String resolveAdbExecutable() {
        String sdkRoot = System.getenv("ANDROID_HOME");
        if (sdkRoot == null || sdkRoot.isBlank()) {
            sdkRoot = System.getenv("ANDROID_SDK_ROOT");
        }
        if (sdkRoot != null && !sdkRoot.isBlank()) {
            File adb = new File(sdkRoot, "platform-tools/adb");
            if (adb.isFile()) {
                return adb.getAbsolutePath();
            }
        }
        return "adb";
    }

    /**
     * Selects the Android serial for this session.
     * {@code -Dudid} wins. Otherwise exactly one online device is used.
     */
    public static String resolveAndroidSerial() {
        String requested = System.getProperty("udid");
        if (requested != null && !requested.isBlank()) {
            return requested.trim();
        }
        List<String> online = new ArrayList<>();
        List<String> notReady = new ArrayList<>();
        for (String line : runAdb("devices").split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("List of devices")) {
                continue;
            }
            String[] parts = trimmed.split("\\s+");
            if (parts.length < 2) {
                continue;
            }
            if ("device".equals(parts[1])) {
                online.add(parts[0]);
            } else {
                notReady.add(parts[0] + " (" + parts[1] + ")");
            }
        }
        if (online.size() == 1) {
            return online.get(0);
        }
        if (online.isEmpty()) {
            if (!notReady.isEmpty()) {
                throw new IllegalStateException("Android device is not ready: " + notReady
                        + ". Accept the USB debugging prompt, then retry.");
            }
            throw new IllegalStateException(
                    "No online Android device. Connect a device with USB debugging enabled.");
        }
        throw new IllegalStateException("Multiple Android devices are online: " + online
                + ". Pass -Dudid=<serial> to select the device.");
    }

    /**
     * Selects the connected real iOS device for this session.
     * {@code -Dudid} wins. Otherwise exactly one online iPhone/iPad is used.
     */
    public static IosDevice resolveIosDevice() {
        List<IosDevice> online = listOnlineIosDevices();
        String requested = System.getProperty("udid");
        if (requested != null && !requested.isBlank()) {
            String udid = requested.trim();
            for (IosDevice device : online) {
                if (udid.equalsIgnoreCase(device.udid())) {
                    return device;
                }
            }
            throw new IllegalStateException("Requested iOS device is not online: " + udid
                    + ". Connect and trust the device, then retry.");
        }
        if (online.size() == 1) {
            return online.get(0);
        }
        if (online.isEmpty()) {
            throw new IllegalStateException(
                    "No online real iOS device. Connect an iPhone or iPad and trust this computer.");
        }
        throw new IllegalStateException("Multiple real iOS devices are online: " + online
                + ". Pass -Dudid=<udid> to select the device.");
    }

    private static List<IosDevice> listOnlineIosDevices() {
        List<IosDevice> online = new ArrayList<>();
        boolean inDevicesSection = false;
        for (String line : runXctrace("list", "devices").split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("== ") && trimmed.endsWith(" ==")) {
                inDevicesSection = "== Devices ==".equals(trimmed);
                continue;
            }
            if (!inDevicesSection || trimmed.isEmpty()) {
                continue;
            }
            Matcher matcher = IOS_DEVICE_LINE.matcher(trimmed);
            if (matcher.matches()) {
                online.add(new IosDevice(matcher.group(1).trim(), matcher.group(3)));
            }
        }
        return online;
    }

    private static String runXctrace(String... args) {
        List<String> command = new ArrayList<>();
        command.add("xcrun");
        command.add("xctrace");
        command.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(XCTRACE_DEVICES_WAIT.toSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!finished) {
                throw new IllegalStateException("Timed out running xcrun xctrace " + String.join(" ", args));
            }
            if (process.exitValue() != 0) {
                throw new IllegalStateException("xcrun xctrace " + String.join(" ", args)
                        + " exited " + process.exitValue() + ": " + output.trim());
            }
            return output;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run xcrun xctrace " + String.join(" ", args), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while running xcrun xctrace " + String.join(" ", args), e);
        }
    }

    public record IosDevice(String name, String udid) {
        @Override
        public String toString() {
            return name + " (" + udid + ")";
        }
    }

    /**
     * UiAutomator2 can be reused only when both server packages are already on the device.
     * A missing package must be installed by Appium.
     */
    private boolean canReuseUiAutomator2Server(String serial) {
        boolean serverInstalled = isAndroidPackageInstalled(serial, UIAUTOMATOR2_SERVER_PACKAGE);
        boolean testInstalled = isAndroidPackageInstalled(serial, UIAUTOMATOR2_SERVER_TEST_PACKAGE);
        if (serverInstalled && testInstalled) {
            System.out.println("Reusing installed UiAutomator2 server");
            return true;
        }
        System.out.println("UiAutomator2 server is not installed; Appium will install it");
        return false;
    }

    private boolean isAndroidPackageInstalled(String serial, String packageName) {
        try {
            String output = runAdb("-s", serial, "shell", "pm", "path", packageName);
            return output.contains("package:");
        } catch (IllegalStateException e) {
            String message = String.valueOf(e.getMessage());
            if (message.contains("exited 1")) {
                return false;
            }
            System.err.println("Could not query Android package " + packageName + ": " + message);
            return false;
        }
    }

    private static String runAdb(String... args) {
        List<String> command = new ArrayList<>();
        command.add(resolveAdbExecutable());
        command.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(ADB_DEVICES_WAIT.toSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!finished) {
                throw new IllegalStateException("Timed out running adb " + String.join(" ", args));
            }
            if (process.exitValue() != 0) {
                throw new IllegalStateException("adb " + String.join(" ", args)
                        + " exited " + process.exitValue() + ": " + output.trim());
            }
            return output;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run adb " + String.join(" ", args), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while running adb " + String.join(" ", args), e);
        }
    }

    private void configureDeviceUnlock() {
        String unlockType = System.getProperty("unlockType");
        String unlockKey = System.getProperty("unlockKey");
        boolean hasUnlockCredentials = unlockType != null && !unlockType.isBlank()
                && unlockKey != null && !unlockKey.isBlank();
        boolean skipUnlock = Boolean.parseBoolean(System.getProperty("skipUnlock", "false"));
        if (hasUnlockCredentials) {
            skipUnlock = false;
        }
        aosOptions.setCapability("appium:skipUnlock", skipUnlock);
        if (skipUnlock) {
            System.out.println("Android unlock skipped because skipUnlock=true");
            return;
        }
        if (!hasUnlockCredentials) {
            System.out.println("Android unlock will dismiss a non-secure lock screen");
            return;
        }
        aosOptions.setCapability("appium:unlockType", unlockType.trim());
        aosOptions.setCapability("appium:unlockKey", unlockKey);
        aosOptions.setCapability("appium:unlockSuccessTimeout", 10_000);
        System.out.println("Android unlock type: " + unlockType.trim());
    }

    private void waitUntilAppInForeground(AppiumDriver sessionDriver, String appPackage) {
        if (!(sessionDriver instanceof InteractsWithApps apps)) {
            throw new IllegalStateException("Android driver cannot query " + appPackage);
        }
        try {
            new WebDriverWait(sessionDriver, ANDROID_FOREGROUND_WAIT).until(d -> {
                try {
                    var currentState = apps.queryAppState(appPackage);
                    System.out.println("Android app state: " + currentState);
                    return currentState.name().contains("RUNNING")
                            && !currentState.name().contains("BACKGROUND");
                } catch (Exception e) {
                    System.err.println("Error querying Android app state: " + e.getMessage());
                    return false;
                }
            });
        } catch (TimeoutException e) {
            throw new TimeoutException("Android app was not in the foreground after "
                    + ANDROID_FOREGROUND_WAIT.toSeconds() + "s: " + appPackage, e);
        }
        System.out.println("Android app is in the foreground: " + appPackage
                + ". Home chrome is checked by the launch step.");
    }

    private boolean waitForFirstScreen(AppiumDriver driver) {
        try {
            new MobileAbstractComponents(driver).waitUntilLaunchComplete(APP_READY_WAIT);
            System.out.println("First screen is visible");
            return true;
        } catch (Exception e) {
            System.err.println("First screen not visible after launch: " + e.getMessage());
            return false;
        }
    }

    /**
     * Handles deeplink navigation for iOS
     */
    private void handleIOSDeeplink(IOSDriver driver) {
        try {
            // First ensure app is fully launched and ready
            waitForAppReady(driver);

            // Wait a bit to ensure app is fully initialized
            Thread.sleep(3000);

            // Using URL scheme
            try {
                // Activate the app
                driver.executeScript("mobile: activateApp", new HashMap<String, Object>() {{
                    put("bundleId", IOS_BUNDLE_ID);
                }});

                // Wait for app to be active
                Thread.sleep(2000);

                // Try to navigate using URL scheme
                driver.get(IOS_DEEPLINK);

            } catch (Exception e) {
                System.out.println("Deeplink redirection failed: " + e.getMessage());
            }

            // Verify if we're on the correct page
            //  verifyDeeplinkNavigation(driver);

        } catch (Exception e) {
            System.err.println("Failed to handle deeplink: " + e.getMessage());
        }
    }

    /**
     * Initializes and configures the Android driver with UiAutomator2
     */
    public AndroidDriver initializeAndroidDriver(String androidAppPath,String androidPackage) throws MalformedURLException {
        startAppiumServer();
        Exception lastError = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                if (attempt > 1) {
                    System.out.println("Retrying Android session create, attempt " + attempt);
                    quitQuietly();
                    sleepQuietly(1000);
                }
                aosOptions = new UiAutomator2Options();
                configureAndroidOptions(androidAppPath, androidPackage);
                System.out.println("Initializing Android driver...");
                driver = new AndroidDriver(new URL(APPIUM_SERVER_URL), aosOptions);
                driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT);
                System.out.println("Android driver initialized successfully. Session ID: " + driver.getSessionId());
                new MobileAbstractComponents(driver).relaxUiAutomatorIdleWait();
                activateAndroidApp(driver, androidPackage);
                waitUntilAppInForeground(driver, androidPackage);
                return (AndroidDriver) driver;
            } catch (Exception e) {
                lastError = e;
                System.err.println("Error initializing Android driver (attempt " + attempt + "): " + e.getMessage());
                if (!isRecoverableSessionError(e) || attempt == 3) {
                    e.printStackTrace();
                    throw new RuntimeException("Failed to initialize Android driver", e);
                }
            }
        }
        throw new RuntimeException("Failed to initialize Android driver", lastError);
    }

    /**
     * Initializes and configures the iOS driver with XCUITest
     */
//    public IOSDriver initializeiOSDriver() throws MalformedURLException {
//        try {
//            // Start Appium server
//            startAppiumServer();
//
//            // Configure iOS options
//            iosOptions = new XCUITestOptions();
//            configureIOSOptions();
//
//            // Initialize iOS driver
//            driver = new IOSDriver(new URL(APPIUM_SERVER_URL), iosOptions);
//            driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT);
//
//            // Wait for app to be ready
//            waitForAppReady(driver);
//
//            return (IOSDriver) driver;
//        } catch (Exception e) {
//            System.err.println("Error initializing iOS driver: " + e.getMessage());
//            throw new RuntimeException("Failed to initialize iOS driver", e);
//        }
//    }

    /**
     * Initializes XCUITest against a connected real device and the entity bundle ID.
     */
    public IOSDriver initializeiOSDriver(String bundleId) throws MalformedURLException {
        try {
            if (bundleId == null || bundleId.isBlank()) {
                throw new IllegalArgumentException("Cannot launch iOS app because the bundle ID is empty");
            }

            startAppiumServer();

            iosOptions = new XCUITestOptions();
            configureIOSOptions(bundleId);

            driver = new IOSDriver(new URL(APPIUM_SERVER_URL), iosOptions);
            driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT);

            waitForAppReady(driver);

            return (IOSDriver) driver;
        } catch (Exception e) {
            System.err.println("Error initializing iOS driver: " + e.getMessage());
            throw new RuntimeException("Failed to initialize iOS driver", e);
        }
    }

    /**
     * Starts the local Appium server
     */
    private void startAppiumServer() {
        try {
            // Check if Appium server is already running
            try {
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                        new URL(APPIUM_SERVER_URL + "/status").openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(2000);
                connection.connect();
                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    System.out.println("Appium server is already running");
                    return;
                }
            } catch (Exception e) {
                // Server is not running, proceed to start it
                System.out.println("Appium server is not running, starting new instance...");
            }

            File appiumJS = new File(APPIUM_JS_PATH);
            if (!appiumJS.exists()) {
                System.err.println("Warning: Appium JS path does not exist: " + APPIUM_JS_PATH);
                System.err.println("Attempting to start Appium server without explicit path...");
            }

            AppiumServiceBuilder builder = new AppiumServiceBuilder()
                    .withIPAddress("127.0.0.1")
                    .usingPort(4723);

            if (appiumJS.exists()) {
                builder.withAppiumJS(appiumJS);
            }

            service = builder.build();
            service.start();
            waitUntilAppiumServerReady();
            System.out.println("Appium server started successfully");
        } catch (Exception e) {
            System.err.println("Failed to start Appium server: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Appium server failed to start", e);
        }
    }

    /**
     * Polls Appium /status until it responds or the ready wait expires.
     * Returns as soon as the server is accepting requests.
     */
    private void waitUntilAppiumServerReady() {
        long deadline = System.nanoTime() + APPIUM_SERVER_READY_WAIT.toNanos();
        while (System.nanoTime() < deadline) {
            if (isAppiumServerReady()) {
                return;
            }
            try {
                Thread.sleep(APPIUM_STATUS_POLL.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for Appium server", e);
            }
        }
        if (isAppiumServerReady()) {
            return;
        }
        throw new IllegalStateException("Appium server did not become ready within "
                + APPIUM_SERVER_READY_WAIT.toSeconds() + "s");
    }

    private boolean isAppiumServerReady() {
        java.net.HttpURLConnection connection = null;
        try {
            connection = (java.net.HttpURLConnection) new URL(APPIUM_SERVER_URL + "/status").openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout((int) APPIUM_STATUS_POLL.toMillis());
            connection.setReadTimeout((int) APPIUM_STATUS_POLL.toMillis());
            connection.connect();
            return connection.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Configures Android-specific options
     */
    private void configureAndroidOptions(String androidAppPath,String androidPackage) throws MalformedURLException {
        if (aosOptions == null) {
            throw new IllegalStateException("Options object is null!");
        }

        String serial = resolveAndroidSerial();
        aosOptions.setDeviceName(serial);
        aosOptions.setCapability("appium:udid", serial);
        System.out.println("Android device serial: " + serial);

        // Set basic capabilities
        aosOptions.setPlatformName("Android");
        aosOptions.setAutomationName("UiAutomator2");
        configureDeviceUnlock();

        // Use already installed app
        aosOptions.setAppPackage(androidPackage);
        aosOptions.setAppActivity(ANDROID_LAUNCH_ACTIVITY);
        // Do not wait for a single activity name; splash or alias activities may appear first
        aosOptions.setCapability("appWaitActivity", "*");
        aosOptions.setCapability("appWaitDuration", ANDROID_ADB_TIMEOUT_MS);
        aosOptions.setCapability("appium:autoAcceptAlerts", true);
        aosOptions.setCapability("appium:autoDismissAlerts",true);

        aosOptions.setAutoGrantPermissions(true);

        // Configure reset options - use the system property value, not hardcoded
        aosOptions.setNoReset(true);
        aosOptions.setFullReset(false);

        // A force-stopped package cannot be started reliably while the session is
        // still being created. Install during creation, then activate afterwards.
        aosOptions.setCapability("autoLaunch", false);
        aosOptions.setCapability("appWaitForLaunch", false);
        aosOptions.setCapability("skipServerInstallation", canReuseUiAutomator2Server(serial));
        aosOptions.setNewCommandTimeout(Duration.ofSeconds(300));
        aosOptions.setCapability("appium:uiautomator2ServerLaunchTimeout", ANDROID_ADB_TIMEOUT_MS);
        aosOptions.setCapability("appium:uiautomator2ServerInstallTimeout", ANDROID_ADB_TIMEOUT_MS);
        aosOptions.setCapability("appium:adbExecTimeout", ANDROID_ADB_TIMEOUT_MS);
        aosOptions.setCapability("appium:ignoreHiddenApiPolicyError", true);

        // Handle app path configuration. A .zip is unpacked first so Appium receives a real APK.
        if (androidAppPath != null && !androidAppPath.isBlank()) {
            File appFile = resolveAndroidAppFile(androidAppPath);
            if (appFile != null && appFile.isFile()) {
                aosOptions.setApp(appFile.getAbsolutePath());
                System.out.println("Android app path set: " + appFile.getAbsolutePath());
                return;
            }
            System.out.println("Android APK not found: " + androidAppPath);
        } else {
            System.out.println("Android APK path was not provided");
        }
        if (androidPackage == null || androidPackage.isBlank()) {
            throw new IllegalArgumentException(
                    "Cannot launch Android app: APK file is missing and app package is empty");
        }
        System.out.println("Launching installed Android app: " + androidPackage
                + " / " + ANDROID_LAUNCH_ACTIVITY);
    }

    private File resolveAndroidAppFile(String androidAppPath) {
        File source = new File(androidAppPath);
        if (!source.isFile()) {
            return null;
        }
        if (source.getName().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            return extractApkFromZip(source);
        }
        return source;
    }

    private File extractApkFromZip(File zipFile) {
        File outputDir = new File(System.getProperty("user.dir"), "target/extracted-apk");
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException("Could not create APK extract directory: " + outputDir.getAbsolutePath());
        }
        String apkEntryName = findApkEntryName(zipFile);
        File apkFile = new File(outputDir, new File(apkEntryName).getName());
        if (apkFile.isFile() && apkFile.length() > 0 && apkFile.lastModified() >= zipFile.lastModified()) {
            System.out.println("Reusing extracted APK: " + apkFile.getAbsolutePath());
            return apkFile;
        }
        System.out.println("Extracting APK from zip: " + zipFile.getAbsolutePath());
        try (ZipFile zip = new ZipFile(zipFile)) {
            ZipEntry entry = zip.getEntry(apkEntryName);
            if (entry == null) {
                throw new IllegalArgumentException("APK entry missing in zip: " + apkEntryName);
            }
            try (InputStream in = zip.getInputStream(entry)) {
                Files.copy(in, apkFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to extract APK from zip: " + zipFile.getAbsolutePath(), e);
        }
        if (!apkFile.isFile() || apkFile.length() == 0) {
            throw new IllegalStateException("Extracted APK is empty: " + apkFile.getAbsolutePath());
        }
        System.out.println("Extracted APK: " + apkFile.getAbsolutePath());
        return apkFile;
    }

    private String findApkEntryName(File zipFile) {
        try (ZipFile zip = new ZipFile(zipFile)) {
            String found = null;
            long bestSize = -1;
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName().replace('\\', '/');
                String baseName = name.substring(name.lastIndexOf('/') + 1);
                if (name.contains("__MACOSX") || baseName.startsWith("._")) {
                    continue;
                }
                if (!baseName.toLowerCase(Locale.ROOT).endsWith(".apk")) {
                    continue;
                }
                if (entry.getSize() >= bestSize) {
                    bestSize = entry.getSize();
                    found = entry.getName();
                }
            }
            if (found == null) {
                throw new IllegalArgumentException("ZIP does not contain an APK: " + zipFile.getAbsolutePath());
            }
            return found;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read zip: " + zipFile.getAbsolutePath(), e);
        }
    }

    /**
     * Configures iOS-specific options
     */
//    private void configureIOSOptions() {
//        if (iosOptions == null) {
//            throw new IllegalStateException("Options object is null!");
//        }
//
//        // Set basic capabilities
//        iosOptions.setDeviceName("iPhone 14 Pro");
//        iosOptions.setPlatformName("iOS");
//        iosOptions.setWdaLaunchTimeout(WDA_LAUNCH_TIMEOUT);
//        iosOptions.setAutomationName("XCUITest");
//
//        // Set bundle ID
//        //  iosOptions.setBundleId(IOS_BUNDLE_ID);
//
//        // Set app path
//        String appPath = System.getProperty("user.dir") + "/src/main/resources/CopyMaster.app";
//        iosOptions.setApp(appPath);
//
//        // Add capabilities for better deeplink handling
//        iosOptions.setCapability("autoAcceptAlerts", true);
//        iosOptions.setCapability("autoDismissAlerts", true);
//        iosOptions.setCapability("nativeWebTap", true);
//        iosOptions.setCapability("iosSetValueByPaste", true);
//
//        // Add URL scheme handling capability
//        //iosOptions.setCapability("urlScheme", "eunify.eiehk.uat");
//
//        // Add additional capabilities for better app handling
//        iosOptions.setCapability("newCommandTimeout", 300);
//        iosOptions.setCapability("wdaStartupRetries", 4);
//        iosOptions.setCapability("wdaStartupRetryInterval", 20000);
//        iosOptions.setCapability("useNewWDA", true);
//        iosOptions.setCapability("showIOSLog", true);
//    }

    /**
     * Configures XCUITest for a connected real device and an already installed app.
     */
    private void configureIOSOptions(String bundleId) {
        if (iosOptions == null) {
            throw new IllegalStateException("Options object is null!");
        }

        IosDevice device = resolveIosDevice();
        iosOptions.setDeviceName(device.name());
        iosOptions.setUdid(device.udid());
        iosOptions.setPlatformName("iOS");
        // iosOptions.setWdaLaunchTimeout(WDA_LAUNCH_TIMEOUT);
        iosOptions.setWdaLaunchTimeout(IOS_REAL_DEVICE_WDA_LAUNCH_TIMEOUT);
        iosOptions.setAutomationName("XCUITest");
        iosOptions.setBundleId(bundleId);
        iosOptions.setNoReset(true);
        iosOptions.setCapability("autoLaunch", true);
        configureIosSigning();
        System.out.println("iOS device: " + device);
        System.out.println("iOS bundle ID: " + bundleId);

        // Existing simulator app install path is retained below as comments.
        // String appPath = System.getProperty("user.dir") + "/src/main/resources/CopyMaster.app";
        // iosOptions.setApp(appPath);

        iosOptions.setCapability("autoAcceptAlerts", true);
        iosOptions.setCapability("autoDismissAlerts", true);
        iosOptions.setCapability("nativeWebTap", true);
        iosOptions.setCapability("iosSetValueByPaste", true);

        //iosOptions.setCapability("urlScheme", "eunify.eiehk.uat");

        iosOptions.setCapability("newCommandTimeout", 300);
        iosOptions.setCapability("wdaStartupRetries", 4);
        iosOptions.setCapability("wdaStartupRetryInterval", 20000);
        // iosOptions.setCapability("useNewWDA", true);
        // Reuse an already installed matching WDA on real devices instead of reinstalling every session.
        iosOptions.setCapability("useNewWDA", false);
        iosOptions.setCapability("showIOSLog", true);
        iosOptions.setCapability("showXcodeLog", true);
    }

    /**
     * Reads real-device WDA signing values from system properties.
     * Team ID and signing identity stay outside source control.
     */
    private void configureIosSigning() {
        String xcodeOrgId = System.getProperty("xcodeOrgId");
        if (xcodeOrgId == null || xcodeOrgId.isBlank()) {
            // Real-device iOS launch requires -DxcodeOrgId=<teamId> for WebDriverAgent signing.
            xcodeOrgId = resolveXcodeOrgIdFromLocalCertificate();
        }
        String xcodeSigningId = System.getProperty("xcodeSigningId");
        if (xcodeSigningId == null || xcodeSigningId.isBlank()) {
            xcodeSigningId = DEFAULT_XCODE_SIGNING_ID;
        }
        iosOptions.setCapability("appium:xcodeOrgId", xcodeOrgId.trim());
        iosOptions.setCapability("appium:xcodeSigningId", xcodeSigningId.trim());
        System.out.println("iOS WDA team ID: " + xcodeOrgId.trim());
        System.out.println("iOS WDA signing identity: " + xcodeSigningId.trim());

        String updatedWdaBundleId = System.getProperty("updatedWDABundleId");
        if (updatedWdaBundleId != null && !updatedWdaBundleId.isBlank()) {
            iosOptions.setCapability("appium:updatedWDABundleId", updatedWdaBundleId.trim());
            System.out.println("iOS updated WDA bundle ID: " + updatedWdaBundleId.trim());
        }
    }

    /**
     * Prefers the Homebrew Appium 4 entry point, then the legacy /usr/local install.
     */
    private static String resolveAppiumJsPath() {
        String[] candidates = {
                "/opt/homebrew/lib/node_modules/appium/build/lib/main.js",
                "/usr/local/lib/node_modules/appium/build/lib/main.js"
        };
        for (String candidate : candidates) {
            if (new File(candidate).exists()) {
                return candidate;
            }
        }
        return candidates[1];
    }

    /**
     * Resolves the Apple Team ID from the local Apple Development certificate OU.
     */
    private static String resolveXcodeOrgIdFromLocalCertificate() {
        List<String> identities = listAppleDevelopmentIdentities();
        if (identities.isEmpty()) {
            throw new IllegalStateException(
                    "No Apple Development signing identity found. Create one in Xcode or pass -DxcodeOrgId=<teamId>.");
        }
        Set<String> teamIds = new LinkedHashSet<>();
        for (String identity : identities) {
            String teamId = readCertificateTeamId(identity);
            if (teamId != null && !teamId.isBlank()) {
                teamIds.add(teamId.trim());
            }
        }
        if (teamIds.isEmpty()) {
            throw new IllegalStateException(
                    "Apple Development certificate OU/Team ID was empty. Pass -DxcodeOrgId=<teamId>.");
        }
        if (teamIds.size() > 1) {
            throw new IllegalStateException(
                    "Multiple Apple Development Team IDs found: " + teamIds
                            + ". Pass -DxcodeOrgId=<teamId> to select one.");
        }
        String resolved = teamIds.iterator().next();
        System.out.println("Resolved iOS WDA team ID from local Apple Development certificate");
        return resolved;
    }

    private static List<String> listAppleDevelopmentIdentities() {
        List<String> identities = new ArrayList<>();
        String output = runLocalCommand(List.of("security", "find-identity", "-v", "-p", "codesigning"));
        for (String line : output.split("\\R")) {
            Matcher matcher = CODESIGNING_IDENTITY_LINE.matcher(line);
            if (matcher.matches()) {
                identities.add(matcher.group(1).trim());
            }
        }
        return identities;
    }

    private static String readCertificateTeamId(String identity) {
        String pem = runLocalCommand(List.of("security", "find-certificate", "-c", identity, "-p"));
        String subject = runLocalCommand(List.of("openssl", "x509", "-noout", "-subject"), pem);
        Matcher matcher = CERTIFICATE_OU.matcher(subject);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1).trim();
    }

    private static String runLocalCommand(List<String> command) {
        return runLocalCommand(command, null);
    }

    private static String runLocalCommand(List<String> command, String stdin) {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        Thread reader = null;
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            reader = new Thread(() -> {
                try (InputStream input = process.getInputStream()) {
                    input.transferTo(captured);
                } catch (IOException ignored) {
                    // The caller reports command failure after the process exits or times out.
                }
            }, "ios-signing-lookup");
            reader.start();
            if (stdin != null) {
                process.getOutputStream().write(stdin.getBytes(StandardCharsets.UTF_8));
                process.getOutputStream().close();
            }
            boolean finished = process.waitFor(SIGNING_LOOKUP_WAIT.toSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
            }
            reader.join(SIGNING_LOOKUP_WAIT.toMillis());
            String output = captured.toString(StandardCharsets.UTF_8);
            if (!finished) {
                throw signingLookupFailure("Timed out running " + String.join(" ", command));
            }
            if (process.exitValue() != 0) {
                throw signingLookupFailure(String.join(" ", command)
                        + " exited " + process.exitValue() + ": " + output.trim());
            }
            return output;
        } catch (IOException e) {
            throw signingLookupFailure("Failed to run " + String.join(" ", command), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw signingLookupFailure("Interrupted while running " + String.join(" ", command), e);
        } finally {
            if (reader != null && reader.isAlive()) {
                reader.interrupt();
            }
        }
    }

    private static IllegalStateException signingLookupFailure(String message) {
        return new IllegalStateException(message + ". Pass -DxcodeOrgId=<teamId>.");
    }

    private static IllegalStateException signingLookupFailure(String message, Throwable cause) {
        return new IllegalStateException(message + ". Pass -DxcodeOrgId=<teamId>.", cause);
    }
}
