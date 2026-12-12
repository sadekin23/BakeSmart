package ui;

import java.awt.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.BakeryOrder;
import model.Customer;
import service.BakeStore;

public class BakeSmartFrame extends JFrame {

    private final BakeStore store = new BakeStore();

    private final Color NAVY = new Color(55, 61, 82);
    private final Color CREAM = new Color(250, 247, 242);

    private final DefaultTableModel orderModel =
        new DefaultTableModel(
            new String[]{
                "Order ID",
                "Customer",
                "Phone",
                "Cake",
                "Cake Message",
                "Delivery Deadline",
                "Time Remaining",
                "Total (৳)",
                "Delivery",
                "Status"
            }, 0) {

        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final DefaultTableModel customerModel =
        new DefaultTableModel(
            new String[]{
                "Customer",
                "Phone",
                "Reward Points",
                "Next Reward"
            }, 0) {

        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private JLabel ordersValue;
    private JLabel pendingValue;
    private JLabel revenueValue;
    private JLabel customersValue;

    public BakeSmartFrame() {

        setTitle("BakeSmart | Homemade Bakery");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1250, 720);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabs.addTab("Dashboard", dashboardPanel());

        tabs.addTab("New Order", newOrderPanel());

        tabs.addTab("Order History", orderHistoryPanel());

        tabs.addTab("Customer Rewards", rewardsPanel());

        add(tabs, BorderLayout.CENTER);

        refreshAll();

        Timer timer = new Timer(60000, e -> refreshOrderTable());

        timer.start();
    }
    
    private JPanel createHeader() {

        JPanel p = new JPanel(new BorderLayout());

        p.setBackground(NAVY);

        p.setBorder(
            BorderFactory.createEmptyBorder(17, 24, 17, 24)
        );

        JLabel title = new JLabel("BakeSmart");

        title.setForeground(Color.WHITE);

        title.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel sub = new JLabel(
            "Homemade Bakery Order & Reward Management"
        );

        sub.setForeground(new Color(235, 230, 225));

        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel left = new JPanel(new GridLayout(2, 1));

        left.setOpaque(false);

        left.add(title);
        left.add(sub);

        p.add(left, BorderLayout.WEST);

        return p;
    }

    private JPanel dashboardPanel() {

        JPanel p = pagePanel();

        JLabel heading = new JLabel("Bakery Dashboard");

        heading.setFont(new Font("SansSerif", Font.BOLD, 23));

        JPanel cards = new JPanel(
            new GridLayout(2, 2, 16, 16)
        );

        cards.setOpaque(false);

        ordersValue = new JLabel("0");

        pendingValue = new JLabel("0");

        revenueValue = new JLabel("৳0.00");

        customersValue = new JLabel("0");

        cards.add(statCard("TOTAL ORDERS", ordersValue));

        cards.add(statCard("PENDING ORDERS", pendingValue));

        cards.add(statCard("TOTAL REVENUE", revenueValue));

        cards.add(statCard("TOTAL CUSTOMERS", customersValue));

        JLabel note = new JLabel(
            "<html><b>Customer Reward:</b> Earn 20 points per order. "
            + "Redeem 100 points for free delivery.</html>"
        );

        note.setFont(new Font("SansSerif", Font.PLAIN, 15));

        note.setBorder(
            BorderFactory.createEmptyBorder(12, 4, 4, 4)
        );

        p.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));

        center.setOpaque(false);

        center.add(cards, BorderLayout.CENTER);

        center.add(note, BorderLayout.SOUTH);

        p.add(center, BorderLayout.CENTER);

        return p;
    }

    private JPanel statCard(String title, JLabel value) {

        JPanel c = new JPanel(new BorderLayout(8, 12));

        c.setBackground(Color.WHITE);

        c.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 220, 215)
                ),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
            )
        );

        JLabel t = new JLabel(title);

        t.setForeground(NAVY);

        t.setFont(new Font("SansSerif", Font.BOLD, 13));

        value.setFont(new Font("SansSerif", Font.BOLD, 30));

        value.setForeground(new Color(80, 75, 70));

        c.add(t, BorderLayout.NORTH);

        c.add(value, BorderLayout.CENTER);

        return c;
    }
    
    private JPanel newOrderPanel() {

        JPanel p = pagePanel();

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(CREAM);

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(8, 8, 8, 8);

        g.fill = GridBagConstraints.HORIZONTAL;

        g.weightx = 1;

        JTextField name = new JTextField(20);

        JTextField phone = new JTextField(20);

        JComboBox<String> cake = new JComboBox<>(
            new String[]{
                "Chocolate Cake",
                "Vanilla Cake",
                "Red Velvet",
                "Black Forest",
                "Custom Cake"
            }
        );

        JTextField message = new JTextField(20);

        final LocalDate[] selectedDate = {null};

        JButton datePicker = styledButton("Choose Delivery Date");

        JLabel selectedDateLabel = new JLabel("No date selected");

        JPanel datePickerPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        datePickerPanel.setOpaque(false);

        datePickerPanel.add(datePicker);

        datePickerPanel.add(selectedDateLabel);

        // 12-hour time selector

        JSpinner hourSpinner = new JSpinner(
            new SpinnerNumberModel(5, 1, 12, 1)
        );

        JSpinner minuteSpinner = new JSpinner(
            new SpinnerNumberModel(0, 0, 59, 1)
        );

        hourSpinner.setPreferredSize(new Dimension(65, 28));

        minuteSpinner.setPreferredSize(new Dimension(65, 28));

        JComboBox<String> amPm = new JComboBox<>(
            new String[]{"AM", "PM"}
        );

        amPm.setPreferredSize(new Dimension(70, 28));

        JPanel timePickerPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 6, 0)
        );

        timePickerPanel.setOpaque(false);

        timePickerPanel.add(hourSpinner);

        timePickerPanel.add(new JLabel(":"));

        timePickerPanel.add(minuteSpinner);

        timePickerPanel.add(amPm);

        JTextField cakePrice = new JTextField(20);

        cakePrice.setEditable(false);

        cakePrice.setFocusable(false);

        cakePrice.setBackground(new Color(238, 238, 238));

        JTextField delivery = new JTextField("80", 20);

        delivery.setEditable(false);

        delivery.setFocusable(false);

        delivery.setBackground(new Color(238, 238, 238));

        updateCakePrice(cake, cakePrice);

        cake.addActionListener(
            e -> updateCakePrice(cake, cakePrice)
        );

        datePicker.addActionListener(e -> {

            LocalDate chosen = showCalendarPicker(selectedDate[0]);

            if (chosen != null) {

                selectedDate[0] = chosen;

                selectedDateLabel.setText(
                    chosen.format(
                        DateTimeFormatter.ofPattern("dd-MM-yyyy")
                    )
                );
            }
        });

        addFormRow(form, g, 0, "Customer Name:", name);

        addFormRow(form, g, 1, "Phone Number:", phone);

        addFormRow(form, g, 2, "Cake:", cake);

        addFormRow(form, g, 3, "Message on Cake:", message);

        addFormRow(form, g, 4, "Delivery Date:", datePickerPanel);

        addFormRow(form, g, 5, "Delivery Time:", timePickerPanel);

        addFormRow(form, g, 6, "Cake Price (৳):", cakePrice);

        addFormRow(form, g, 7, "Delivery Charge (৳):", delivery);

        JButton place = styledButton("Place Order");

        JButton clear = styledButton("Clear");

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttons.setOpaque(false);

        buttons.add(place);

        buttons.add(clear);

        g.gridx = 1;

        g.gridy = 8;

        g.gridwidth = 1;

        form.add(buttons, g);

        JLabel hint = new JLabel(
            "<html><b>Note:</b> Enter the exact cake message and "
            + "delivery date/time. Cake and delivery prices are "
            + "fixed by the bakery.</html>"
        );

        hint.setFont(new Font("SansSerif", Font.PLAIN, 14));

        hint.setBorder(
            BorderFactory.createEmptyBorder(12, 4, 4, 4)
        );

        place.addActionListener(e -> {

            try {

                String n = name.getText().trim();

                String ph = phone.getText().trim();

                String msg = message.getText().trim();

                if (n.isEmpty() || ph.isEmpty() || selectedDate[0] == null)

                    throw new IllegalArgumentException(
                        "Please enter customer details and choose a delivery date."
                    );

                int selectedHour = (Integer) hourSpinner.getValue();

                int selectedMinute = (Integer) minuteSpinner.getValue();

                String selectedAmPm = (String) amPm.getSelectedItem();

                int hour24 = selectedHour % 12;

                if ("PM".equals(selectedAmPm)) {
                    hour24 += 12;
                }

                LocalTime deliveryTime = LocalTime.of(
                    hour24, selectedMinute
                );

                LocalDateTime deadline = LocalDateTime.of(
                    selectedDate[0], deliveryTime
                );

                if (!deadline.isAfter(LocalDateTime.now()))

                    throw new IllegalArgumentException(
                        "Delivery date and time must be in the future."
                    );

                double cp = getCakePrice(
                    (String) cake.getSelectedItem()
                );

                BakeryOrder order = store.placeOrder(
                    n,
                    ph,
                    (String) cake.getSelectedItem(),
                    msg,
                    deadline,
                    cp,
                    80.0
                );

                refreshAll();

                String msgBox = "Order placed successfully!"
                    + "\nOrder ID: " + order.getId()
                    + "\nCake Message: "
                    + (msg.isEmpty() ? "(No message)" : msg)
                    + "\nDelivery Deadline: "
                    + order.getDeliveryDateTimeText()
                    + "\nTotal: ৳"
                    + String.format("%.2f", order.getTotal())
                    + "\nDelivery: "
                    + (order.isFreeDelivery()
                        ? "FREE (100 points redeemed)"
                        : "৳" + String.format(
                            "%.2f", order.getDeliveryCharge()
                        ))
                    + "\nCustomer earned 20 points. Current points: "
                    + findCustomer(ph).getPoints();

                JOptionPane.showMessageDialog(
                    this,
                    msgBox,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

                name.setText("");

                phone.setText("");

                message.setText("");

                selectedDate[0] = null;

                selectedDateLabel.setText("No date selected");

                hourSpinner.setValue(5);

                minuteSpinner.setValue(0);

                amPm.setSelectedItem("AM");

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        });

        clear.addActionListener(e -> {

            name.setText("");

            phone.setText("");

            message.setText("");

            selectedDate[0] = null;

            selectedDateLabel.setText("No date selected");

            hourSpinner.setValue(5);

            minuteSpinner.setValue(0);

            amPm.setSelectedItem("AM");

            updateCakePrice(cake, cakePrice);
        });

        p.add(form, BorderLayout.NORTH);

        p.add(hint, BorderLayout.CENTER);

        return p;
    }
    
    private LocalDate showCalendarPicker(LocalDate currentSelection) {

        LocalDate initial = currentSelection == null
            ? LocalDate.now()
            : currentSelection;

        final LocalDate[] chosen = {null};

        final LocalDate[] displayedMonth = {
            initial.withDayOfMonth(1)
        };

        JDialog dialog = new JDialog(
            this,
            "Choose Delivery Date",
            true
        );

        dialog.setSize(330, 330);

        dialog.setLocationRelativeTo(this);

        dialog.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout());

        JButton previous = new JButton("<");

        JButton next = new JButton(">");

        JLabel monthLabel = new JLabel(
            "",
            SwingConstants.CENTER
        );

        monthLabel.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        top.add(previous, BorderLayout.WEST);

        top.add(monthLabel, BorderLayout.CENTER);

        top.add(next, BorderLayout.EAST);

        JPanel daysPanel = new JPanel(
            new GridLayout(0, 7, 4, 4)
        );

        daysPanel.setBorder(
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        String[] weekdays = {
            "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
        };

        Runnable[] renderCalendar = new Runnable[1];

        renderCalendar[0] = () -> {

            daysPanel.removeAll();

            monthLabel.setText(
                displayedMonth[0].format(
                    DateTimeFormatter.ofPattern("MMMM yyyy")
                )
            );

            for (String day : weekdays) {

                JLabel label = new JLabel(
                    day,
                    SwingConstants.CENTER
                );

                label.setFont(
                    new Font("SansSerif", Font.BOLD, 11)
                );

                daysPanel.add(label);
            }

            LocalDate first = displayedMonth[0];

            int offset = first.getDayOfWeek().getValue() % 7;

            for (int i = 0; i < offset; i++) {
                daysPanel.add(new JLabel(""));
            }

            int length = first.lengthOfMonth();

            for (int day = 1; day <= length; day++) {

                final LocalDate dateChoice =
                    first.withDayOfMonth(day);

                JButton dayButton = new JButton(
                    String.valueOf(day)
                );

                dayButton.setMargin(
                    new Insets(2, 2, 2, 2)
                );

                if (dateChoice.isBefore(LocalDate.now())) {
                    dayButton.setEnabled(false);
                }

                dayButton.addActionListener(ev -> {

                    chosen[0] = dateChoice;

                    dialog.dispose();
                });

                daysPanel.add(dayButton);
            }

            daysPanel.revalidate();

            daysPanel.repaint();
        };

        previous.addActionListener(e -> {

            displayedMonth[0] =
                displayedMonth[0].minusMonths(1);

            renderCalendar[0].run();
        });

        next.addActionListener(e -> {

            displayedMonth[0] =
                displayedMonth[0].plusMonths(1);

            renderCalendar[0].run();
        });

        dialog.add(top, BorderLayout.NORTH);

        dialog.add(daysPanel, BorderLayout.CENTER);

        renderCalendar[0].run();

        dialog.setVisible(true);

        return chosen[0];
    }
    
    private double getCakePrice(String cakeName) {

        if ("Chocolate Cake".equals(cakeName)) return 850.0;

        if ("Vanilla Cake".equals(cakeName)) return 750.0;

        if ("Red Velvet".equals(cakeName)) return 1100.0;

        if ("Black Forest".equals(cakeName)) return 1000.0;

        if ("Custom Cake".equals(cakeName)) return 1200.0;

        return 850.0;
    }

    private void updateCakePrice(
            JComboBox<String> cake,
            JTextField priceField) {

        priceField.setText(
            String.format(
                "%.2f",
                getCakePrice((String) cake.getSelectedItem())
            )
        );
    }

    private void addFormRow(
            JPanel panel,
            GridBagConstraints g,
            int row,
            String label,
            Component input) {

        g.gridx = 0;

        g.gridy = row;

        g.weightx = 0;

        JLabel l = new JLabel(label);

        l.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        panel.add(l, g);

        g.gridx = 1;

        g.weightx = 1;

        panel.add(input, g);
    }
    
    private JPanel orderHistoryPanel() {

        JPanel p = pagePanel();

        JTable table = new JTable(orderModel);

        table.setRowHeight(28);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {
            70, 110, 100, 120, 150,
            145, 145, 90, 90, 130
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        JComboBox<String> status = new JComboBox<>(
            new String[]{
                "Order Placed",
                "Confirmed",
                "Preparing",
                "Baking",
                "Decorating",
                "Ready for Delivery",
                "Delivered"
            }
        );

        JButton update = styledButton(
            "Update Selected Order"
        );

        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        bottom.setOpaque(false);

        bottom.add(new JLabel("New Status:"));

        bottom.add(status);

        bottom.add(update);

        update.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Select an order first."
                );

                return;
            }

            store.getOrders()
                .get(table.convertRowIndexToModel(row))
                .setStatus((String) status.getSelectedItem());

            refreshAll();
        });

        p.add(new JScrollPane(table), BorderLayout.CENTER);

        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }
    private JPanel rewardsPanel() {

        JPanel p = pagePanel();

        JTable table = new JTable(customerModel);

        table.setRowHeight(28);

        JLabel info = new JLabel(
            "<html><b>20 points</b> for every order. "
            + "At <b>100 points</b>, the customer's next order "
            + "receives <b>free delivery</b>. "
            + "After redemption, 100 points are deducted.</html>"
        );

        info.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        p.add(info, BorderLayout.NORTH);

        p.add(new JScrollPane(table), BorderLayout.CENTER);

        return p;
    }
    private String getTimeRemaining(BakeryOrder order) {

        if ("Delivered".equals(order.getStatus())) {
            return "Delivered";
        }

        Duration duration = Duration.between(
            LocalDateTime.now(),
            order.getDeliveryDateTime()
        );

        if (duration.isNegative() || duration.isZero()) {
            return "OVERDUE";
        }

        long totalMinutes = duration.toMinutes();

        long days = totalMinutes / (24 * 60);

        long hours = (totalMinutes % (24 * 60)) / 60;

        long minutes = totalMinutes % 60;

        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        }

        return hours + "h " + minutes + "m";
    }

    private Customer findCustomer(String phone) {

        for (Customer c : store.getCustomers()) {

            if (c.getPhone().equals(phone)) {
                return c;
            }
        }

        return null;
    }

    private JPanel pagePanel() {

        JPanel p = new JPanel(
            new BorderLayout(15, 15)
        );

        p.setBackground(CREAM);

        p.setBorder(
            BorderFactory.createEmptyBorder(
                22, 24, 22, 24
            )
        );

        return p;
    }

    private JButton styledButton(String text) {

        JButton b = new JButton(text);

        b.setBackground(NAVY);

        b.setForeground(Color.WHITE);

        b.setFocusPainted(false);

        b.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        return b;
    }

    private void refreshOrderTable() {

        orderModel.setRowCount(0);

        for (BakeryOrder o : store.getOrders()) {

            orderModel.addRow(
                new Object[]{

                    o.getId(),

                    o.getCustomerName(),

                    o.getPhone(),

                    o.getCake(),

                    o.getCakeMessage().isEmpty()
                        ? "-"
                        : o.getCakeMessage(),

                    o.getDeliveryDateTimeText(),

                    getTimeRemaining(o),

                    String.format("%.2f", o.getTotal()),

                    o.isFreeDelivery()
                        ? "FREE"
                        : String.format(
                            "৳%.2f",
                            o.getDeliveryCharge()
                        ),

                    o.getStatus()
                }
            );
        }
    }

    private void refreshAll() {

        refreshOrderTable();

        customerModel.setRowCount(0);

        for (Customer c : store.getCustomers()) {

            int remaining = Math.max(
                0,
                100 - c.getPoints()
            );

            customerModel.addRow(
                new Object[]{

                    c.getName(),

                    c.getPhone(),

                    c.getPoints(),

                    c.getPoints() >= 100
                        ? "Free delivery available"
                        : remaining + " points to free delivery"
                }
            );
        }

        if (ordersValue != null) {

            ordersValue.setText(
                String.valueOf(store.getOrders().size())
            );
        }

        if (pendingValue != null) {

            pendingValue.setText(
                String.valueOf(store.getPendingCount())
            );
        }

        if (revenueValue != null) {

            revenueValue.setText(
                "৳" + String.format(
                    "%.2f",
                    store.getTotalRevenue()
                )
            );
        }

        if (customersValue != null) {

            customersValue.setText(
                String.valueOf(store.getCustomers().size())
            );
        }
    }
}