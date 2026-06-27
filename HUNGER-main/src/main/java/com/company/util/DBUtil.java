package com.company.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {
	private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/food_delivery_system";
	private static final String MYSQL_USERNAME = "root";
	private static final String MYSQL_PASSWORD = "password";
	private static final String H2_URL = "jdbc:h2:file:./target/hunger;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
	private static final String H2_USERNAME = "sa";
	private static final String H2_PASSWORD = "";
	private static boolean initialized = false;

	static {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			System.out.println("MySQL driver not available, using H2 fallback");
		}
	}

	public static Connection getConnection() throws SQLException {
		if (!initialized) {
			initializeSchema();
		}
		try {
			Connection conn = DriverManager.getConnection(MYSQL_URL, MYSQL_USERNAME, MYSQL_PASSWORD);
			System.out.println("Connected successfully to MySQL");
			return conn;
		} catch (SQLException mysqlEx) {
			System.out.println("MySQL unavailable, falling back to H2: " + mysqlEx.getMessage());
			Connection conn = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
			ensureFallbackSchema(conn);
			System.out.println("Connected successfully to H2 fallback database");
			return conn;
		}
	}

	private static synchronized void initializeSchema() {
		if (initialized) {
			return;
		}
		initialized = true;
		try (Connection conn = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
				Statement stmt = conn.createStatement()) {
			stmt.execute("CREATE TABLE IF NOT EXISTS customer (username VARCHAR(100) PRIMARY KEY, email VARCHAR(255), password VARCHAR(255))");
			stmt.execute("CREATE TABLE IF NOT EXISTS food (food_id INT PRIMARY KEY, food_name VARCHAR(255), price DOUBLE, catagory VARCHAR(100))");
			stmt.execute("CREATE TABLE IF NOT EXISTS cart (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(100), food_id INT, quantity INT)");
			stmt.execute("CREATE TABLE IF NOT EXISTS orders (order_id INT AUTO_INCREMENT PRIMARY KEY, o_date VARCHAR(50), u_id VARCHAR(100), qty INT, amount DOUBLE)");
			ensureDemoUser(conn);
			seedFoodItems(conn);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private static void ensureDemoUser(Connection conn) throws SQLException {
		try (Statement stmt = conn.createStatement()) {
			stmt.execute("MERGE INTO customer (username, email, password) KEY(username) VALUES ('demo', 'demo@example.com', 'demo123')");
		}
	}

	private static void ensureFallbackSchema(Connection conn) throws SQLException {
		try (Statement stmt = conn.createStatement()) {
			stmt.execute("CREATE TABLE IF NOT EXISTS customer (username VARCHAR(100) PRIMARY KEY, email VARCHAR(255), password VARCHAR(255))");
			stmt.execute("CREATE TABLE IF NOT EXISTS food (food_id INT PRIMARY KEY, food_name VARCHAR(255), price DOUBLE, catagory VARCHAR(100))");
			stmt.execute("CREATE TABLE IF NOT EXISTS cart (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(100), food_id INT, quantity INT)");
			stmt.execute("CREATE TABLE IF NOT EXISTS orders (order_id INT AUTO_INCREMENT PRIMARY KEY, o_date VARCHAR(50), u_id VARCHAR(100), qty INT, amount DOUBLE)");
		}
		ensureDemoUser(conn);
		seedFoodItems(conn);
	}

	private static void seedFoodItems(Connection conn) throws SQLException {
		try (Statement stmt = conn.createStatement()) {
			stmt.execute("MERGE INTO food (food_id, food_name, price, catagory) KEY(food_id) VALUES (1, 'Margherita Pizza', 199, 'Pizza')");
			stmt.execute("MERGE INTO food (food_id, food_name, price, catagory) KEY(food_id) VALUES (2, 'Classic Burger', 149, 'Burger')");
			stmt.execute("MERGE INTO food (food_id, food_name, price, catagory) KEY(food_id) VALUES (3, 'Hyderabadi Biryani', 249, 'Biryani')");
			stmt.execute("MERGE INTO food (food_id, food_name, price, catagory) KEY(food_id) VALUES (4, 'Veg Noodles', 129, 'Chinese')");
		}
	}
}
