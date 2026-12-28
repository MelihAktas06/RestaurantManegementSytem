
public class RestaurantSystem {
    private OrderLinkedList orderList;
    private FoodQueue foodQueue;
    private CompletedOrderStack completedStack;

    public RestaurantSystem() {
        orderList = new OrderLinkedList();
        foodQueue = new FoodQueue();
        completedStack = new CompletedOrderStack();
    }

    public void addOrder(Order order) {
        orderList.addOrder(order);
    }

    public void addFoodRequest(FoodRequest request) {
        foodQueue.enqueue(request);
    }

    public void addCompletedOrder(CompletedOrderRecord record) {
        completedStack.push(record);
    }

    public void processFoodRequest() {
        FoodRequest request = foodQueue.dequeue();

        if (request == null) {
            return;
        }

        Order order = orderList.findOrder(request.getOrderId());

        if (order != null) {
            orderList.removeOrder(order.getOrderId());
            System.out.println("Order processed.");
        } else {
            System.out.println("Order not found.");
        }
    }

    public void sortOrders() {
        orderList.sortByWaitingTime();
    }

    public void printSystemState() {
        System.out.println("\nCURRENT ORDERS");
        orderList.printList();

        System.out.println("\nFOOD QUEUE");
        foodQueue.printQueue();

        System.out.println("\nCOMPLETED ORDERS");
        completedStack.printStack();
    }

    public OrderLinkedList getOrderList() { return orderList; }
    public FoodQueue getFoodQueue() { return foodQueue; }
    public CompletedOrderStack getCompletedStack() { return completedStack; }
}
