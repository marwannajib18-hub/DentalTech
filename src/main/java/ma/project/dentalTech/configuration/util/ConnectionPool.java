package ma.project.dentalTech.configuration.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class ConnectionPool {

    private static final String PROPS_PATH = "config/db.properties";
    private static final String URL_KEY = "datasource.url";
    private static final String USER_KEY = "datasource.user";
    private static final String PASS_KEY = "datasource.password";

    public static Connection getConnection() {
        try {
            Properties properties = PropertiesExtractor.loadConfigFile(PROPS_PATH);
            String url = PropertiesExtractor.getPropertyValue(URL_KEY, properties);
            String user = PropertiesExtractor.getPropertyValue(USER_KEY, properties);
            String password = PropertiesExtractor.getPropertyValue(PASS_KEY, properties);

            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            throw new RuntimeException("Erreur connexion DB", e);
        }
    }
}
