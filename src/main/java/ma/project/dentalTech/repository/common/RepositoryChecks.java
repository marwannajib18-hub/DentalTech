package ma.project.dentalTech.repository.common;

import java.sql.Statement;

public final class RepositoryChecks {

    private RepositoryChecks() {
    }

    public static void requireAffected(int affectedRows, String message) {
        if (affectedRows == Statement.SUCCESS_NO_INFO) {
            return;
        }
        if (affectedRows <= 0) {
            throw new IllegalStateException(message);
        }
    }
}
