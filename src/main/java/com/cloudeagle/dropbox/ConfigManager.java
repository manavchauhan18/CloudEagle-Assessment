package com.cloudeagle.dropbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);
    
    private static final String CONFIG_FILE = "config.properties";
    private static final String ENV_PREFIX = "DROPBOX_";
    
    private final Properties properties;
    
    public ConfigManager() {
        this.properties = new Properties();
        loadConfiguration();
    }

    private void loadConfiguration() {

        loadFromFile();
        loadFromEnvironment();
        loadFromSystemProperties();
        
        logger.info("Configuration loaded successfully");
    }

    private void loadFromFile() {
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
            logger.debug("Configuration loaded from {}", CONFIG_FILE);
        } catch (IOException e) {
            logger.warn("Could not load config file {}: {}", CONFIG_FILE, e.getMessage());
        }
    }

    private void loadFromEnvironment() {
        System.getenv().forEach((key, value) -> {
            if (key.startsWith(ENV_PREFIX)) {
                String configKey = key.substring(ENV_PREFIX.length()).toLowerCase().replace("_", ".");
                properties.setProperty(configKey, value);
                logger.debug("Configuration loaded from environment: {}={}", configKey, value);
            }
        });
    }

    private void loadFromSystemProperties() {
        System.getProperties().forEach((key, value) -> {
            String keyStr = key.toString();
            if (keyStr.startsWith("dropbox.")) {
                properties.setProperty(keyStr, value.toString());
                logger.debug("Configuration loaded from system property: {}={}", keyStr, value);
            }
        });
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer value for {}: {}", key, value);
            }
        }
        return defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value != null) {
            return Boolean.parseBoolean(value);
        }
        return defaultValue;
    }
    
    public boolean has(String key) {
        return properties.containsKey(key);
    }

    public String getClientId() {
        return get("dropbox.client.id");
    }

    public String getClientSecret() {
        return get("dropbox.client.secret");
    }

    public String getRedirectUri() {
        return get("dropbox.redirect.uri", "http://localhost:8080/callback");
    }

    public String[] getScopes() {
        String scopes = get("dropbox.scopes", "team_info.read members.read team_data.member");
        return scopes.split("\\s+");
    }

    public int getApiTimeout() {
        return getInt("dropbox.api.timeout", 30000);
    }

    public int getRetryCount() {
        return getInt("dropbox.api.retry.count", 3);
    }

    public String getLoggingLevel() {
        return get("logging.level", "INFO");
    }
    
    public boolean hasCredentials() {
        String clientId = getClientId();
        String clientSecret = getClientSecret();
        
        boolean hasCredentials = clientId != null && !clientId.isEmpty() && 
                               !clientId.equals("YOUR_APP_KEY_HERE") &&
                               clientSecret != null && !clientSecret.isEmpty() && 
                               !clientSecret.equals("YOUR_APP_SECRET_HERE");
        
        if (!hasCredentials) {
            logger.warn("Dropbox credentials not configured properly");
            logger.info("Please update config.properties with your Dropbox app credentials");
        }
        
        return hasCredentials;
    }
}
