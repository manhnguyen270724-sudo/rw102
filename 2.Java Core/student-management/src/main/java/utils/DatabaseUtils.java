package utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtils {
    private DatabaseUtils() {
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();
        try (InputStream inputStream = DatabaseUtils.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (inputStream == null) {
                throw new SQLException("Không tìm thấy file database.properties trong src/main/resources.");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new SQLException("Lỗi đọc file cấu hình database.properties", e);
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        return DriverManager.getConnection(url, username, password);
    }
}
