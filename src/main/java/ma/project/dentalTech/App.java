package ma.project.dentalTech;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.configuration.SessionFactory;
import ma.project.dentalTech.configuration.util.PropertiesExtractor;
import ma.project.dentalTech.repository.DatabaseInitializer;

import javax.swing.JOptionPane;
import java.sql.SQLException;

public class App {

    public static void main(String[] args) {
        // Lance par double-clic : pas de console, donc une erreur MySQL doit etre visible.
        try {
            SessionFactory.getInstance().getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Connexion a MySQL impossible.\n\n"
                            + "- Verifiez que le serveur MySQL est demarre (localhost:3306).\n"
                            + "- Pour un autre utilisateur/mot de passe, creez le fichier :\n   "
                            + PropertiesExtractor.USER_DIR.resolve("db.properties") + "\n"
                            + "  avec datasource.user=... et datasource.password=...\n\n"
                            + "Detail : " + e.getMessage(),
                    "DentalTech - Base de donnees", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        DatabaseInitializer.initialize();

        ApplicationContext.getInstance()
                .loginController()
                .showLoginView();
    }
}
