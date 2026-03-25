package btvn.Mid1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hospital?createDatabaseIfNotExist=true";
    private static final String USER = "root";
    private static final String PASS = "06072006";

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
