// Display total revenue
public void displayTotalRevenue() {

    double totalRevenue = orders.calculateTotalRevenue();

    System.out.println("Total Revenue: " + totalRevenue + " TL");
}