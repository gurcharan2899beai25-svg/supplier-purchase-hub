package Javaminiproject01;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class PurchaseOrderService {

    private Map<Integer, Product> catalogue = new HashMap<>();

    private Map<String, BlockingQueue<SupplierTask>> queues =
            new HashMap<>();

    private List<Thread> workers = new ArrayList<>();

    public void startWorkers() {

        for (String category :
                List.of("STATIONERY", "ELECTRONICS", "FURNITURE")) {

            BlockingQueue<SupplierTask> q =
                    new LinkedBlockingQueue<>();

            queues.put(category, q);

            Thread t = new Thread(
                    new SupplierWorker(category, q));

            t.start();
            workers.add(t);
        }

        restoreUnfinishedTasks();
    }

    public void stopWorkers() {

        for (BlockingQueue<SupplierTask> q : queues.values()) {
            q.offer(SupplierTask.poisonPill());
        }

        for (Thread t : workers) {
            try {
                t.join(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void loadProducts() {

        catalogue.clear();

        String sql =
            "SELECT * FROM products";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Product p = new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getString("category"),
                    rs.getInt("supplier_id"),
                    rs.getInt("available") == 1
                );

                catalogue.put(p.getId(), p);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void showProducts() {

        System.out.println("\n===== PRODUCT CATALOGUE =====");

        for (Product p : catalogue.values()) {

            System.out.println(
                p.getId() + " | " +
                p.getName() + " | " +
                p.getCategory() + " | ₹" +
                p.getPrice() + " | Supplier ID: " +
                p.getSupplierId() + " | " +
                (p.isAvailable() ? "Available" : "Unavailable")
            );
        }
    }

    public void showSuppliers() {

        String sql =
            "SELECT * FROM suppliers WHERE active=1";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== SUPPLIERS =====");

            while (rs.next()) {

                System.out.println(
                    rs.getInt("id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getString("city")
                );
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void createPurchaseOrder(Scanner sc) {

        showSuppliers();

        System.out.print("Enter Supplier ID: ");
        int supplierId = readInt(sc);

        List<OrderItem> items = new ArrayList<>();

        while (true) {

            System.out.print(
                "Enter Product ID (0 to finish): ");

            int productId = readInt(sc);

            if (productId == 0) {
                break;
            }

            Product p = catalogue.get(productId);

            if (p == null) {
                System.out.println("Invalid Product ID!");
                continue;
            }

            if (!p.isAvailable()) {
                System.out.println("Product is unavailable!");
                continue;
            }

            if (p.getSupplierId() != supplierId) {
                System.out.println(
                    "This product belongs to another supplier!");
                continue;
            }

            System.out.print("Enter Quantity: ");
            int quantity = readInt(sc);

            if (quantity <= 0) {
                System.out.println("Invalid quantity!");
                continue;
            }

            items.add(new OrderItem(p, quantity));
        }

        if (items.isEmpty()) {
            System.out.println("No products selected.");
            return;
        }

        double total = items.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();

        String orderSQL =
            "INSERT INTO purchase_orders " +
            "(supplier_id,total,status) " +
            "VALUES (?,?,'PENDING')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            int orderId;

            try (PreparedStatement ps =
                    con.prepareStatement(
                        orderSQL,
                        Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, supplierId);
                ps.setDouble(2, total);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException("Order ID not generated");
                    }

                    orderId = keys.getInt(1);
                }
            }

            List<Integer> itemIds = new ArrayList<>();

            String itemSQL =
                "INSERT INTO po_items " +
                "(po_id,product_id,name,category,quantity," +
                "unit_price,status) VALUES (?,?,?,?,?,?, 'PENDING')";

            try (PreparedStatement ps =
                    con.prepareStatement(
                        itemSQL,
                        Statement.RETURN_GENERATED_KEYS)) {

                for (OrderItem item : items) {

                    Product p = item.getProduct();

                    ps.setInt(1, orderId);
                    ps.setInt(2, p.getId());
                    ps.setString(3, p.getName());
                    ps.setString(4, p.getCategory());
                    ps.setInt(5, item.getQuantity());
                    ps.setDouble(6, p.getPrice());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            itemIds.add(keys.getInt(1));
                        }
                    }
                }
            }

            con.commit();

            for (int i = 0; i < items.size(); i++) {

                String category =
                    items.get(i).getProduct().getCategory();

                queues.get(category).put(
                    new SupplierTask(itemIds.get(i), orderId));
            }

            System.out.println(
                "\nPurchase Order Created Successfully!");

            System.out.println("Order ID: " + orderId);

            System.out.println("Total Amount: ₹" + total);

        } catch (Exception e) {
            System.out.println(
                "Order Error: " + e.getMessage());
        }
    }

    public void showOrders() {

        String sql =
            "SELECT po.id,s.name,po.total,po.status,po.created_at " +
            "FROM purchase_orders po " +
            "JOIN suppliers s ON po.supplier_id=s.id " +
            "ORDER BY po.id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== PURCHASE ORDERS =====");

            while (rs.next()) {

                System.out.println(
                    "Order ID: " + rs.getInt("id") +
                    " | Supplier: " + rs.getString("name") +
                    " | Total: ₹" + rs.getDouble("total") +
                    " | Status: " + rs.getString("status") +
                    " | Date: " + rs.getString("created_at")
                );
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void showOrderItems(Scanner sc) {

        System.out.print("Enter Order ID: ");
        int id = readInt(sc);

        String sql =
            "SELECT * FROM po_items WHERE po_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== ORDER ITEMS =====");

                while (rs.next()) {

                    System.out.println(
                        rs.getString("name") +
                        " | Quantity: " + rs.getInt("quantity") +
                        " | Price: ₹" + rs.getDouble("unit_price") +
                        " | Status: " + rs.getString("status")
                    );
                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void closeOrder(Scanner sc) {

        System.out.print("Enter Order ID to close: ");
        int id = readInt(sc);

        String sql =
            "UPDATE purchase_orders " +
            "SET status='CLOSED', closed_at=CURRENT_TIMESTAMP " +
            "WHERE id=? AND status='DELIVERED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Order closed successfully!");
            } else {
                System.out.println(
                    "Order not found or not yet delivered!");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void showReports() {

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            ResultSet rs = st.executeQuery(
                "SELECT COUNT(*) FROM purchase_orders " +
                "WHERE status <> 'CLOSED'");

            rs.next();

            System.out.println(
                "\nOrders Not Closed: " + rs.getInt(1));

            rs = st.executeQuery(
                "SELECT COALESCE(SUM(total),0) " +
                "FROM purchase_orders WHERE status='CLOSED'");

            rs.next();

            System.out.println(
                "Closed Order Value: ₹" + rs.getDouble(1));

            rs = st.executeQuery(
                "SELECT category,COUNT(*) FROM po_items " +
                "WHERE status IN ('PENDING','PROCESSING') " +
                "GROUP BY category");

            System.out.println("\nSupplier Workload:");

            while (rs.next()) {
                System.out.println(
                    rs.getString(1) + ": " + rs.getInt(2));
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void restoreUnfinishedTasks() {

        String sql =
            "SELECT id,po_id,category FROM po_items " +
            "WHERE status IN ('PENDING','PROCESSING')";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                int itemId = rs.getInt("id");
                int orderId = rs.getInt("po_id");
                String category = rs.getString("category");

                try (PreparedStatement ps =
                        con.prepareStatement(
                            "UPDATE po_items SET status='PENDING' WHERE id=?")) {

                    ps.setInt(1, itemId);
                    ps.executeUpdate();
                }

                BlockingQueue<SupplierTask> q =
                    queues.get(category);

                if (q != null) {
                    q.put(new SupplierTask(itemId, orderId));
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Recovery Error: " + e.getMessage());
        }
    }

    private int readInt(Scanner sc) {

        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }

        return sc.nextInt();
    }
}