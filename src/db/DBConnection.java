package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Change these to your PostgreSQL setup
    private static final String URL = "jdbc:postgresql://localhost:5432/POS_System";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Sithumi123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
