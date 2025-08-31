package config;

import com.codeborne.selenide.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TestConfig {
    private static final Properties props = new Properties();
    private static boolean initialized = false;

    static { load(); }

    private static void load(){
        if (initialized) return;
        try (InputStream is = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Configuration.baseUrl = System.getProperty("baseUrl", props.getProperty("baseUrl"));
        Configuration.timeout = Long.parseLong(System.getProperty("selTimeoutMs", props.getProperty("selTimeoutMs", "10000")));
        Configuration.pageLoadTimeout = Long.parseLong(System.getProperty("pageLoadTimeoutMs", props.getProperty("pageLoadTimeoutMs", "15000")));
        Configuration.browser = System.getProperty("browser", props.getProperty("browser", "chrome"));
        Configuration.headless = Boolean.parseBoolean(System.getProperty("selenide.headless", "false"));
        initialized = true;
    }

    public static void init(){ load(); }

    public static String apiBaseUrl() {
        String fromSys = System.getProperty("apiBaseUrl");
        if (fromSys != null && !fromSys.isBlank()) return fromSys;
        return props.getProperty("apiBaseUrl");
    }

    public static String prop(String key, String def){
        String fromSys = System.getProperty(key);
        if (fromSys != null) return fromSys;
        return props.getProperty(key, def);
    }


    public static boolean setupViaApi() {
        return Boolean.parseBoolean(System.getProperty(
                "setup.viaApi", props.getProperty("setup.viaApi", "false")));
    }
    public static String testUserEmail() {
        return System.getProperty("testUserEmail", props.getProperty("testUserEmail", ""));
    }
    public static String testUserPassword() {
        return System.getProperty("testUserPassword", props.getProperty("testUserPassword", ""));
    }
}
