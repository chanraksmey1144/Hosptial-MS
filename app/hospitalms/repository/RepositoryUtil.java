package hospitalms.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.IntConsumer;

final class RepositoryUtil {
    private RepositoryUtil() {
    }

    static boolean executeInsert(PreparedStatement ps, IntConsumer idSetter) throws SQLException {
        boolean inserted = ps.executeUpdate() > 0;
        if (inserted && idSetter != null) {
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    idSetter.accept(keys.getInt(1));
                }
            }
        }
        return inserted;
    }
}
