package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Resolves PayOS credentials from environment variables or /payos.properties.
 */
public final class PayOSConfig {

    private static volatile Properties cachedProperties;

    private PayOSConfig() {
    }

    public static String getClientId() {
        return resolve("PAYOS_CLIENT_ID", "payos.clientId");
    }

    public static String getApiKey() {
        return resolve("PAYOS_API_KEY", "payos.apiKey");
    }

    public static String getChecksumKey() {
        return resolve("PAYOS_CHECKSUM_KEY", "payos.checksumKey");
    }

    public static String getBaseUrl() {
        String envVal = System.getenv("PAYOS_BASE_URL");
        String val = (envVal != null && !envVal.trim().isEmpty())
                ? envVal.trim()
                : loadProperties().getProperty("payos.baseUrl");
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        String trimmed = val.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String resolve(String envKey, String propKey) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        Properties props = loadProperties();
        String propVal = props.getProperty(propKey);
        if (propVal != null && !propVal.trim().isEmpty()) {
            return propVal.trim();
        }
        throw new IllegalStateException("Missing PayOS configuration for " + propKey + " / " + envKey);
    }

    private static Properties loadProperties() {
        if (cachedProperties != null) {
            return cachedProperties;
        }
        synchronized (PayOSConfig.class) {
            if (cachedProperties != null) {
                return cachedProperties;
            }
            Properties props = new Properties();
            try (InputStream is = PayOSConfig.class.getResourceAsStream("/payos.properties")) {
                if (is != null) {
                    props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
                } else {
                    File localFile = new File("src/java/payos.properties");
                    if (localFile.isFile()) {
                        try (InputStream fis = new FileInputStream(localFile)) {
                            props.load(new InputStreamReader(fis, StandardCharsets.UTF_8));
                        }
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException("Unable to load payos.properties", e);
            }
            cachedProperties = props;
            return cachedProperties;
        }
    }
}
