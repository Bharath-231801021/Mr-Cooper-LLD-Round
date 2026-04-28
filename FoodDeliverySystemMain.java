import java.util.*;

enum OrderStatus {
    PLACED, CONFIRMED, PREPARING, PICKED_UP, OUT_FOR_DELIVERY, DELIVERED, CANCELLED, REJECTED
}

enum PaymentStatus {
    PENDING, SUCCESS, FAILED, REFUNDED
}

enum CuisineType {
    ITALIAN, CHINESE, INDIAN, CONTINENTAL, FAST_FOOD
}

abstract class User {
    protected String id;
    protected String name;
    protected String email;
    protected String phoneNumber;

    public User(String id, String name, String email, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
}

class Customer extends User {
    private List<Address> addresses;
    public Customer(String id, String name, String email, String phoneNumber) {
        super(id, name, email, phoneNumber);
        this.addresses = new ArrayList<>();
    }
    public void addAddress(Address address) { addresses.add(address); }
    public List<Address> getAddresses() { return addresses; }
}

class RestaurantOwner extends User {
    public RestaurantOwner(String id, String name, String email, String phoneNumber) {
        super(id, name, email, phoneNumber);
    }
}

class DeliveryPartner extends User {
    private boolean isAvailable;
    private String vehicleNumber;
    private double currentRating;

    public DeliveryPartner(String id, String name, String email, String phoneNumber, String vehicleNumber) {
        super(id, name, email, phoneNumber);
        this.vehicleNumber = vehicleNumber;
        this.isAvailable = true;
    }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}

class Address {
    private String street;
    private String city;
    private String pincode;
    private double latitude, longitude;

    public Address(String street, String city, String pincode, double lat, double lon) {
        this.street = street; this.city = city; this.pincode = pincode;
        this.latitude = lat; this.longitude = lon;
    }
}

class MenuItem {
    private String id;
    private String name;
    private String description;
    private double price;
    private boolean isAvailable;
    private CuisineType cuisine;

    public MenuItem(String id, String name, String description, double price, CuisineType cuisine) {
        this.id = id; this.name = name; this.description = description;
        this.price = price; this.cuisine = cuisine; this.isAvailable = true;
    }

    public double getPrice() { return price; }
    public String getName() { return name; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}

class Restaurant {
    private String id;
    private String name;
    private Address address;
    private List<MenuItem> menu;
    private boolean isOpen;
    private double rating;

    public Restaurant(String id, String name, Address address) {
        this.id = id; this.name = name; this.address = address;
        this.menu = new ArrayList<>();
        this.isOpen = true;
    }

    public void addMenuItem(MenuItem item) { menu.add(item); }
    public List<MenuItem> getMenu() { return menu; }
    public String getName() { return name; }
    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }
}

class OrderItem {
    private MenuItem item;
    private int quantity;

    public OrderItem(MenuItem item, int quantity) {
        this.item = item; this.quantity = quantity;
    }
    public double getTotalPrice() { return item.getPrice() * quantity; }
}

class Order {
    private String orderId;
    private Customer customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private double totalAmount;
    private OrderStatus status;
    private DeliveryPartner deliveryPartner;
    private PaymentStatus paymentStatus;

    public Order(String orderId, Customer customer, Restaurant restaurant) {
        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>();
        this.status = OrderStatus.PLACED;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    public void addItem(MenuItem item, int quantity) {
        items.add(new OrderItem(item, quantity));
        calculateTotal();
    }

    private void calculateTotal() {
        totalAmount = items.stream().mapToDouble(OrderItem::getTotalPrice).sum();
        totalAmount += totalAmount * 0.05; // 5% tax
        totalAmount += 40; 
    }

    public void setStatus(OrderStatus status) { this.status = status; }
    public void setDeliveryPartner(DeliveryPartner dp) { this.deliveryPartner = dp; }
    public void setPaymentStatus(PaymentStatus ps) { this.paymentStatus = ps; }
    public String getOrderId() { return orderId; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
}
interface PaymentStrategy {
    boolean processPayment(double amount);
}

class UPIPayment implements PaymentStrategy {
    public boolean processPayment(double amount) {
        System.out.println("Processing UPI payment of " + amount);
        return true;
    }
}

class CreditCardPayment implements PaymentStrategy {
    public boolean processPayment(double amount) {
        System.out.println("Processing Credit Card payment of " + amount);
        return true;
    }
}

interface OrderObserver {
    void update(Order order);
}

class CustomerNotifier implements OrderObserver {
    public void update(Order order) {
        System.out.println("Notification to Customer: Order " + order.getOrderId() + " is now " + order.getStatus());
    }
}

class RestaurantNotifier implements OrderObserver {
    public void update(Order order) {
        System.out.println("Notification to Restaurant: Order " + order.getOrderId() + " status updated to " + order.getStatus());
    }
}
class FoodDeliverySystem {
    private static FoodDeliverySystem instance;
    private List<Restaurant> restaurants;
    private List<DeliveryPartner> deliveryPartners;
    private Map<String, Order> orders;
    private List<OrderObserver> observers;

    private FoodDeliverySystem() {
        restaurants = new ArrayList<>();
        deliveryPartners = new ArrayList<>();
        orders = new HashMap<>();
        observers = new ArrayList<>();
    }

    public static synchronized FoodDeliverySystem getInstance() {
        if (instance == null) instance = new FoodDeliverySystem();
        return instance;
    }

    public void registerRestaurant(Restaurant r) { restaurants.add(r); }
    public void registerDeliveryPartner(DeliveryPartner dp) { deliveryPartners.add(dp); }
    public void addObserver(OrderObserver observer) { observers.add(observer); }

    public List<Restaurant> getAllRestaurants() {
        return new ArrayList<>(restaurants);
    }

    public List<Restaurant> searchRestaurants(String query) {
        return restaurants.stream()
                .filter(r -> r.getName().toLowerCase().contains(query.toLowerCase()))
                .toList();
    }

    public Order placeOrder(Customer customer, Restaurant restaurant, List<MenuItem> items, PaymentStrategy paymentMethod) {
        if (!restaurant.isOpen()) {
            System.out.println("Restaurant is closed!");
            return null;
        }

        Order order = new Order(UUID.randomUUID().toString(), customer, restaurant);
        for (MenuItem item : items) {
            if (!item.isAvailable()) {
                System.out.println("Item " + item.getName() + " is out of stock!");
                return null;
            }
            order.addItem(item, 1);
        }

        if (paymentMethod.processPayment(order.getTotalAmount())) {
            order.setPaymentStatus(PaymentStatus.SUCCESS);
            orders.put(order.getOrderId(), order);
            notifyObservers(order);
            assignDeliveryPartner(order);
            return order;
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
            System.out.println("Payment Failed!");
            return null;
        }
    }

    private void assignDeliveryPartner(Order order) {
        Optional<DeliveryPartner> availablePartner = deliveryPartners.stream()
                .filter(DeliveryPartner::isAvailable)
                .findFirst();

        if (availablePartner.isPresent()) {
            DeliveryPartner dp = availablePartner.get();
            dp.setAvailable(false);
            order.setDeliveryPartner(dp);
            order.setStatus(OrderStatus.CONFIRMED);
            notifyObservers(order);
        } else {
            System.out.println("No delivery partner available. Retrying in 10 mins...");
        }
    }

    public void updateOrderStatus(String orderId, OrderStatus status) {
        Order order = orders.get(orderId);
        if (order != null) {
            order.setStatus(status);
            notifyObservers(order);
            if (status == OrderStatus.DELIVERED) {
            }
        }
    }

    private void notifyObservers(Order order) {
        for (OrderObserver observer : observers) {
            observer.update(order);
        }
    }
}

public class FoodDeliverySystemMain {
    public static void main(String[] args) {
        FoodDeliverySystem system = FoodDeliverySystem.getInstance();
        Scanner sc = new Scanner(System.in);
        Address resAddress1 = new Address("123 Main St", "Bangalore", "560001", 12.97, 77.59);
        Restaurant r1 = new Restaurant("R1", "Burger King", resAddress1);
        r1.addMenuItem(new MenuItem("M1", "Veg Burger", "Delicious veg burger", 150, CuisineType.FAST_FOOD));
        r1.addMenuItem(new MenuItem("M2", "Chicken Burger", "Classic chicken burger", 180, CuisineType.FAST_FOOD));
        r1.addMenuItem(new MenuItem("M7", "French Fries", "Crispy salted fries", 90, CuisineType.FAST_FOOD));
        r1.addMenuItem(new MenuItem("M8", "Whopper", "Signature beef burger", 220, CuisineType.FAST_FOOD));
        r1.addMenuItem(new MenuItem("M9", "Pepsi", "Refreshing cold drink", 60, CuisineType.FAST_FOOD));
        system.registerRestaurant(r1);

        Address resAddress2 = new Address("456 Park Ln", "Bangalore", "560002", 12.93, 77.53);
        Restaurant r2 = new Restaurant("R2", "Pizza Hut", resAddress2);
        r2.addMenuItem(new MenuItem("M3", "Margherita Pizza", "Cheesy pizza", 250, CuisineType.ITALIAN));
        r2.addMenuItem(new MenuItem("M4", "Pepperoni Pizza", "Spicy pepperoni", 350, CuisineType.ITALIAN));
        r2.addMenuItem(new MenuItem("M10", "Garlic Breadsticks", "Warm and garlicky", 120, CuisineType.ITALIAN));
        r2.addMenuItem(new MenuItem("M11", "Paneer Sizzler Pizza", "Spicy paneer toppings", 400, CuisineType.ITALIAN));
        r2.addMenuItem(new MenuItem("M12", "Choco Lava Cake", "Molten chocolate dessert", 150, CuisineType.ITALIAN));
        system.registerRestaurant(r2);

        Address resAddress3 = new Address("789 Residency Rd", "Bangalore", "560025", 12.97, 77.61);
        Restaurant r3 = new Restaurant("R3", "A2B", resAddress3);
        r3.addMenuItem(new MenuItem("M5", "Masala Dosa", "Crispy dosa with potato filling", 120, CuisineType.INDIAN));
        r3.addMenuItem(new MenuItem("M6", "Idli Sambhar", "Soft steamed rice cakes", 80, CuisineType.INDIAN));
        r3.addMenuItem(new MenuItem("M13", "Medu Vada", "Deep fried lentil donuts", 60, CuisineType.INDIAN));
        r3.addMenuItem(new MenuItem("M14", "Rava Khichdi", "Semolina based breakfast", 90, CuisineType.INDIAN));
        r3.addMenuItem(new MenuItem("M15", "Filter Coffee", "Traditional South Indian coffee", 40, CuisineType.INDIAN));
        system.registerRestaurant(r3);

        Address resAddress4 = new Address("101 Brigade Rd", "Bangalore", "560001", 12.97, 77.60);
        Restaurant r4 = new Restaurant("R4", "Domino's", resAddress4);
        r4.addMenuItem(new MenuItem("M16", "Farmhouse Pizza", "Classic veg pizza", 300, CuisineType.ITALIAN));
        r4.addMenuItem(new MenuItem("M17", "Peppy Paneer", "Paneer and capsicum", 350, CuisineType.ITALIAN));
        r4.addMenuItem(new MenuItem("M18", "Stuffed Garlic Bread", "Cheese filled bread", 140, CuisineType.ITALIAN));
        system.registerRestaurant(r4);

        Address resAddress5 = new Address("202 MG Road", "Bangalore", "560001", 12.97, 77.61);
        Restaurant r5 = new Restaurant("R5", "KFC", resAddress5);
        r5.addMenuItem(new MenuItem("M19", "Zinger Burger", "Spicy chicken burger", 190, CuisineType.FAST_FOOD));
        r5.addMenuItem(new MenuItem("M20", "Hot & Crispy Chicken", "2 pcs chicken", 220, CuisineType.FAST_FOOD));
        r5.addMenuItem(new MenuItem("M21", "Popcorn Chicken", "Bite sized chicken", 150, CuisineType.FAST_FOOD));
        system.registerRestaurant(r5);

        Address resAddress6 = new Address("303 Indiranagar", "Bangalore", "560038", 12.97, 77.64);
        Restaurant r6 = new Restaurant("R6", "Starbucks", resAddress6);
        r6.addMenuItem(new MenuItem("M22", "Java Chip Frappuccino", "Coffee based drink", 350, CuisineType.CONTINENTAL));
        r6.addMenuItem(new MenuItem("M23", "Caramel Macchiato", "Sweet coffee", 320, CuisineType.CONTINENTAL));
        r6.addMenuItem(new MenuItem("M24", "Blueberry Muffin", "Baked dessert", 180, CuisineType.CONTINENTAL));
        system.registerRestaurant(r6);

        Address resAddress7 = new Address("14 Lalbagh Rd", "Bangalore", "560027", 12.95, 77.58);
        Restaurant r7 = new Restaurant("R7", "MTR", resAddress7);
        r7.addMenuItem(new MenuItem("M25", "Rava Idli", "Famous MTR Rava Idli", 70, CuisineType.INDIAN));
        r7.addMenuItem(new MenuItem("M26", "Bisi Bele Bath", "Spicy rice and lentil dish", 100, CuisineType.INDIAN));
        r7.addMenuItem(new MenuItem("M27", "Chandrahara", "Sweet dessert", 80, CuisineType.INDIAN));
        system.registerRestaurant(r7);

        DeliveryPartner dp = new DeliveryPartner("D1", "John Doe", "john@test.com", "9876543210", "KA01-1234");
        system.registerDeliveryPartner(dp);

        system.addObserver(new CustomerNotifier());
        system.addObserver(new RestaurantNotifier());

        printHeader("Welcome to the Premium Food Delivery System");
        
        System.out.println("Please provide your details to get started.");
        String name = readString(sc, "Enter your name");
        String email = readString(sc, "Enter your email");
        String phoneNumber = readString(sc, "Enter your phone number");
        
        Customer customer = new Customer("C" + UUID.randomUUID().toString().substring(0, 4), name, email, phoneNumber);
        
        System.out.println("\nAdd your delivery address:");
        String street = readString(sc, "Enter street address");
        String city = readString(sc, "Enter city");
        String pincode = readString(sc, "Enter pincode");
        customer.addAddress(new Address(street, city, pincode, 12.97, 77.59)); // Default lat/long for demo

        System.out.println("\nHello, " + name + "! Let's find some delicious food for you.");

        while (true) {
            printSectionHeader("Main Menu");
            System.out.println(" 1. Search Restaurants");
            System.out.println(" 2. List All Available Restaurants");
            System.out.println(" 3. Exit Application");
            
            int choice = readInt(sc, "Select an action", 1, 3);

            if (choice == 3) {
                System.out.println("\nThank you for using our system. Have a great day!");
                break;
            }

            List<Restaurant> results;
            if (choice == 1) {
                printSectionHeader("Search Restaurants");
                String query = readString(sc, "Enter restaurant name or cuisine to search");
                results = system.searchRestaurants(query);
            } else {
                results = system.getAllRestaurants();
            }

            if (results.isEmpty()) {
                System.out.println("\n[!] No restaurants found. Please try a different search.");
                continue;
            }

            printSectionHeader("Search Results");
            for (int i = 0; i < results.size(); i++) {
                System.out.printf(" [%d] %-20s | Status: %s\n", (i + 1), results.get(i).getName(), 
                    results.get(i).isOpen() ? "OPEN" : "CLOSED");
            }
            System.out.println(" [0] Back to Main Menu");

            int resIndex = readInt(sc, "Select a restaurant to view menu", 0, results.size()) - 1;
            
            if (resIndex == -1) continue;
            
            Restaurant selectedRes = results.get(resIndex);

            printSectionHeader("Menu: " + selectedRes.getName());
            List<MenuItem> menu = selectedRes.getMenu();
            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.get(i);
                System.out.printf(" [%d] %-20s - ₹%-6.2f (%s)\n", (i + 1), item.getName(), item.getPrice(), 
                    item.isAvailable() ? "Available" : "Sold Out");
            }
            System.out.println(" [0] Go back to search results");

            List<MenuItem> cart = new ArrayList<>();
            while (true) {
                int itemIndex = readInt(sc, "Enter item number to add to cart (or '0' to finish selection)", 0, menu.size()) - 1;
                
                if (itemIndex == -1) break;
                
                MenuItem selectedItem = menu.get(itemIndex);
                if (!selectedItem.isAvailable()) {
                    System.out.println("[!] Sorry, " + selectedItem.getName() + " is currently unavailable.");
                } else {
                    cart.add(selectedItem);
                    System.out.println("[+] Added " + selectedItem.getName() + " to your cart.");
                    System.out.println("    Current Cart Count: " + cart.size());
                }
            }

            if (cart.isEmpty()) {
                System.out.println("\n[i] Your cart is empty. Returning to search...");
                continue;
            }

            printSectionHeader("Order Summary");
            double subtotal = 0;
            for (MenuItem item : cart) {
                System.out.printf(" - %-20s : ₹%.2f\n", item.getName(), item.getPrice());
                subtotal += item.getPrice();
            }
            double tax = subtotal * 0.05;
            double deliveryFee = 40.0;
            double total = subtotal + tax + deliveryFee;
            
            System.out.println("------------------------------------");
            System.out.printf(" Subtotal    : ₹%.2f\n", subtotal);
            System.out.printf(" Tax (5%%)    : ₹%.2f\n", tax);
            System.out.printf(" Delivery Fee: ₹%.2f\n", deliveryFee);
            System.out.println("------------------------------------");
            System.out.printf(" TOTAL       : ₹%.2f\n", total);
            System.out.println("------------------------------------");

            System.out.println("\nSelect Payment Method:");
            System.out.println(" 1. UPI (Instant)");
            System.out.println(" 2. Credit Card (Secure)");
            System.out.println(" 0. Cancel Order");
            
            int payChoice = readInt(sc, "Choose payment method", 0, 2);
            
            if (payChoice == 0) {
                System.out.println("\n[i] Order cancelled. Returning to main menu.");
                continue;
            }

            PaymentStrategy payment = (payChoice == 2) ? new CreditCardPayment() : new UPIPayment();

            System.out.println("\n[~] Processing your order...");
            Order order = system.placeOrder(customer, selectedRes, cart, payment);

            if (order != null) {
                printSectionHeader("Order Placed Successfully!");
                System.out.println(" Order ID: " + order.getOrderId());
                System.out.println(" Total Paid: ₹" + String.format("%.2f", order.getTotalAmount()));
                
                printSectionHeader("Live Order Tracking");
                // The observers will handle the printouts
                system.updateOrderStatus(order.getOrderId(), OrderStatus.PREPARING);
                system.updateOrderStatus(order.getOrderId(), OrderStatus.PICKED_UP);
                system.updateOrderStatus(order.getOrderId(), OrderStatus.DELIVERED);
                
                System.out.println("\n[✓] Order has been delivered. Enjoy your meal!");
            }
        }
        System.out.println("\nGoodbye! See you again soon.");
        sc.close();
    }

    // --- UI Helper Methods ---

    private static void printHeader(String title) {
        String border = "==================================================";
        System.out.println("\n" + border);
        System.out.println("  " + title.toUpperCase());
        System.out.println(border);
    }

    private static void printSectionHeader(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    private static String readString(Scanner sc, String prompt) {
        System.out.print(prompt + ": ");
        String input = sc.nextLine().trim();
        while (input.isEmpty()) {
            System.out.print("[!] Input cannot be empty. " + prompt + ": ");
            input = sc.nextLine().trim();
        }
        return input;
    }

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " [" + min + "-" + max + "]: ");
            try {
                String input = sc.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("[!] Please enter a number.");
                    continue;
                }
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) return val;
                System.out.println("[!] Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a valid number.");
            }
        }
    }
}
