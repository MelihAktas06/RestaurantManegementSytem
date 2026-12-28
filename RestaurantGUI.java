import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
public class RestaurantGUI extends JFrame {
    private static final Color BG = new Color(245, 242, 236);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(224, 217, 206);
    private static final Color DARK = new Color(30, 26, 23);
    private static final Color MUTED = new Color(108, 100, 91);
    private static final Color ALT = new Color(250, 248, 244);
    private static final Color SEL = new Color(255, 237, 224);
    private static final Color BTN_SOFT = new Color(242, 238, 232);
    private static final Color ACCENT = new Color(194, 65, 12);
    private static final Color AMBER = new Color(180, 83, 9);
    private static final Color GREEN = new Color(21, 128, 61);
    private static final Color RED = new Color(185, 28, 28);
    private static final Font SANS = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Font SANS_B = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    private static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 11);
    private RestaurantSystem restaurant = new RestaurantSystem();
    private final DefaultTableModel orderListModel = model("Order ID", "Customer", "Table", "Items", "Order Time");
    private final DefaultTableModel foodQueueModel = model("Position", "Order ID", "Food Request Count", "Request Time");
    private final DefaultTableModel completedStackModel = model("Level", "Order ID", "Customer", "Completion Time");
    private final JTable orderListTable = styledTable(orderListModel, new int[]{0, 2, 3, 4});
    private final JTable foodQueueTable = styledTable(foodQueueModel, new int[]{1, 2, 3});
    private final JTable completedStackTable = styledTable(completedStackModel, new int[]{1, 3});
    private final JLabel ordersBadge = pill("10", new Color(255, 241, 231), ACCENT);
    private final JLabel queueBadge = pill("5", new Color(254, 243, 199), AMBER);
    private final JLabel stackBadge = pill("2", new Color(236, 253, 243), GREEN);
    private final JLabel listChain = chainLabel(ACCENT);
    private final JLabel queueChain = chainLabel(AMBER);
    private final JLabel stackChain = chainLabel(GREEN);
    private final JTextArea logArea = new JTextArea(2, 40);
    public RestaurantGUI() {
        super("Restaurant Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1160, 710);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(BG);
        root.add(buildHeader(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(10, 8));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 12, 10, 12));
        JPanel split = new JPanel(new GridLayout(1, 2, 10, 0));
        split.setOpaque(false);
        split.add(buildOrderListCard());
        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        JPanel queueCard = buildFoodQueueCard();
        JPanel stackCard = buildCompletedStackCard();
        stackCard.setPreferredSize(new Dimension(0, 234));
        right.add(queueCard, BorderLayout.CENTER);
        right.add(stackCard, BorderLayout.SOUTH);
        split.add(right);
        body.add(split, BorderLayout.CENTER);
        body.add(buildLogBar(), BorderLayout.SOUTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        loadTask4Data();
    }
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel("Restaurant Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        JLabel sub = new JLabel("OrderLinkedList  ·  FoodQueue  ·  CompletedOrderStack");
        sub.setForeground(new Color(175, 168, 160));
        sub.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        JPanel left = new JPanel(new BorderLayout(0, 1)); left.setOpaque(false);
        left.add(title, BorderLayout.NORTH); left.add(sub, BorderLayout.SOUTH);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2)); right.setOpaque(false);
        right.add(btn("Load Task 4 Data", new Color(62, 56, 51), Color.WHITE, this::loadTask4Data));
        right.add(btn("processFoodRequest", ACCENT, Color.WHITE, this::handleProcessFoodRequest));
        header.add(left, BorderLayout.WEST); header.add(right, BorderLayout.EAST);
        return header;
    }
    private JPanel buildOrderListCard() {
        JTextField orderIdF = input(), customerF = input(), tableF = input(), itemsF = input(), timeF = input(), findF = input(5);
        JPanel form = formBar(btn("addOrder", ACCENT, Color.WHITE, () -> act(() -> {
                int orderId = parsePos(orderIdF, "Order ID");
                String customerName = customerF.getText().trim();
                if (customerName.isEmpty() || restaurant.getOrderList().findOrder(orderId) != null)
                    throw new IllegalArgumentException("Unique Order ID and Customer required.");
                restaurant.addOrder(new Order(orderId, customerName, parsePos(tableF, "Table"), parsePos(itemsF, "Items"), parsePos(timeF, "Order Time")));
                clear(orderIdF, customerF, tableF, itemsF, timeF);
                log("addOrder -> Order ID: " + orderId + ", Customer: " + customerName);
            })),
            field("Order ID", orderIdF), field("Customer", customerF), field("Table", tableF),
            field("Items", itemsF), field("Order Time", timeF));
        JPanel actions = compactRow(label("ID:"), findF,
            btn("findOrder", BTN_SOFT, DARK, () -> act(() -> {
                Order found = restaurant.getOrderList().findOrder(parsePos(findF, "Order ID"));
                if (found == null) { log("Order not found."); return; }
                for (int i = 0; i < orderListModel.getRowCount(); i++)
                    if (orderListModel.getValueAt(i, 0).equals(found.getOrderId())) orderListTable.setRowSelectionInterval(i, i);
                log("Order found: " + found.getOrderId() + " (" + found.getCustomerName() + ", Table " + found.getTableNumber() + ", Order Time " + found.getOrderTime() + ")");
            })),
            btn("sortOrders", BTN_SOFT, DARK, () -> { restaurant.sortOrders(); refresh(); log("sortOrders -> sorted by orderTime ascending."); }),
            btn("addFoodRequest", AMBER, Color.WHITE, () -> {
                Order s = selectedOrder(); if (s == null) return;
                restaurant.addFoodRequest(new FoodRequest(s.getOrderId(), s.getItemCount(), s.getOrderTime()));
                refresh(); log("addFoodRequest -> Order ID: " + s.getOrderId() + ", Count: " + s.getItemCount());
            }),
            btn("removeOrder", RED, Color.WHITE, () -> {
                Order s = selectedOrder(); if (s == null) return;
                restaurant.getOrderList().removeOrder(s.getOrderId());
                refresh(); log("Order removed. (Order ID: " + s.getOrderId() + ")");
            }));
        return card("CURRENT ORDERS", "OrderLinkedList (head -> tail)", ordersBadge, listChain, form, actions, orderListTable);
    }
    private JPanel buildFoodQueueCard() {
        JTextField orderIdF = input(), countF = input(), timeF = input();
        JPanel form = formBar(btn("enqueue", AMBER, Color.WHITE, () -> act(() -> {
                int orderId = parsePos(orderIdF, "Order ID");
                int count = parsePos(countF, "Food Request Count");
                restaurant.addFoodRequest(new FoodRequest(orderId, count, parsePos(timeF, "Request Time")));
                clear(orderIdF, countF, timeF);
                log("enqueue -> Order ID: " + orderId + ", Food Request Count: " + count);
            })),
            field("Order ID", orderIdF), field("Food Request Count", countF), field("Request Time", timeF));
        JPanel actions = compactRow(
            btn("processFoodRequest", GREEN, Color.WHITE, this::handleProcessFoodRequest),
            btn("dequeue", BTN_SOFT, DARK, () -> {
                FoodRequest req = restaurant.getFoodQueue().dequeue(); refresh();
                log(req == null ? "Queue is empty." : "dequeue -> Order ID: " + req.getOrderId());
            }));
        return card("FOOD QUEUE", "FoodQueue (FIFO: front -> rear)", queueBadge, queueChain, form, actions, foodQueueTable);
    }
    private JPanel buildCompletedStackCard() {
        JTextField orderIdF = input(), customerF = input(), timeF = input();
        JPanel form = formBar(btn("push", GREEN, Color.WHITE, () -> act(() -> {
                int orderId = parsePos(orderIdF, "Order ID");
                String customerName = customerF.getText().trim();
                if (customerName.isEmpty()) throw new IllegalArgumentException("Customer required.");
                restaurant.addCompletedOrder(new CompletedOrderRecord(orderId, customerName, parsePos(timeF, "Completion Time")));
                clear(orderIdF, customerF, timeF);
                log("push -> Completed Order ID: " + orderId + " (" + customerName + ")");
            })),
            field("Order ID", orderIdF), field("Customer", customerF), field("Completion Time", timeF));
        JPanel actions = compactRow(
            btn("peek", BTN_SOFT, DARK, () -> {
                CompletedOrderRecord top = restaurant.getCompletedStack().peek();
                log(top == null ? "Stack is empty." : "Last completed order -> Order ID: " + top.getOrderId() + ", Customer: " + top.getCustomerName() + ", Completion Time: " + top.getCompletionTime());
            }),
            btn("pop", RED, Color.WHITE, () -> {
                CompletedOrderRecord rec = restaurant.getCompletedStack().pop(); refresh();
                log(rec == null ? "Stack is empty." : "pop -> Order ID: " + rec.getOrderId() + " (" + rec.getCustomerName() + ")");
            }));
        return card("COMPLETED ORDERS", "CompletedOrderStack (LIFO: top -> null)", stackBadge, stackChain, form, actions, completedStackTable);
    }
    private JPanel buildLogBar() {
        JPanel panel = roundedCard();
        panel.setLayout(new BorderLayout(0, 3));
        panel.setBorder(new EmptyBorder(6, 12, 6, 12));
        JLabel hdr = new JLabel("ACTIVITY LOG"); hdr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10)); hdr.setForeground(MUTED);
        logArea.setEditable(false); logArea.setFont(MONO); logArea.setBackground(ALT); logArea.setForeground(DARK);
        logArea.setBorder(new EmptyBorder(4, 8, 4, 8));
        JScrollPane sc = new JScrollPane(logArea); sc.setBorder(new LineBorder(BORDER, 1));
        panel.add(hdr, BorderLayout.NORTH); panel.add(sc, BorderLayout.CENTER);
        return panel;
    }
    private void handleProcessFoodRequest() {
        FoodRequest front = restaurant.getFoodQueue().peek();
        if (front == null) { log("Queue is empty."); return; }
        Order match = restaurant.getOrderList().findOrder(front.getOrderId());
        restaurant.processFoodRequest(); refresh();
        log(match != null ? "Order processed. (Order ID: " + match.getOrderId() + ", " + match.getCustomerName() + ")" : "Order not found. (Dequeued Order ID: " + front.getOrderId() + ")");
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
        logArea.setText(""); refresh();
        log("Loaded Task 4 values from Main.java (10 orders, 5 food requests, 2 completed records).");
    }
    private void refresh() {
        Order[] orders = restaurant.getOrderList().toArray();
        FoodRequest[] queue = restaurant.getFoodQueue().toArray();
        CompletedOrderRecord[] stack = restaurant.getCompletedStack().toArray();
        orderListModel.setRowCount(0); foodQueueModel.setRowCount(0); completedStackModel.setRowCount(0);
        StringBuilder lc = new StringBuilder("head→"), qc = new StringBuilder("front→"), sc = new StringBuilder("top→");
        for (Order o : orders) { orderListModel.addRow(new Object[]{o.getOrderId(), o.getCustomerName(), o.getTableNumber(), o.getItemCount(), o.getOrderTime()}); lc.append(o.getOrderId()).append("→"); }
        for (int i = 0; i < queue.length; i++) { foodQueueModel.addRow(new Object[]{i == 0 ? "front" : (i == queue.length - 1 ? "rear" : i), queue[i].getOrderId(), queue[i].getFoodRequestCount(), queue[i].getRequestTime()}); qc.append(queue[i].getOrderId()).append(i < queue.length - 1 ? "→" : ""); }
        for (int i = 0; i < stack.length; i++) { completedStackModel.addRow(new Object[]{i == 0 ? "top" : i, stack[i].getOrderId(), stack[i].getCustomerName(), stack[i].getCompletionTime()}); sc.append(stack[i].getOrderId()).append("→"); }
        listChain.setText(lc.append("null").toString());
        queueChain.setText(queue.length == 0 ? "front/rear→null" : qc.append("←rear").toString());
        stackChain.setText(sc.append("null").toString());
        ordersBadge.setText(orders.length + " orders"); queueBadge.setText(queue.length + " queued"); stackBadge.setText(stack.length + " done");
    }
    private Order selectedOrder() {
        int r = orderListTable.getSelectedRow();
        if (r < 0) { log("Select an order row first."); return null; }
        return restaurant.getOrderList().findOrder((Integer) orderListModel.getValueAt(r, 0));
    }
    private void act(Runnable r) { try { r.run(); refresh(); } catch (IllegalArgumentException e) { log("Error: " + e.getMessage()); } }
    private void log(String msg) { logArea.append(msg + "\n"); logArea.setCaretPosition(logArea.getDocument().getLength()); }
    private static int parsePos(JTextField f, String lbl) {
        try { int v = Integer.parseInt(f.getText().trim()); if (v <= 0) throw new NumberFormatException(); return v; }
        catch (NumberFormatException e) { throw new IllegalArgumentException(lbl + " must be a positive integer."); }
    }
    private static void clear(JTextField... fs) { for (JTextField f : fs) f.setText(""); }
    private static JPanel roundedCard() {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D rr = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 10, 10);
                g2.setColor(CARD); g2.fill(rr); g2.setColor(BORDER); g2.draw(rr); g2.dispose();
            }
        };
        p.setOpaque(false); return p;
    }
    private static JPanel card(String title, String sub, JLabel badge, JLabel chain, JPanel form, JPanel actions, JTable tbl) {
        JPanel c = roundedCard(); c.setLayout(new BorderLayout(0, 4)); c.setBorder(new EmptyBorder(8, 11, 8, 11));
        JPanel head = new JPanel(new BorderLayout(6, 0)); head.setOpaque(false);
        JPanel tStack = new JPanel(new BorderLayout(0, 1)); tStack.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13)); t.setForeground(DARK);
        JLabel s = new JLabel(sub); s.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11)); s.setForeground(MUTED);
        tStack.add(t, BorderLayout.NORTH); tStack.add(s, BorderLayout.SOUTH);
        head.add(tStack, BorderLayout.WEST); head.add(badge, BorderLayout.EAST);
        JPanel top = new JPanel(new BorderLayout(0, 3)); top.setOpaque(false);
        top.add(head, BorderLayout.NORTH); top.add(form, BorderLayout.CENTER); top.add(actions, BorderLayout.SOUTH);
        if (tbl.getColumnCount() == 4 && "Food Request Count".equals(tbl.getColumnName(2))) {
            tbl.getColumnModel().getColumn(0).setPreferredWidth(62);
            tbl.getColumnModel().getColumn(1).setPreferredWidth(70);
            tbl.getColumnModel().getColumn(2).setPreferredWidth(148);
            tbl.getColumnModel().getColumn(3).setPreferredWidth(96);
            tbl.setPreferredScrollableViewportSize(new Dimension(0, 124));
        } else if (tbl.getColumnCount() == 4) {
            tbl.setPreferredScrollableViewportSize(new Dimension(0, 74));
        } else {
            tbl.setPreferredScrollableViewportSize(new Dimension(0, 246));
        }
        JScrollPane sc = new JScrollPane(tbl); sc.setBorder(new LineBorder(BORDER, 1)); sc.getViewport().setBackground(CARD);
        JPanel foot = new JPanel(new BorderLayout()); foot.setBackground(ALT);
        foot.setBorder(new CompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(3, 8, 3, 8)));
        foot.add(chain, BorderLayout.CENTER);
        c.add(top, BorderLayout.NORTH); c.add(sc, BorderLayout.CENTER); c.add(foot, BorderLayout.SOUTH);
        return c;
    }
    private static JPanel formBar(JButton submit, JPanel... fields) {
        JPanel grid = new JPanel(new GridLayout(1, fields.length, 6, 0)); grid.setOpaque(false);
        for (JPanel f : fields) grid.add(f);
        JPanel btnWrap = new JPanel(new BorderLayout()); btnWrap.setOpaque(false);
        btnWrap.setBorder(new EmptyBorder(14, 0, 0, 0)); btnWrap.add(submit, BorderLayout.SOUTH);
        JPanel wrap = new JPanel(new BorderLayout(6, 0)); wrap.setOpaque(false);
        wrap.add(grid, BorderLayout.CENTER); wrap.add(btnWrap, BorderLayout.EAST);
        return wrap;
    }
    private static JPanel field(String lbl, JTextField f) {
        JPanel p = new JPanel(new BorderLayout(0, 2)); p.setOpaque(false);
        p.add(label(lbl), BorderLayout.NORTH); p.add(f, BorderLayout.CENTER); return p;
    }
    private static JPanel compactRow(Component... xs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); p.setOpaque(false);
        for (Component x : xs) p.add(x); return p;
    }
    private static JLabel label(String txt) { JLabel l = new JLabel(txt); l.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10)); l.setForeground(MUTED); return l; }
    private static JLabel chainLabel(Color fg) { JLabel l = new JLabel(); l.setFont(MONO); l.setForeground(fg); return l; }
    private static JLabel pill(String txt, Color bg, Color fg) {
        JLabel l = new JLabel(txt, SwingConstants.CENTER); l.setOpaque(true); l.setBackground(bg); l.setForeground(fg);
        l.setFont(SANS_B); l.setBorder(new EmptyBorder(3, 8, 3, 8)); return l;
    }
    private static JTextField input() { return input(0); }
    private static JTextField input(int cols) {
        JTextField f = new JTextField(cols); f.setFont(SANS);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(3, 5, 3, 5))); return f;
    }
    private static DefaultTableModel model(String... c) { return new DefaultTableModel(c, 0) { public boolean isCellEditable(int r, int k) { return false; } }; }
    private static JTable styledTable(DefaultTableModel m, int[] rightCols) {
        JTable t = new JTable(m); t.setRowHeight(24); t.setFont(SANS); t.setForeground(DARK);
        t.setGridColor(new Color(238, 234, 227)); t.setShowVerticalLines(false);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader(); h.setFont(SANS_B); h.setBackground(ALT); h.setForeground(MUTED);
        h.setPreferredSize(new Dimension(0, 26)); h.setReorderingAllowed(false);
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tb, v, sel, foc, row, col); setBorder(new EmptyBorder(0, 8, 0, 8));
                boolean isNum = false; for (int k : rightCols) if (k == col) isNum = true;
                setHorizontalAlignment(isNum ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setFont(col == 0 || isNum ? new Font(Font.MONOSPACED, col == 0 ? Font.BOLD : Font.PLAIN, 11) : SANS);
                setBackground(sel ? SEL : (row % 2 == 0 ? CARD : ALT)); setForeground(DARK); return this;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setCellRenderer(r);
        return t;
    }
    private static JButton btn(String text, Color bg, Color fg, Runnable onClick) {
        JButton b = new JButton(text); b.setFont(SANS_B); b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setMargin(new Insets(4, 9, 4, 9)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> onClick.run()); return b;
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new RestaurantGUI().setVisible(true)); }
}
