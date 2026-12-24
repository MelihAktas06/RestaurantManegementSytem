public class OrderLinkedList {

    private Node head;

    // Constructor
    public OrderLinkedList() {
        this.head = null;
    }

    // Add a new order
    public void addOrder(Order order) {

        Node newNode = new Node(order);

        if (head == null) {
            head = newNode;
        } else {
            Node current = head;

            while (current.next != null) {
                current = current.next;
            }

            current.next = newNode;
        }

        System.out.println("Order added successfully.");
    }

    // Display all orders
    public void displayOrders() {

        if (head == null) {
            System.out.println("No orders found.");
            return;
        }

        Node current = head;

        while (current != null) {
            System.out.println("Order ID: " + current.data.getOrderId());
            System.out.println("Product: " + current.data.getMenuItem().getn
            
            ame());
            System.out.println("Quantity: " + current.data.getPiece());
            System.out.println("Total Price: " + current.data.getTotalPrice() + " TL");
            System.out.println("------------------------");

            current = current.next;
        }
    }

    // Search for an order
    public Order searchOrder(int orderId) {

        Node current = head;

        while (current != null) {

            if (current.data.getOrderId() == orderId) {
                return current.data;
            }

            current = current.next;
        }

        return null;
    }

    // Delete an order
    public boolean deleteOrder(int orderId) {

        if (head == null) {
            return false;
        }

        if (head.data.getOrderId() == orderId) {
            head = head.next;
            System.out.println("Order deleted successfully.");
            return true;
        }

        Node current = head;

        while (current.next != null) {

            if (current.next.data.getOrderId() == orderId) {
                current.next = current.next.next;
                System.out.println("Order deleted successfully.");
                return true;
            }

            current = current.next;
        }

        System.out.println("Order not found.");
        return false;
    }
}