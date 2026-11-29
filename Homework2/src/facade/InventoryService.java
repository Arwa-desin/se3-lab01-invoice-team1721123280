package facade;
import state.Order;
public class InventoryService {
    public boolean checkStock(Order order) {
        System.out.println("[Inventory] Checking stock for '" + order.getProductName()
                + "' (Order " + order.getId() + ")... Available!");
        return true;
    }
}
