package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Konfigurasi lalai Apache Derby (Java DB) - boleh dikemas kini mengikut pangkalan data anda
    private static final String DRIVER_CLASS = "org.apache.derby.jdbc.ClientDriver";
    private static final String DB_URL = "jdbc:derby://localhost:1527/ehadirDB;create=true";
    private static final String DB_USER = "app";
    private static final String DB_PASSWORD = "app";

    // Contoh konfigurasi MySQL (jika guna MySQL, nyahkomen blok ini dan komen blok Derby di atas):
    // private static final String DRIVER_CLASS = "com.mysql.jdbc.Driver";
    // private static final String DB_URL = "jdbc:mysql://localhost:3306/ehadir_db?useSSL=false";
    // private static final String DB_USER = "root";
    // private static final String DB_PASSWORD = "";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("JDBC Driver tidak ditemui: " + DRIVER_CLASS, ex);
        }
    }
}