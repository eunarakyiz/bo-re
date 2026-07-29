package com.mycompany.project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place for managing the JDBC connection to the MySQL database.
 * Update DB_URL / DB_USER / DB_PASSWORD for your environment.
 *
 * Requires the MySQL Connector/J jar on the project's classpath
 * (right-click project -> Properties -> Libraries -> Add JAR/Folder).
 */
public class DatabaseHandler {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/bore_library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "lyce";
    private static final String DB_PASSWORD = "euka"; // TODO: set your MySQL password

    private static Connection connection;

    private DatabaseHandler() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC driver not found on classpath.", e);
            }
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                java.util.logging.Logger.getLogger(DatabaseHandler.class.getName())
                        .log(java.util.logging.Level.WARNING, "Error closing DB connection", e);
            }
        }
    }
}