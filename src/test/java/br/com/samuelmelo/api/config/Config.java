package br.com.samuelmelo.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Lê a configuração na ordem: variável de ambiente > propriedade -D > config.properties.
 * Assim o mesmo código roda local, no GitHub Actions e no Azure DevOps
 * só trocando a variável BASE_URL, sem alterar código.
 */
public final class Config {

    private static final Properties FILE = load();

    private Config() {
    }

    public static String baseUrl() {
        return get("BASE_URL", "base.url");
    }

    public static String adminEmail() {
        return get("ADMIN_EMAIL", "admin.email");
    }

    public static String adminPassword() {
        return get("ADMIN_PASSWORD", "admin.password");
    }

    private static String get(String envKey, String propertyKey) {
        String fromEnv = System.getenv(envKey);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        return System.getProperty(propertyKey, FILE.getProperty(propertyKey));
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler config.properties", e);
        }
        return properties;
    }
}
