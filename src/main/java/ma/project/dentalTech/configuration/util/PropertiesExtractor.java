package ma.project.dentalTech.configuration.util;




import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class PropertiesExtractor {

    public static String CONFIG_PATH;

    /** Dossier utilisateur de l'application (~/.dentalTech) : avatars + config externe. */
    public static final Path USER_DIR = Paths.get(System.getProperty("user.home"), ".dentalTech");

    public static Properties loadConfigFile(String PROPS_PATH) {

        CONFIG_PATH = PROPS_PATH;
        Properties properties = new Properties();

        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(PROPS_PATH)) {
            if (in == null)
                throw new IllegalStateException("config file not found: " + PROPS_PATH);
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lecture " + PROPS_PATH, e);
        }

        // Surcharge optionnelle : ~/.dentalTech/<fichier>.properties (ex: mot de passe MySQL
        // propre a la machine) sans recompiler le jar.
        String fileName = PROPS_PATH.substring(PROPS_PATH.lastIndexOf('/') + 1);
        Path external = USER_DIR.resolve(fileName);
        if (Files.isRegularFile(external)) {
            try (InputStream ext = Files.newInputStream(external)) {
                properties.load(ext);
            } catch (IOException e) {
                throw new RuntimeException("Erreur lecture " + external, e);
            }
        }
        return properties;
    }

    public static String getPropertyValue(String key, Properties properties) {

        String v = properties.getProperty(key);
        if (v == null) {
            throw new IllegalStateException("property key not found : " + CONFIG_PATH + " : " + key);
        }
        return v.trim();
    }
}

