package facade;
import state.Order;
public class ShippingService {
    public void shipOrder(Order order) {
        System.out.println("[Shipping] Preparing shipment for '" + order.getProductName()
                + "' (Order " + order.getId() + ")...");
    }
}
