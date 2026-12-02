package Javaminiproject01;

public class Product {

    private int id;
    private String name;
    private double price;
    private String category;
    private int supplierId;
    private boolean available;

    public Product(int id, String name, double price,
                   String category, int supplierId, boolean available) {

        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.supplierId = supplierId;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public boolean isAvailable() {
        return available;
    }
}