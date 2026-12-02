package Javaminiproject01;

import java.util.List;

public class PurchaseOrder {

    private int id;
    private int supplierId;
    private double total;
    private String status;
    private List<OrderItem> items;

    public PurchaseOrder(int id, int supplierId,
                         double total, String status,
                         List<OrderItem> items) {

        this.id = id;
        this.supplierId = supplierId;
        this.total = total;
        this.status = status;
        this.items = items;
    }

    public int getId() {
        return id;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
