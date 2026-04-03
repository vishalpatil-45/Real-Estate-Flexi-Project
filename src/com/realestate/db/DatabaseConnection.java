package com.realestate.db;

import com.realestate.exceptions.DatabaseConnectivityException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // JDBC singleton used by repository classes.
    private static DatabaseConnection instance;
    private Connection connection;

    private static final String URL = "jdbc:mysql://localhost:3306/RealEstateDB";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private DatabaseConnection() throws DatabaseConnectivityException {
        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectivityException("MySQL JDBC Driver not found. Ensure mysql-connector-j-9.6.0.jar is in the classpath.", e);
        } catch (SQLException e) {
            throw new DatabaseConnectivityException("Failed to connect to the database. Check credentials and ensure MySQL is running.", e);
        }
    }

    public static DatabaseConnection getInstance() throws DatabaseConnectivityException {
        if (instance == null) {
            instance = new DatabaseConnection();
        } else {
            try {
                if (instance.getConnection().isClosed()) {
                    instance = new DatabaseConnection();
                }
            } catch (SQLException e) {
                instance = new DatabaseConnection();
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
