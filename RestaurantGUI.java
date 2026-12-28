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

    private RestaurantSystem sys = new RestaurantSystem();
    private final DefaultTableModel ordersM = model("ID", "Customer", "Table", "Items", "Time");
    private final DefaultTableModel queueM = model("Pos", "Order ID", "Qty", "Time");
    private final DefaultTableModel stackM = model("Level", "Order ID", "Customer", "Time");
    private final JTable ordersT = table(ordersM), queueT = table(queueM), stackT = table(stackM);
    private final JLabel counts = new JLabel(), status = new JLabel("Ready.");
    private final JCheckBox archive = new JCheckBox("Archive to stack", true);

    public RestaurantGUI() {
        super("Restaurant Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 540);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Restaurant Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        counts.setForeground(new Color(214, 208, 200));
        JPanel left = new JPanel(new BorderLayout(0, 2));
        left.setOpaque(false);
        left.add(title, BorderLayout.NORTH);
        left.add(counts, BorderLayout.SOUTH);
        header.add(left, BorderLayout.WEST);
        header.add(btn("Reset Demo", new Color(64, 58, 53), Color.WHITE, this::loadDemo), BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBorder(new EmptyBorder(0, 12, 0, 12));
        tabs.addTab("Orders (List)", ordersTab());
        tabs.addTab("Kitchen Queue (FIFO)", queueTab());
        tabs.addTab("Completed (LIFO)", stackTab());

        status.setBorder(new EmptyBorder(6, 14, 8, 14));
        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(BG);
        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);
        loadDemo();
    }

    private JPanel ordersTab() {
        JTextField id = new JTextField(5), name = new JTextField(9), tbl = new JTextField(4);
        JTextField qty = new JTextField(4), time = new JTextField(5), find = new JTextField(5);
        JPanel form = row("ID:", id, "Customer:", name, "Table:", tbl, "Items:", qty, "Time:", time,
            btn("Add Order", ACCENT, Color.WHITE, () -> act(() -> {
                int oid = num(id, "ID");
                String n = name.getText().trim();
                if (n.isEmpty() || sys.getOrderList().findOrder(oid) != null)
                    throw new IllegalArgumentException("Valid unique ID and customer name required.");
                sys.addOrder(new Order(oid, n, num(tbl, "Table"), num(qty, "Items"), num(time, "Time")));
                clear(id, name, tbl, qty, time);
                status.setText("Added order #" + oid + ".");
            })));
        JPanel bar = row("Find ID:", find,
            btn("Find", Color.WHITE, DARK, () -> act(() -> {
                Order o = sys.getOrderList().findOrder(num(find, "Find ID"));
                if (o == null) { status.setText("Order not found."); return; }
                for (int i = 0; i < ordersM.getRowCount(); i++)
                    if (ordersM.getValueAt(i, 0).equals(o.getOrderId())) ordersT.setRowSelectionInterval(i, i);
                status.setText("Found #" + o.getOrderId() + " (" + o.getCustomerName() + ", Table " + o.getTableNumber() + ").");
            })),
            btn("Sort by Time", Color.WHITE, DARK, () -> { sys.sortOrders(); refresh(); status.setText("Sorted by waiting time."); }),
            btn("Send to Queue", new Color(180, 83, 9), Color.WHITE, () -> {
                Order o = selectedOrder(); if (o == null) return;
                sys.addFoodRequest(new FoodRequest(o.getOrderId(), o.getItemCount(), o.getOrderTime()));
                refresh(); status.setText("Enqueued order #" + o.getOrderId() + ".");
            }),
            btn("Remove", RED, Color.WHITE, () -> {
                Order o = selectedOrder(); if (o == null) return;
                sys.getOrderList().removeOrder(o.getOrderId());
                refresh(); status.setText("Removed order #" + o.getOrderId() + ".");
            }));
        return tab(form, bar, ordersT);
    }

    private JPanel queueTab() {
        JTextField id = new JTextField(6), qty = new JTextField(5), time = new JTextField(6);
        JPanel form = row("Order ID:", id, "Qty:", qty, "Time:", time,
            btn("Enqueue", ACCENT, Color.WHITE, () -> act(() -> {
                int oid = num(id, "Order ID");
                sys.addFoodRequest(new FoodRequest(oid, num(qty, "Qty"), num(time, "Time")));
                clear(id, qty, time); status.setText("Enqueued request #" + oid + ".");
            })));
        archive.setOpaque(false);
        JPanel bar = row(
            btn("Process Next", GREEN, Color.WHITE, () -> {
                FoodRequest f = sys.getFoodQueue().peek();
                if (f == null) { status.setText("Queue is empty."); return; }
                Order m = sys.getOrderList().findOrder(f.getOrderId());
                sys.processFoodRequest();
                if (m != null && archive.isSelected())
                    sys.addCompletedOrder(new CompletedOrderRecord(m.getOrderId(), m.getCustomerName(), f.getRequestTime()));
                refresh();
                status.setText(m != null ? "Processed order #" + m.getOrderId() + "." : "Dequeued #" + f.getOrderId() + ".");
            }),
            btn("Dequeue Only", Color.WHITE, DARK, () -> {
                FoodRequest r = sys.getFoodQueue().dequeue(); refresh();
                status.setText(r == null ? "Queue is empty." : "Dequeued #" + r.getOrderId() + ".");
            }), archive);
        return tab(form, bar, queueT);
    }

    private JPanel stackTab() {
        JTextField id = new JTextField(6), name = new JTextField(10), time = new JTextField(6);
        JPanel form = row("Order ID:", id, "Customer:", name, "Time:", time,
            btn("Push Record", GREEN, Color.WHITE, () -> act(() -> {
                String n = name.getText().trim();
                if (n.isEmpty()) throw new IllegalArgumentException("Customer name required.");
                int oid = num(id, "Order ID");
                sys.addCompletedOrder(new CompletedOrderRecord(oid, n, num(time, "Time")));
                clear(id, name, time); status.setText("Pushed completed order #" + oid + ".");
            })));
        JPanel bar = row(
            btn("Peek Top", Color.WHITE, DARK, () -> {
                CompletedOrderRecord top = sys.getCompletedStack().peek();
                status.setText(top == null ? "Stack is empty." : "Top: #" + top.getOrderId() + " (" + top.getCustomerName() + ").");
            }),
            btn("Pop Top", RED, Color.WHITE, () -> {
                CompletedOrderRecord r = sys.getCompletedStack().pop(); refresh();
                status.setText(r == null ? "Stack is empty." : "Popped #" + r.getOrderId() + ".");
            }));
        return tab(form, bar, stackT);
    }

    private void loadDemo() {
        sys = new RestaurantSystem();
        sys.addOrder(new Order(404, "Ayse", 4, 2, 400L));
        sys.addOrder(new Order(403, "Mehmet", 3, 1, 300L));
        sys.addOrder(new Order(405, "Fatma", 5, 4, 500L));
        sys.addOrder(new Order(406, "Can", 6, 2, 600L));
        sys.addOrder(new Order(407, "Ece", 7, 1, 700L));
        sys.addFoodRequest(new FoodRequest(403, 1, 300L));
        sys.addFoodRequest(new FoodRequest(404, 2, 400L));
        sys.addFoodRequest(new FoodRequest(405, 4, 500L));
        sys.addCompletedOrder(new CompletedOrderRecord(501, "Zeynep", 600L));
        sys.addCompletedOrder(new CompletedOrderRecord(502, "Burak", 700L));
        refresh(); status.setText("Demo data loaded.");
    }

    private void refresh() {
        Order[] os = sys.getOrderList().toArray();
        FoodRequest[] qs = sys.getFoodQueue().toArray();
        CompletedOrderRecord[] cs = sys.getCompletedStack().toArray();
        ordersM.setRowCount(0); queueM.setRowCount(0); stackM.setRowCount(0);
        for (Order o : os) ordersM.addRow(new Object[]{o.getOrderId(), o.getCustomerName(), o.getTableNumber(), o.getItemCount(), o.getOrderTime()});
        for (int i = 0; i < qs.length; i++) queueM.addRow(new Object[]{i == 0 ? "FRONT" : i, qs[i].getOrderId(), qs[i].getFoodRequestCount(), qs[i].getRequestTime()});
        for (int i = 0; i < cs.length; i++) stackM.addRow(new Object[]{i == 0 ? "TOP" : i, cs[i].getOrderId(), cs[i].getCustomerName(), cs[i].getCompletionTime()});
        counts.setText("Orders: " + os.length + "  |  Queue: " + qs.length + "  |  Completed: " + cs.length);
    }

    private Order selectedOrder() {
        int r = ordersT.getSelectedRow();
        if (r < 0) { status.setText("Select an order row first."); return null; }
        return sys.getOrderList().findOrder((Integer) ordersM.getValueAt(r, 0));
    }

    private void act(Runnable r) {
        try { r.run(); refresh(); } catch (IllegalArgumentException e) { status.setText("Error: " + e.getMessage()); }
    }

    private static int num(JTextField f, String label) {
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
