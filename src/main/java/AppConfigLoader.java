import org.yaml.snakeyaml.Yaml;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class AppConfigLoader {
    private static final Map<String, Object> config = new java.util.HashMap<>();

    static {
        try (InputStream input = AppConfigLoader.class.getClassLoader().getResourceAsStream("application.yaml")) {
            if (input == null) {
                throw new IOException("application.yaml not found");
            }
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(input);
            if (data != null) {
                config.putAll(data);
            }
        } catch (IOException e) {
            System.err.println("Couldn't load application.yaml: " + e.getMessage());
        }
    }

    public static String getString(String key, String defaultValue) {
        return (String) getNestedValue(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        Object value = getNestedValue(key, defaultValue);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double getDouble(String key, double defaultValue) {
        Object value = getNestedValue(key, defaultValue);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        Object value = getNestedValue(key, defaultValue);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(value.toString());
    }

    private static Object getNestedValue(String key, Object defaultValue) {
        String[] keys = key.split("\\.");
        Object current = config;

        for (String k : keys) {
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(k);
                if (current == null) {
                    return defaultValue;
                }
            } else {
                return defaultValue;
            }
        }
        return current;
    }
}
