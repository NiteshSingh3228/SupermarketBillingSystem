import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class SupermarketBillingSystemC {
    private static final Map<String, Double> itemPrices = new HashMap<>();
    private static final Map<String, Double> itemDiscounts = new HashMap<>();
    private static final double GST_RATE = 18.0;
    private static int userCount = 0;
    private static final Scanner sc = new Scanner(System.in);

    static class Item {
        String name;
        double price;
        double discount;
        int quantity;
        double total;

        Item(String name, double price, double discount, int quantity) {
            this.name = name;
            this.price = price;
            this.discount = discount;
            this.quantity = quantity;
            double discountedPrice = price - (price * discount / 100);
            this.total = discountedPrice * quantity;
        }
    }

    private static void initializeItems() {
        itemPrices.put("Milk", 50.0);
        itemPrices.put("Rice", 80.0);
        itemPrices.put("Bread", 30.0);
        itemPrices.put("Sugar", 45.0);
        itemPrices.put("Tea", 120.0);
        itemPrices.put("Oil", 160.0);
        itemPrices.put("Salt", 20.0);
        itemPrices.put("Coffee", 20.0);

        itemDiscounts.put("Milk", 5.0);
        itemDiscounts.put("Rice", 10.0);
        itemDiscounts.put("Bread", 7.0);
        itemDiscounts.put("Sugar", 8.0);
        itemDiscounts.put("Tea", 12.0);
        itemDiscounts.put("Oil", 15.0);
        itemDiscounts.put("Salt", 3.0);
         itemDiscounts.put("Coffee", 5.0);
    }

    private static String generateBillNumber() {
        return "BILL-" + (1000 + new Random().nextInt(9000));
    }

    private static void printAvailableItems() {
        System.out.println("\nAvailable Items:");
        System.out.println("-------------------------------------------------");
        System.out.printf("%-10s %-10s %-10s\n", "Item", "Price(₹)", "Discount(%)");
        System.out.println("-------------------------------------------------");
        for (String item : itemPrices.keySet()) {
            System.out.printf("%-10s %-10.2f %-10.2f\n", item, itemPrices.get(item), itemDiscounts.get(item));
        }
        System.out.println("-------------------------------------------------");
    }

    private static void printBill(List<Item> items, String customerName, String billNo, double totalAmount) {
        double gst = totalAmount * GST_RATE / 100;
        double grandTotal = totalAmount + gst;

        System.out.println("\n===============================================");
        System.out.println("           SUPERMARKET BILL RECEIPT");
        System.out.println("===============================================");
        System.out.println("Bill No: " + billNo);
        System.out.println("Date: " + new SimpleDateFormat("dd/MM/yyyy hh:mm a").format(new Date()));
        System.out.println("Customer: " + customerName);
        System.out.println("-----------------------------------------------");
        System.out.printf("%-12s %-7s %-6s %-5s %-8s\n", "Item", "Price", "Disc", "Qty", "Total");
        System.out.println("-----------------------------------------------");
        for (Item i : items) {
            System.out.printf("%-12s %-7.2f %-6.2f %-5d %-8.2f\n", i.name, i.price, i.discount, i.quantity, i.total);
        }
        System.out.println("-----------------------------------------------");
        System.out.printf("Subtotal: ₹ %.2f\n", totalAmount);
        System.out.printf("GST (18%%): ₹ %.2f\n", gst);
        System.out.printf("Grand Total: ₹ %.2f\n", grandTotal);
        System.out.println("===============================================\n");
    }

    private static void saveBillToFile(List<Item> items, String customerName, String billNo, double totalAmount) {
        if (userCount >= 5) {
            System.out.println(" Maximum of 5 user records reached! Cannot save more bills.");
            return;
        }

        userCount++;
        String fileName = "Bill_User" + userCount + ".txt";
        double gst = totalAmount * GST_RATE / 100;
        double grandTotal = totalAmount + gst;

        StringBuilder bill = new StringBuilder();
        bill.append("=====================================\n");
        bill.append("        SUPERMARKET BILL RECEIPT\n");
        bill.append("=====================================\n");
        bill.append("Bill No: ").append(billNo).append("\n");
        bill.append("Date: ").append(new SimpleDateFormat("dd/MM/yyyy hh:mm a").format(new Date())).append("\n");
        bill.append("Customer: ").append(customerName).append("\n");
        bill.append("-------------------------------------\n");
        bill.append(String.format("%-12s %-7s %-5s %-7s %-8s\n", "Item", "Price", "Disc", "Qty", "Total"));
        bill.append("-------------------------------------\n");

        for (Item i : items) {
            bill.append(String.format("%-12s %-7.2f %-5.2f %-7d %-8.2f\n", i.name, i.price, i.discount, i.quantity, i.total));
        }
        bill.append("-------------------------------------\n");
        bill.append(String.format("Subtotal: ₹ %.2f\n", totalAmount));
        bill.append(String.format("GST (18%%): ₹ %.2f\n", gst));
        bill.append(String.format("Grand Total: ₹ %.2f\n", grandTotal));
        bill.append("=====================================\n\n");

        try (FileWriter fw = new FileWriter(fileName, true)) {
            fw.write(bill.toString());
            System.out.println(" Bill saved to " + fileName);
        } catch (IOException e) {
            System.out.println(" Error saving bill: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        initializeItems();

        System.out.println("=====================================");
        System.out.println("     SUPERMARKET BILLING SYSTEM");
        System.out.println("=====================================");

        System.out.print("Enter Customer Name: ");
        String customerName = sc.nextLine();

        String billNo = generateBillNumber();
        List<Item> items = new ArrayList<>();
        double totalAmount = 0.0;

        while (true) {
            printAvailableItems();
            System.out.print("Enter item name to add (or 'done' to finish): ");
            String itemName = sc.nextLine().trim();

            if (itemName.equalsIgnoreCase("done")) break;

            if (!itemPrices.containsKey(itemName)) {
                System.out.println(" Invalid item name. Try again.");
                continue;
            }

            System.out.print("Enter quantity: ");
            int qty;
            try {
                qty = Integer.parseInt(sc.nextLine().trim());
                if (qty <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                System.out.println("Invalid quantity. Please enter a positive integer.");
                continue;
            }

            double price = itemPrices.get(itemName);
            double discount = itemDiscounts.get(itemName);
            Item item = new Item(itemName, price, discount, qty);
            items.add(item);
            totalAmount += item.total;
            System.out.println("ok " + itemName + " added successfully!");
        }

        if (items.isEmpty()) {
            System.out.println("No items added. Exiting...");
            return;
        }

        printBill(items, customerName, billNo, totalAmount);

        System.out.print("Do you want to save this bill to a file? (yes/no): ");
        String choice = sc.nextLine().trim().toLowerCase();
        if (choice.equals("yes")) {
            saveBillToFile(items, customerName, billNo, totalAmount);
        }

        System.out.println("Thank you for shopping with us!");
    }
}
