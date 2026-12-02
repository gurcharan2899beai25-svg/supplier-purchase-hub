package Javaminiproject01;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.BlockingQueue;

public class SupplierWorker implements Runnable {

    private String category;
    private BlockingQueue<SupplierTask> queue;

    public SupplierWorker(String category,
                          BlockingQueue<SupplierTask> queue) {
        this.category = category;
        this.queue = queue;
    }

    @Override
    public void run() {

        try {
            while (true) {

                SupplierTask task = queue.take();

                if (task.isStop()) {
                    break;
                }

                updateItem(task.getItemId(), "PROCESSING");

                System.out.println(category +
                    " worker is processing item " +
                    task.getItemId());

                Thread.sleep(2000);

                updateItem(task.getItemId(), "DELIVERED");

                System.out.println(category +
                    " worker delivered item " +
                    task.getItemId());

                updateOrder(task.getOrderId());
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } catch (Exception e) {
            System.out.println("Worker Error: " + e.getMessage());
        }
    }

    private void updateItem(int itemId, String status)
            throws Exception {

        String sql =
            "UPDATE po_items SET status=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, itemId);

            ps.executeUpdate();
        }
    }

    private void updateOrder(int orderId) throws Exception {

        String checkSQL =
            "SELECT COUNT(*) FROM po_items " +
            "WHERE po_id=? AND status <> 'DELIVERED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSQL)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) == 0) {

                    String updateSQL =
                        "UPDATE purchase_orders " +
                        "SET status='DELIVERED' " +
                        "WHERE id=? AND status <> 'CLOSED'";

                    try (PreparedStatement update =
                            con.prepareStatement(updateSQL)) {

                        update.setInt(1, orderId);
                        update.executeUpdate();
                    }
                }
            }
        }
    }
}