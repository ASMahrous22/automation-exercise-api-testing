package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — Reads values from config.properties.
 *
 * <p>Provides the base URL and all API endpoints so no
 * hard-coded strings appear inside test classes.</p>
 *
 * <p><b>Usage:</b></p>
 * <pre>{@code
 * String baseUrl  = ConfigReader.get("base.url");
 * String endpoint = ConfigReader.get("endpoint.getAllProducts");
 * }</pre>
 *
 * @author ASMahrous
 */
public class ConfigReader
{
    private static final Properties PROPS = new Properties();

    static
    {
        String path = System.getProperty("user.dir")
                + "/src/test/resources/config.properties";

        try (FileInputStream fis = new FileInputStream(path))
        {
            PROPS.load(fis);
        }
        catch (IOException e)
        {
            throw new RuntimeException(
                    "[ConfigReader] Cannot load config.properties from: " + path, e);
        }
    }

    // Private constructor — utility class, no instances needed
    private ConfigReader() {}

    /**
     * Returns the value for the given property key.
     *
     * @param key the property key (e.g., "base.url", "endpoint.getAllProducts")
     * @return the property value
     * @throws RuntimeException if the key is not found
     */
    public static String get(String key)
    {
        String value = PROPS.getProperty(key);
        if (value == null)
            throw new RuntimeException("[ConfigReader] Key not found in config.properties: " + key);
        return value.trim();
    }
}
