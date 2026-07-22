package utilities;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {
    private static Properties properties;

    static {
        try {
            properties = new Properties();
            FileInputStream input = new FileInputStream("config/config.properties");
            properties.load(input);
            input.close();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Could not load config.properties file.");
        }
    }

    public static String getProperty(String key) {
        if ("baseUrl".equalsIgnoreCase(key)) {
            String sysUrl = System.getProperty("baseUrl");
            if (sysUrl != null && !sysUrl.isEmpty()) {
                return sysUrl;
            }
        }
        return properties.getProperty(key);
    }
}
