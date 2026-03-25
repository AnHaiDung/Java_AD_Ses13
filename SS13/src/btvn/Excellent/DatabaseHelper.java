package btvn.Excellent;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

public class DatabaseHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/hospital";
    private static final String USER = "root";
    private static final String PASSWORD = "06072006";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
