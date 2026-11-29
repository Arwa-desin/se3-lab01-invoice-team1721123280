package facade;
import state.Order;
public class NotificationService {

public void sendNotification(Order order, String message) {
    System.out.println("[Notification] Order " + order.getId() + ": " + message);
}
}
