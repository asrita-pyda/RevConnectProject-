package rev.connect.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final Logger logger = LogManager.getLogger(DBConnection.class);

    private static String url = "jdbc:mysql://localhost:3306/RevConnect";
    private static String user = "root";
    private static String password = "MySQL@2024";

    private static Connection connection = null;

    private DBConnection() {
    }

    public static Connection getConnection() {

        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(url, user, password);
                logger.debug("Database connection established.");
            }
            return connection;
        } catch (SQLException se) {
            logger.error("Failed to establish database connection.", se);
            throw new RuntimeException(se);
        }

    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed successfully.");
            }
        } catch (SQLException e) {
            logger.error("Error while closing database connection.", e);
        }
    }

}
