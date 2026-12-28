import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class RestaurantGUI extends JFrame {
    private static final Color BG = new Color(246, 244, 240);
    private static final Color DARK = new Color(34, 30, 27);
    private static final Color ACCENT = new Color(194, 65, 12);
    private static final Color GREEN = new Color(21, 128, 61);
    private static final Color RED = new Color(185, 28, 28);

    private RestaurantSystem restaurant = new RestaurantSystem();
    private final DefaultTableModel orderListModel = model("Order ID", "Customer", "Table", "Items", "Order Time");
    private final DefaultTableModel foodQueueModel = model("Position", "Order ID", "Food Request Count", "Request Time");
    private final DefaultTableModel completedStackModel = model("Level", "Order ID", "Customer", "Completion Time");
    private final JTable orderListTable = table(orderListModel);
    private final JTable foodQueueTable = table(foodQueueModel);
    private final JTable completedStackTable = table(completedStackModel);
    private final JLabel countsLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Ready.");

    public RestaurantGUI() {
        super("Restaurant Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 560);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Restaurant Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        countsLabel.setForeground(new Color(214, 208, 200));
        JPanel left = new JPanel(new BorderLayout(0, 2));
        left.setOpaque(false);
        left.add(title, BorderLayout.NORTH);
        left.add(countsLabel, BorderLayout.SOUTH);
        header.add(left, BorderLayout.WEST);
        header.add(btn("Load Task 4 Data", new Color(64, 58, 53), Color.WHITE, this::loadTask4Data), BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBorder(new EmptyBorder(0, 12, 0, 12));
        tabs.addTab("CURRENT ORDERS", buildOrderListTab());
        tabs.addTab("FOOD QUEUE", buildFoodQueueTab());
        tabs.addTab("COMPLETED ORDERS", buildCompletedStackTab());

        statusLabel.setBorder(new EmptyBorder(6, 14, 8, 14));
        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(BG);
        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(root);
        loadTask4Data();
    }

    private JPanel buildOrderListTab() {
        JTextField orderIdField = new JTextField(5), customerNameField = new JTextField(8);
        JTextField tableNumberField = new JTextField(3), itemCountField = new JTextField(3);
        JTextField orderTimeField = new JTextField(5), findIdField = new JTextField(5);

        JPanel form = row("Order ID:", orderIdField, "Customer:", customerNameField, "Table:", tableNumberField,
            "Items:", itemCountField, "Order Time:", orderTimeField,
            btn("addOrder", ACCENT, Color.WHITE, () -> act(() -> {
                int orderId = parsePos(orderIdField, "Order ID");
                String customerName = customerNameField.getText().trim();
                if (customerName.isEmpty() || restaurant.getOrderList().findOrder(orderId) != null)
                    throw new IllegalArgumentException("Unique Order ID and Customer required.");
                int tableNumber = parsePos(tableNumberField, "Table");
                int itemCount = parsePos(itemCountField, "Items");
                long orderTime = parsePos(orderTimeField, "Order Time");
                restaurant.addOrder(new Order(orderId, customerName, tableNumber, itemCount, orderTime));
                clear(orderIdField, customerNameField, tableNumberField, itemCountField, orderTimeField);
                statusLabel.setText("Added Order ID: " + orderId + " (" + customerName + ").");
            })));

        JPanel bar = row("Order ID:", findIdField,
            btn("findOrder", Color.WHITE, DARK, () -> act(() -> {
                Order found = restaurant.getOrderList().findOrder(parsePos(findIdField, "Order ID"));
                if (found == null) { statusLabel.setText("Order not found."); return; }
                for (int i = 0; i < orderListModel.getRowCount(); i++)
                    if (orderListModel.getValueAt(i, 0).equals(found.getOrderId()))
                        orderListTable.setRowSelectionInterval(i, i);
                statusLabel.setText("Order found: " + found.getOrderId() + " - " + found.getCustomerName()
                    + " (Table: " + found.getTableNumber() + ", Order Time: " + found.getOrderTime() + ")");
            })),
            btn("sortOrders", Color.WHITE, DARK, () -> {
                restaurant.sortOrders(); refresh();
                statusLabel.setText("Sorted by waiting time (orderTime).");
            }),
            btn("addFoodRequest", new Color(180, 83, 9), Color.WHITE, () -> {
                Order selected = selectedOrder(); if (selected == null) return;
                restaurant.addFoodRequest(new FoodRequest(selected.getOrderId(), selected.getItemCount(), selected.getOrderTime()));
                refresh(); statusLabel.setText("Enqueued FoodRequest for Order ID: " + selected.getOrderId());
            }),
            btn("removeOrder", RED, Color.WHITE, () -> {
                Order selected = selectedOrder(); if (selected == null) return;
                restaurant.getOrderList().removeOrder(selected.getOrderId());
                refresh(); statusLabel.setText("Order removed: " + selected.getOrderId());
            }));
        return tab(form, bar, orderListTable);
    }

    private JPanel buildFoodQueueTab() {
        JTextField orderIdField = new JTextField(6), foodRequestCountField = new JTextField(5);
        JTextField requestTimeField = new JTextField(6);

        JPanel form = row("Order ID:", orderIdField, "Food Request Count:", foodRequestCountField,
            "Request Time:", requestTimeField,
            btn("enqueue", ACCENT, Color.WHITE, () -> act(() -> {
                int orderId = parsePos(orderIdField, "Order ID");
                int foodRequestCount = parsePos(foodRequestCountField, "Food Request Count");
                long requestTime = parsePos(requestTimeField, "Request Time");
                restaurant.addFoodRequest(new FoodRequest(orderId, foodRequestCount, requestTime));
                clear(orderIdField, foodRequestCountField, requestTimeField);
                statusLabel.setText("Enqueued Order ID: " + orderId);
            })));

        JPanel bar = row(
            btn("processFoodRequest", GREEN, Color.WHITE, () -> {
                FoodRequest front = restaurant.getFoodQueue().peek();
                if (front == null) { statusLabel.setText("Queue is empty."); return; }
                Order match = restaurant.getOrderList().findOrder(front.getOrderId());
                restaurant.processFoodRequest();
                refresh();
                statusLabel.setText(match != null ? "Order processed. (Order ID: " + match.getOrderId() + ")"
                    : "Order not found. (Dequeued Order ID: " + front.getOrderId() + ")");
            }),
            btn("dequeue", Color.WHITE, DARK, () -> {
                FoodRequest req = restaurant.getFoodQueue().dequeue(); refresh();
                statusLabel.setText(req == null ? "Queue is empty." : "Dequeued Order ID: " + req.getOrderId());
            }));
        return tab(form, bar, foodQueueTable);
    }

    private JPanel buildCompletedStackTab() {
        JTextField orderIdField = new JTextField(6), customerNameField = new JTextField(10);
        JTextField completionTimeField = new JTextField(6);

        JPanel form = row("Order ID:", orderIdField, "Customer:", customerNameField,
            "Completion Time:", completionTimeField,
            btn("push", GREEN, Color.WHITE, () -> act(() -> {
                int orderId = parsePos(orderIdField, "Order ID");
                String customerName = customerNameField.getText().trim();
                if (customerName.isEmpty()) throw new IllegalArgumentException("Customer required.");
                long completionTime = parsePos(completionTimeField, "Completion Time");
                restaurant.addCompletedOrder(new CompletedOrderRecord(orderId, customerName, completionTime));
                clear(orderIdField, customerNameField, completionTimeField);
                statusLabel.setText("Pushed CompletedOrderRecord: " + orderId + " (" + customerName + ")");
            })));

        JPanel bar = row(
            btn("peek", Color.WHITE, DARK, () -> {
                CompletedOrderRecord top = restaurant.getCompletedStack().peek();
                statusLabel.setText(top == null ? "Stack is empty."
                    : "Last completed order: " + top.getOrderId() + " - " + top.getCustomerName()
                        + " (Completion Time: " + top.getCompletionTime() + ")");
            }),
            btn("pop", RED, Color.WHITE, () -> {
                CompletedOrderRecord rec = restaurant.getCompletedStack().pop(); refresh();
                statusLabel.setText(rec == null ? "Stack is empty."
                    : "Popped Order ID: " + rec.getOrderId() + " (" + rec.getCustomerName() + ")");
            }));
        return tab(form, bar, completedStackTable);
    }

    private void loadTask4Data() {
        restaurant = new RestaurantSystem();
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
        restaurant.addCompletedOrder(new CompletedOrderRecord(501, "Zeynep", 600L));
        restaurant.addCompletedOrder(new CompletedOrderRecord(502, "Burak", 700L));
        refresh();
        statusLabel.setText("Loaded Task 4 values from Main.java.");
    }

    private void refresh() {
        Order[] orders = restaurant.getOrderList().toArray();
        FoodRequest[] queue = restaurant.getFoodQueue().toArray();
        CompletedOrderRecord[] stack = restaurant.getCompletedStack().toArray();
        orderListModel.setRowCount(0); foodQueueModel.setRowCount(0); completedStackModel.setRowCount(0);
        for (Order o : orders)
            orderListModel.addRow(new Object[]{o.getOrderId(), o.getCustomerName(), o.getTableNumber(), o.getItemCount(), o.getOrderTime()});
        for (int i = 0; i < queue.length; i++)
            foodQueueModel.addRow(new Object[]{i == 0 ? "front" : i, queue[i].getOrderId(), queue[i].getFoodRequestCount(), queue[i].getRequestTime()});
        for (int i = 0; i < stack.length; i++)
            completedStackModel.addRow(new Object[]{i == 0 ? "top" : i, stack[i].getOrderId(), stack[i].getCustomerName(), stack[i].getCompletionTime()});
        countsLabel.setText("CURRENT ORDERS: " + orders.length + "  |  FOOD QUEUE: " + queue.length + "  |  COMPLETED ORDERS: " + stack.length);
    }

    private Order selectedOrder() {
        int r = orderListTable.getSelectedRow();
        if (r < 0) { statusLabel.setText("Select an order row first."); return null; }
        return restaurant.getOrderList().findOrder((Integer) orderListModel.getValueAt(r, 0));
    }

    private void act(Runnable r) {
        try { r.run(); refresh(); } catch (IllegalArgumentException e) { statusLabel.setText("Error: " + e.getMessage()); }
    }

    private static int parsePos(JTextField f, String label) {
        try { int v = Integer.parseInt(f.getText().trim()); if (v <= 0) throw new NumberFormatException(); return v; }
        catch (NumberFormatException e) { throw new IllegalArgumentException(label + " must be a positive integer."); }
    }

    private static void clear(JTextField... fs) { for (JTextField f : fs) f.setText(""); }
    private static JPanel tab(JPanel form, JPanel bar, JTable t) {
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(form, BorderLayout.NORTH); top.add(bar, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout(0, 6)); p.setBackground(BG);
        p.setBorder(new EmptyBorder(8, 6, 6, 6));
        p.add(top, BorderLayout.NORTH); p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }
    private static JPanel row(Object... xs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4)); p.setOpaque(false);
        for (Object x : xs) p.add(x instanceof String ? new JLabel((String) x) : (Component) x);
        return p;
    }
    private static DefaultTableModel model(String... c) {
        return new DefaultTableModel(c, 0) { public boolean isCellEditable(int r, int k) { return false; } };
    }
    private static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m); t.setRowHeight(28); t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        return t;
    }
    private static JButton btn(String text, Color bg, Color fg, Runnable onClick) {
        JButton b = new JButton(text); b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setMargin(new Insets(5, 11, 5, 11)); b.addActionListener(e -> onClick.run());
        return b;
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new RestaurantGUI().setVisible(true)); }
}
