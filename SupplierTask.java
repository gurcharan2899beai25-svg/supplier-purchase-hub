package Javaminiproject01;

public class SupplierTask {

    private int itemId;
    private int orderId;
    private boolean stop;

    public SupplierTask(int itemId, int orderId) {
        this.itemId = itemId;
        this.orderId = orderId;
        this.stop = false;
    }

    private SupplierTask() {
        this.itemId = -1;
        this.orderId = -1;
        this.stop = true;
    }

    public static SupplierTask poisonPill() {
        return new SupplierTask();
    }

    public int getItemId() {
        return itemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public boolean isStop() {
        return stop;
    }
}