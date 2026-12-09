package Data;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Remembers the last submitted lot size per entity and symbol.
 * The app keeps that value in local storage, so this file is not cleared between scenarios.
 */
public final class SymbolLotSizeStore {

    private static final Path RELATIVE_STORE_PATH = Path.of(
            "src", "main", "java", "DataResources", "symbol-lot-size.properties");
    private static final Object LOCK = new Object();

    private SymbolLotSizeStore() {
    }

    public static String canonicalLotSize(String rawValue) {
        if (rawValue == null) {
            return null;
        }
        String text = rawValue.replace('\u00A0', ' ').replaceAll("(?i)\\s*Lots?", "").trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.contains(",") && !text.contains(".")) {
            text = text.replace(',', '.');
        } else {
            text = text.replace(",", "");
        }
        try {
            return new BigDecimal(text).setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void save(String entity, String symbol, String lotSize) {
        String key = key(entity, symbol);
        String canonical = canonicalLotSize(lotSize);
        if (key == null || canonical == null) {
            System.out.println("Skipped symbol lot size store. entity=" + entity
                    + ", symbol=" + symbol + ", lotSize=" + lotSize);
            return;
        }
        synchronized (LOCK) {
            Properties properties = load();
            properties.setProperty(key, canonical);
            write(properties);
        }
        System.out.println("Stored symbol lot size " + key + "=" + canonical);
    }

    public static String getOrDefault(String entity, String symbol, String fallback) {
        String stored = get(entity, symbol);
        if (stored != null) {
            return stored;
        }
        String canonicalFallback = canonicalLotSize(fallback);
        return canonicalFallback != null ? canonicalFallback : fallback;
    }

    public static String get(String entity, String symbol) {
        String key = key(entity, symbol);
        if (key == null) {
            return null;
        }
        synchronized (LOCK) {
            return canonicalLotSize(load().getProperty(key));
        }
    }

    private static String key(String entity, String symbol) {
        if (entity == null || entity.isBlank() || symbol == null || symbol.isBlank()) {
            return null;
        }
        return entity.trim() + "." + symbol.trim();
    }

    private static Path storePath() {
        Path workingDirectory = Path.of("").toAbsolutePath();
        if (Files.exists(workingDirectory.resolve("pom.xml"))) {
            return workingDirectory.resolve(RELATIVE_STORE_PATH);
        }
        return RELATIVE_STORE_PATH.toAbsolutePath();
    }

    private static Properties load() {
        Properties properties = new Properties();
        Path path = storePath();
        if (!Files.exists(path)) {
            return properties;
        }
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read symbol lot size store: " + path, e);
        }
        return properties;
    }

    private static void write(Properties properties) {
        Path path = storePath();
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "Last submitted lot size per entity and symbol. Gitignored runtime state.");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not write symbol lot size store: " + path, e);
        }
    }
}
