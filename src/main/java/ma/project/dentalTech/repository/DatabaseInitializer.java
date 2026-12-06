package ma.project.dentalTech.repository;

import ma.project.dentalTech.configuration.SessionFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.stream.Collectors;

public class DatabaseInitializer {

    public static void initialize() {
        System.out.println("--- CHECKING DATABASE ---");
        try (Connection connection = SessionFactory.getInstance().getConnection()) {
            if (databaseAlreadyInitialized(connection)) {
                applySchemaUpgrades(connection);
                System.out.println("Database already initialized. Existing data will be kept.");
                return;
            }

            System.out.println("--- INITIALIZING DATABASE FROM SCRIPT ---");

            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (Statement statement = connection.createStatement()) {
                String sqlScript = loadSetupScript();
                String[] statements = sqlScript.split(";");

                for (String sql : statements) {
                    if (sql.trim().isEmpty()) {
                        continue;
                    }
                    try {
                        statement.execute(sql.trim());
                    } catch (Exception e) {
                        System.err.println("Warning executing SQL: " + e.getMessage());
                    }
                }

                connection.commit();
                applySchemaUpgrades(connection);
                System.out.println("Database schema initialized successfully.");
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(autoCommit);
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to initialize database: " + e.getMessage());
        }
    }

    private static boolean databaseAlreadyInitialized(Connection connection) {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery("SHOW TABLES LIKE 'Patient'")) {
            return rs.next();
        } catch (Exception e) {
            return false;
        }
    }

    private static void applySchemaUpgrades(Connection connection) {
        addColumnIfMissing(connection, "Medecin", "sexe", "VARCHAR(20)");
    }

    private static void addColumnIfMissing(Connection connection, String table, String column, String definition) {
        String existsSql = """
                SELECT COUNT(*)
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = ?
                  AND COLUMN_NAME = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(existsSql)) {
            ps.setString(1, table);
            ps.setString(2, column);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to upgrade schema: " + table + "." + column, e);
        }
    }

    private static String loadSetupScript() {
        try (InputStream is = DatabaseInitializer.class.getResourceAsStream("/dataBase/setup.sql")) {
            if (is == null) {
                throw new RuntimeException("setup.sql not found in resources/dataBase/");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Error reading setup.sql", e);
        }
    }
}
