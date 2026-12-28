public class CompletedOrderStack {
    private Node top;

    public CompletedOrderStack() {
        top = null;
    }

    public void push(CompletedOrderRecord record) {
        Node newNode = new Node(record);

        newNode.next = top;
        top = newNode;
    }

    public CompletedOrderRecord pop() {
        if (top == null) {
            System.out.println("Stack is empty.");
            return null;
        }

        CompletedOrderRecord record = (CompletedOrderRecord) top.data;
        top = top.next;

        return record;
    }

    public CompletedOrderRecord peek() {
        if (top == null) {
            System.out.println("Stack is empty.");
            return null;
        }

        return (CompletedOrderRecord) top.data;
    }

    public void printStack() {
        Node temp = top;

        if (temp == null) {
            System.out.println("Stack is empty.");
            return;
        }

        while (temp != null) {
            CompletedOrderRecord record =
                (CompletedOrderRecord) temp.data;

            record.showRecord();
            System.out.println("----------------");
            temp = temp.next;
        }
    }

    public CompletedOrderRecord[] toArray() {
        java.util.ArrayList<CompletedOrderRecord> out = new java.util.ArrayList<>();
        for (Node t = top; t != null; t = t.next) out.add((CompletedOrderRecord) t.data);
        return out.toArray(new CompletedOrderRecord[0]);
    }
}