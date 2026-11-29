
import adapter.PayPalAdapter;
import decorator.BasicOrderService;
import decorator.CachingOrderService;
import decorator.LoggingOrderService;
import decorator.OrderService;
import facade.CheckoutFacade;
import state.Order;
import strategy.CardPayment;
import strategy.CashOnDelivery;
import strategy.PaymentStrategy;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

    public class Main {
        private static final Scanner scanner = new Scanner(System.in);
        private static final Map<String, Order> orders = new LinkedHashMap<>();
        private static final CheckoutFacade checkoutFacade = new CheckoutFacade();
        private static final OrderService orderService =
                new LoggingOrderService(new CachingOrderService(new BasicOrderService(orders)));

        private static Order currentOrder = null;
        private static int orderCounter = 101;

        public static void main(String[] args) {
            System.out.println("====================================================");
            System.out.println("   E-Commerce Order Management System (HW2)         ");
            System.out.println("   Patterns: State | Strategy | Adapter | Decorator | Facade");
            System.out.println("====================================================");

            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        createNewOrder();
                        break;
                    case "2":
                        choosePaymentMethod();
                        break;
                    case "3":
                        quickCheckoutFacade();
                        break;
                    case "4":
                        if (ensureOrderExists()) currentOrder.pay();
                        break;
                    case "5":
                        if (ensureOrderExists()) currentOrder.ship();
                        break;
                    case "6":
                        if (ensureOrderExists()) currentOrder.deliver();
                        break;
                    case "7":
                        if (ensureOrderExists()) currentOrder.cancel();
                        break;
                    case "8":
                        showLiveOrderStatus();
                        break;
                    case "9":
                        fetchDetailsWithDecorator();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Exiting system. Goodbye!");
                        break;
                    default:
                        System.out.println("[Error] Invalid option. Please enter a number from 0 to 9.");
                }
            }
            scanner.close();
        }

        private static void printMenu() {
            String activeInfo = (currentOrder == null)
                    ? "None"
                    : currentOrder.getId() + " (" + currentOrder.getProductName() + " - " + currentOrder.getStatus() + ")";

            System.out.println("\n----------------------------------------------------");
            System.out.println("Active Order: " + activeInfo);
            System.out.println("----------------------------------------------------");
            System.out.println("1. Create New Order");
            System.out.println("2. Choose / Change Payment Method (Strategy & Adapter)");
            System.out.println("3. Quick Checkout via Facade (placeOrder)");
            System.out.println("4. Pay Order (State + Strategy)");
            System.out.println("5. Ship Order (State)");
            System.out.println("6. Deliver Order (State)");
            System.out.println("7. Cancel Order (State)");
            System.out.println("8. Show Live Order Status");
            System.out.println("9. Fetch Order Details (Decorator: Logging + Caching)");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");
        }

        private static void createNewOrder() {
            System.out.print("Enter product name: ");
            String productName = scanner.nextLine().trim();
            if (productName.isEmpty()) {
                productName = "Laptop";
            }

            double amount = readPositiveDouble("Enter order amount ($): ");
            String orderId = "ORD-" + (orderCounter++);

            currentOrder = new Order(orderId, productName, amount);
            orders.put(orderId, currentOrder);
            System.out.println("[Created] " + currentOrder);
        }

        private static void choosePaymentMethod() {
            if (!ensureOrderExists()) return;

            PaymentStrategy strategy = promptPaymentStrategy();
            if (strategy != null) {
                currentOrder.setPaymentStrategy(strategy);
                System.out.println("[Strategy] Payment method for " + currentOrder.getId()
                        + " set to: " + strategy.getName());
            }
        }

        private static void quickCheckoutFacade() {
            if (!ensureOrderExists()) return;

            PaymentStrategy strategy = currentOrder.getPaymentContext().getPaymentStrategy();
            if (strategy == null) {
                System.out.println("[Info] No payment method selected yet. Please choose one for Checkout:");
                strategy = promptPaymentStrategy();
                if (strategy == null) return;
            }
            checkoutFacade.placeOrder(currentOrder, strategy);
        }

        private static void showLiveOrderStatus() {
            if (!ensureOrderExists()) return;
            System.out.println("[Live Status] " + currentOrder);
        }

        private static void fetchDetailsWithDecorator() {
            if (orders.isEmpty()) {
                System.out.println("[Error] No orders exist yet. Create an order first (option 1).");
                return;
            }
            System.out.print("Enter Order ID (press Enter for active order " + currentOrder.getId() + "): ");
            String inputId = scanner.nextLine().trim();
            String targetId = inputId.isEmpty() ? currentOrder.getId() : inputId;

            String details = orderService.getOrderDetails(targetId);
            System.out.println("[Result] " + details);
        }

        private static PaymentStrategy promptPaymentStrategy() {
            System.out.println("  Choose Payment Method:");
            System.out.println("  1) Credit/Debit Card (Strategy)");
            System.out.println("  2) Cash On Delivery (Strategy)");
            System.out.println("  3) PayPal (Adapter -> ExternalPayPalLib)");
            System.out.print("  Your choice: ");
            String method = scanner.nextLine().trim();

            switch (method) {
                case "1":
                    System.out.print("  Enter card number (at least 4 digits): ");
                    String cardNum = scanner.nextLine().trim();
                    if (cardNum.length() < 4) {
                        cardNum = "4111-1111-1111-1234";
                        System.out.println("  [Info] Using default test card: " + cardNum);
                    }
                    return new CardPayment(cardNum);
                case "2":
                    return new CashOnDelivery();
                case "3":
                    return new PayPalAdapter();
                default:
                    System.out.println("  [Error] Invalid payment choice.");
                    return null;
            }
        }

        private static boolean ensureOrderExists() {
            if (currentOrder == null) {
                System.out.println("[Error] No active order. Please create an order first (option 1).");
                return false;
            }
            return true;
        }

        private static double readPositiveDouble(String prompt) {
            while (true) {
                System.out.print(prompt);
                try {
                    double val = Double.parseDouble(scanner.nextLine().trim());
                    if (val > 0) return val;
                    System.out.println("[Error] Amount must be greater than 0.");
                } catch (NumberFormatException e) {
                    System.out.println("[Error] Please enter a valid number (e.g., 150 or 99.5).");
                }
            }
        }
    }

