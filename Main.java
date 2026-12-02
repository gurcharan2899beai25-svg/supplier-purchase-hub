package Javaminiproject01;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Create database and tables
        DatabaseSetup.initialize();

        // Create service object
        PurchaseOrderService service =
                new PurchaseOrderService();

        // Load products
        service.loadProducts();

        // Start supplier workers
        service.startWorkers();

        Scanner sc = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println(" SUPPLIER PURCHASE ORDER HUB");
            System.out.println("================================");

            System.out.println("1. View Suppliers");
            System.out.println("2. View Products");
            System.out.println("3. Create Purchase Order");
            System.out.println("4. View All Orders");
            System.out.println("5. View Order Items and Status");
            System.out.println("6. Close Delivered Order");
            System.out.println("7. View Reports");
            System.out.println("0. Exit");

            System.out.print("\nEnter your choice: ");

            while (!sc.hasNextInt()) {
                System.out.print("Enter a valid choice: ");
                sc.next();
            }

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    service.showSuppliers();
                    break;

                case 2:
                    service.showProducts();
                    break;

                case 3:
                    service.createPurchaseOrder(sc);
                    break;

                case 4:
                    service.showOrders();
                    break;

                case 5:
                    service.showOrderItems(sc);
                    break;

                case 6:
                    service.closeOrder(sc);
                    break;

                case 7:
                    service.showReports();
                    break;

                case 0:
                    running = false;
                    break;

                default:
                    System.out.println(
                        "Invalid choice! Please try again.");
            }
        }

        service.stopWorkers();

        sc.close();

        System.out.println(
            "Thank you for using Supplier Purchase Order Hub!");
    }
}