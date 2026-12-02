package Javaminiproject01;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

public class DatabaseSetup {

    public static void initialize() {

        String[] sql = {

            "CREATE TABLE IF NOT EXISTS suppliers (" +
            "id INTEGER PRIMARY KEY, " +
            "name TEXT NOT NULL, " +
            "contact TEXT, city TEXT, active INTEGER DEFAULT 1)",

            "CREATE TABLE IF NOT EXISTS products (" +
            "id INTEGER PRIMARY KEY, " +
            "name TEXT NOT NULL, price REAL NOT NULL, " +
            "category TEXT NOT NULL, supplier_id INTEGER NOT NULL, " +
            "available INTEGER NOT NULL, " +
            "FOREIGN KEY(supplier_id) REFERENCES suppliers(id))",

            "CREATE TABLE IF NOT EXISTS purchase_orders (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "supplier_id INTEGER NOT NULL, total REAL NOT NULL, " +
            "status TEXT NOT NULL, " +
            "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
            "closed_at TEXT, " +
            "FOREIGN KEY(supplier_id) REFERENCES suppliers(id))",

            "CREATE TABLE IF NOT EXISTS po_items (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "po_id INTEGER NOT NULL, product_id INTEGER NOT NULL, " +
            "name TEXT NOT NULL, category TEXT NOT NULL, " +
            "quantity INTEGER NOT NULL, unit_price REAL NOT NULL, " +
            "status TEXT NOT NULL, " +
            "FOREIGN KEY(po_id) REFERENCES purchase_orders(id), " +
            "FOREIGN KEY(product_id) REFERENCES products(id))"
        };

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            for (String query : sql) {
                st.execute(query);
            }

            ResultSet rs = st.executeQuery(
                "SELECT COUNT(*) FROM suppliers"
            );

            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleData(con);
            }

            System.out.println("Database created successfully!");

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void insertSampleData(Connection con)
            throws Exception {

        String supplierSQL =
            "INSERT INTO suppliers VALUES(?,?,?,?,1)";

        try (PreparedStatement ps =
                con.prepareStatement(supplierSQL)) {

            Object[][] suppliers = {
                {1, "Campus Stationery", "9876500011", "Chandigarh"},
                {2, "Tech World", "9876500022", "Chandigarh"},
                {3, "Modern Furniture", "9876500033", "Chandigarh"}
            };

            for (Object[] s : suppliers) {
                ps.setInt(1, (int) s[0]);
                ps.setString(2, (String) s[1]);
                ps.setString(3, (String) s[2]);
                ps.setString(4, (String) s[3]);
                ps.executeUpdate();
            }
        }

        String productSQL =
            "INSERT INTO products VALUES(?,?,?,?,?,?)";

        try (PreparedStatement ps =
                con.prepareStatement(productSQL)) {

            Object[][] products = {
                {101, "A4 Paper Ream", 250.0, "STATIONERY", 1, 1},
                {102, "Wireless Mouse", 600.0, "ELECTRONICS", 2, 1},
                {103, "Office Chair", 3500.0, "FURNITURE", 3, 0},
                {104, "Steel Rack", 2200.0, "FURNITURE", 3, 1},
                {105, "Keyboard", 850.0, "ELECTRONICS", 2, 1}
            };

            for (Object[] p : products) {
                ps.setInt(1, (int) p[0]);
                ps.setString(2, (String) p[1]);
                ps.setDouble(3, (double) p[2]);
                ps.setString(4, (String) p[3]);
                ps.setInt(5, (int) p[4]);
                ps.setInt(6, (int) p[5]);
                ps.executeUpdate();
            }
        }
    }
}