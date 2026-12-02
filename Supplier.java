package Javaminiproject01;

public class Supplier {

    private int id;
    private String name;
    private String contact;
    private String city;

    public Supplier(int id, String name, String contact, String city) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.city = city;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public String getCity() {
        return city;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + city + ")";
    }
}