public class FoodQueue {
    private Node front;
    private Node rear;
    private int count;

    public FoodQueue() {
        front = null;
        rear = null;
        count = 0;
    }

    public void enqueue(FoodRequest request) {
        Node newNode = new Node(request);

        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }

        count++;
    }

    public FoodRequest dequeue() {
        if (front == null) {
            System.out.println("Queue is empty.");
            return null;
        }

        FoodRequest request = (FoodRequest) front.data;

        front = front.next;

        if (front == null) {
            rear = null;
        }

        count--;

        return request;
    }

    public int size() {
        return count;
    }

    public void printQueue() {
        Node temp = front;

        if (front == null) {
            System.out.println("Queue is empty.");
            return;
        }

        while (temp != null) {
            FoodRequest request = (FoodRequest) temp.data;

            request.showRequest();

            System.out.println("----------------");

            temp = temp.next;
        }
    }
}