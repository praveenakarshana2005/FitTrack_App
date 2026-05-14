package util;

import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "fittrack"; // Your MySQL database name
    private static final String FULL_URL = URL + DB_NAME + "?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(FULL_URL, USERNAME, PASSWORD);
    }

    public static void init() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            // Create tables if not exist
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    weight DOUBLE,
                    height DOUBLE
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS workouts (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    exercise VARCHAR(100) NOT NULL,
                    category VARCHAR(50),
                    duration INT,
                    calories INT,
                    date DATE,
                    user_id INT,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS progress (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    weight DOUBLE,
                    bodyfat DOUBLE,
                    date DATE,
                    user_id INT,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS goals (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    description VARCHAR(255),
                    target_date DATE,
                    achieved BOOLEAN DEFAULT FALSE,
                    user_id INT,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
            """);

            // Ensure a default admin user exists
            st.execute("""
                INSERT IGNORE INTO users (username, password, weight, height)
                VALUES ('admin', '1234', 75, 175);
            """);

            System.out.println("✅ Database initialized successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}