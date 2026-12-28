public class FoodRequest {
    private int orderId;
    private int foodRequestCount;
    private long requestTime;

    public FoodRequest(int orderId, int foodRequestCount, long requestTime) {
        this.orderId = orderId;
        this.foodRequestCount = foodRequestCount;
        this.requestTime = requestTime;
    }

    public int getOrderId() {
        return orderId;
    }

    public long getRequestTime() { return requestTime; }
    public int getFoodRequestCount() { return foodRequestCount; }

    public void showRequest() {
        System.out.println("Order ID: " + orderId);
        System.out.println("Food Request Count: " + foodRequestCount);
        System.out.println("Request Time: " + requestTime);
    }
}