package Javaminiproject01;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DBConnection {

    private static final String URL = "jdbc:sqlite:suppliers.db";

    public static Connection getConnection() throws SQLException {

        Connection con = DriverManager.getConnection(URL);

        try (var st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
        }

        return con;
    }
}
