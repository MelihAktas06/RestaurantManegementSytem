public class Main {
    public static void main(String[] args) {

        // TASK 1: ORDER LIST
        System.out.println("TASK 1 - ORDER LIST");

        OrderLinkedList list = new OrderLinkedList();

        list.addOrder(new Order(101, "Ali", 1, 2, 100L));
        list.addOrder(new Order(102, "Ahmet", 2, 3, 200L));
        list.addOrder(new Order(103, "Mehmet", 3, 1, 300L));
        list.addOrder(new Order(104, "Ayse", 4, 2, 400L));
        list.addOrder(new Order(105, "Fatma", 5, 4, 500L));

        list.removeOrder(103);

        Order found = list.findOrder(104);

        if (found != null) {
            System.out.println("Order found:");
            found.printOrder();
        }

        list.printList();


        // TASK 2: FOOD QUEUE
        System.out.println("\nTASK 2 - FOOD QUEUE");

        FoodQueue queue = new FoodQueue();

        for (int i = 1; i <= 8; i++) {
            queue.enqueue(new FoodRequest(200 + i, i, i * 100L));
        }

        queue.dequeue();
        queue.dequeue();
        queue.dequeue();

        System.out.println("Queue size: " + queue.size());

        queue.printQueue();


        // TASK 3: COMPLETED ORDER STACK
        System.out.println("\nTASK 3 - COMPLETED ORDER STACK");

        CompletedOrderStack stack = new CompletedOrderStack();

        stack.push(new CompletedOrderRecord(301, "Ali", 100L));
        stack.push(new CompletedOrderRecord(302, "Ahmet", 200L));
        stack.push(new CompletedOrderRecord(303, "Mehmet", 300L));
        stack.push(new CompletedOrderRecord(304, "Ayse", 400L));
        stack.push(new CompletedOrderRecord(305, "Fatma", 500L));

        CompletedOrderRecord lastOrder = stack.peek();

        if (lastOrder != null) {
            System.out.println("Last completed order:");
            lastOrder.showRecord();
        }

        stack.pop();
        stack.pop();

        stack.printStack();


        // TASK 4: RESTAURANT SYSTEM
        System.out.println("\nTASK 4 - RESTAURANT SYSTEM");

        RestaurantSystem restaurant = new RestaurantSystem();

        restaurant.addOrder(new Order(401, "Ali", 1, 2, 100L));
        restaurant.addOrder(new Order(402, "Ahmet", 2, 3, 200L));
        restaurant.addOrder(new Order(403, "Mehmet", 3, 1, 300L));
        restaurant.addOrder(new Order(404, "Ayse", 4, 2, 400L));
        restaurant.addOrder(new Order(405, "Fatma", 5, 4, 500L));
        restaurant.addOrder(new Order(406, "Can", 6, 2, 600L));
        restaurant.addOrder(new Order(407, "Ece", 7, 1, 700L));
        restaurant.addOrder(new Order(408, "Mert", 8, 3, 800L));
        restaurant.addOrder(new Order(409, "Deniz", 9, 2, 900L));
        restaurant.addOrder(new Order(410, "Eren", 10, 1, 1000L));

        restaurant.addFoodRequest(new FoodRequest(401, 2, 100L));
        restaurant.addFoodRequest(new FoodRequest(402, 3, 200L));
        restaurant.addFoodRequest(new FoodRequest(403, 1, 300L));
        restaurant.addFoodRequest(new FoodRequest(404, 2, 400L));
        restaurant.addFoodRequest(new FoodRequest(405, 4, 500L));

        restaurant.addCompletedOrder(
            new CompletedOrderRecord(501, "Zeynep", 600L)
        );

        restaurant.addCompletedOrder(
            new CompletedOrderRecord(502, "Burak", 700L)
        );

        restaurant.processFoodRequest();
        restaurant.processFoodRequest();
        restaurant.processFoodRequest();
        restaurant.processFoodRequest();

        System.out.println("\nBEFORE SORTING");

        restaurant.printSystemState();

        restaurant.sortOrders();

        System.out.println("\nAFTER SORTING");

        restaurant.printSystemState();
    }
}