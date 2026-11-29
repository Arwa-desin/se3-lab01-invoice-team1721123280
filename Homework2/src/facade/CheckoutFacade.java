package facade;
import state.Order;
import strategy.PaymentStrategy;
public class CheckoutFacade {

        private final InventoryService inventoryService;
        private final ShippingService shippingService;
        private final NotificationService notificationService;

        public CheckoutFacade() {
            this.inventoryService = new InventoryService();
            this.shippingService = new ShippingService();
            this.notificationService = new NotificationService();
        }

        public boolean placeOrder(Order order, PaymentStrategy paymentStrategy) {
            System.out.println("\n========== [Facade] Starting Checkout for Order " + order.getId() + " ==========");

            // 1. التأكد أن الطلب في حالة Pending قبل بدء عملية الشراء
            if (!"Pending".equals(order.getStatus())) {
                System.out.println("[Facade] Checkout aborted: Order " + order.getId()
                        + " is currently '" + order.getStatus() + "' (must be Pending).");
                return false;
            }

            // 2. فحص توفر المنتج في المخزون
            if (!inventoryService.checkStock(order)) {
                notificationService.sendNotification(order, "Product is out of stock.");
                return false;
            }

            // 3. تعيين طريقة الدفع (Strategy أو Adapter) إذا تم تمريرها
            if (paymentStrategy != null) {
                order.setPaymentStrategy(paymentStrategy);
            }

            // 4. تنفيذ الدفع وتحديث حالة الطلب (Pending -> Paid)
            order.pay();
            if (!"Paid".equals(order.getStatus())) {
                notificationService.sendNotification(order, "Checkout failed during payment.");
                return false;
            }

            // 5. تجهيز الشحن وتحديث حالة الطلب (Paid -> Shipped)
            shippingService.shipOrder(order);
            order.ship();

            // 6. إرسال إشعار النجاح للعميل
            notificationService.sendNotification(order,
                    "Order placed, paid, and shipped successfully! Current status: " + order.getStatus());

            System.out.println("========== [Facade] Checkout Completed Successfully ==========\n");
            return true;
        }
}
