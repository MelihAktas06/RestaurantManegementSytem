
public class OrderLinkedList {
    private Node head;

    public OrderLinkedList() {
        head = null;
    }

    public void addOrder(Order order) {
        Node newNode = new Node(order);

        if (head == null) {
            head = newNode;
        } else {
            Node temp = head;

            while (temp.next != null) {
                temp = temp.next;
            }

            temp.next = newNode;
        }
    }

    public void removeOrder(int orderId) {
        if (head == null) {
            System.out.println("Order list is empty.");
            return;
        }

        if (((Order) head.data).getOrderId() == orderId) {
            head = head.next;
            System.out.println("Order removed.");
            return;
        }

        Node temp = head;

        while (temp.next != null) {
            Order order = (Order) temp.next.data;

            if (order.getOrderId() == orderId) {
                temp.next = temp.next.next;
                System.out.println("Order removed.");
                return;
            }

            temp = temp.next;
        }

        System.out.println("Order not found.");
    }

    public Order findOrder(int orderId) {
        Node temp = head;

        while (temp != null) {
            Order order = (Order) temp.data;

            if (order.getOrderId() == orderId) {
                return order;
            }

            temp = temp.next;
        }

        return null;
    }

    public void printList() {
        Node temp = head;

        if (head == null) {
            System.out.println("Order list is empty.");
            return;
        }

        while (temp != null) {
            Order order = (Order) temp.data;
            order.printOrder();
            System.out.println("----------------");
            temp = temp.next;
        }
    }

    public void sortByWaitingTime() {
        int count = 0;
        Node temp = head;

        while (temp != null) {
            count++;
            temp = temp.next;
        }

        for (int i = 0; i < count - 1; i++) {
            Node current = head;

            for (int j = 0; j < count - 1 - i; j++) {
                Order first = (Order) current.data;
                Order second = (Order) current.next.data;

                if (first.getOrderTime() > second.getOrderTime()) {
                    Object value = current.data;
                    current.data = current.next.data;
                    current.next.data = value;
                }

                current = current.next;
            }
        }
    }

    public Order[] toArray() {
        java.util.ArrayList<Order> out = new java.util.ArrayList<>();
        for (Node t = head; t != null; t = t.next) out.add((Order) t.data);
        return out.toArray(new Order[0]);
    }
}
