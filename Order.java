public class Order {

    private int orderId;
    private MenuItem menuItem;
    private int piece;

    // Constructor
    public Order(int orderId, MenuItem menuItem, int piece) {
        this.orderId = orderId;
        this.menuItem = menuItem;
        this.piece = piece;
    }

    // Getters
    public int getOrderId() {
        return orderId;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getPiece() {
        return piece;
    }
    // Calculate the total price of the order
    public double getTotalPrice() {
        return menuItem.getprice() *piece;
    }
}