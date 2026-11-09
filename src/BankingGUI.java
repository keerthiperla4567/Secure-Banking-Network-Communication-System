import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class BankingGUI extends JFrame {

    // ---------- COLORS ----------
    private final Color BG = new Color(15, 23, 42);
    private final Color SIDEBAR = new Color(11, 18, 32);
    private final Color CARD = new Color(30, 41, 59);
    private final Color CARD2 = new Color(36, 50, 72);
    private final Color WHITE = new Color(241, 245, 249);
    private final Color MUTED = new Color(148, 163, 184);
    private final Color BLUE = new Color(59, 130, 246);
    private final Color GREEN = new Color(34, 197, 94);
    private final Color RED = new Color(239, 68, 68);
    private final Color ORANGE = new Color(249, 115, 22);
    private final Color CYAN = new Color(6, 182, 212);

    // ---------- UI ----------
    private JPanel contentPanel;
    private CardLayout cardLayout;

    private JTextField transactionIdField;
    private JTextField accountField;
    private JTextField amountField;

    private JComboBox<String> branchBox;
    private JComboBox<String> typeBox;
    private JSpinner windowSpinner;
    private JSpinner lossSpinner;

    private JTextArea consoleArea;

    private JLabel statusLabel;
    private JLabel routeLabel;

    private JLabel sentValue;
    private JLabel receivedValue;
    private JLabel lostValue;
    private JLabel retransValue;
    private JLabel throughputValue;
    private JLabel delayValue;

    private JTable packetTable;
    private DefaultTableModel packetModel;

    private JTable historyTable;
    private DefaultTableModel historyModel;

    private int totalSent = 0;
    private int totalReceived = 0;
    private int totalLost = 0;
    private int totalRetransmissions = 0;

    public BankingGUI() {

        setTitle("SecureBank - Banking Network Simulation");
        setSize(1350, 850);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        buildInterface();
    }

    // =========================================================
    // MAIN INTERFACE
    // =========================================================

    private void buildInterface() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        root.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG);

        contentPanel.add(createDashboard(), "Dashboard");
        contentPanel.add(createTransactionPage(), "Transaction");
        contentPanel.add(createPacketsPage(), "Packets");
        contentPanel.add(createHistoryPage(), "History");

        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    // =========================================================
    // SIDEBAR
    // =========================================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(28, 22, 20, 22));
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("SECUREBANK");
        logo.setForeground(WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel subtitle = new JLabel("Network Simulator");
        subtitle.setForeground(BLUE);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        top.add(logo);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);

        sidebar.add(top, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(10, 12, 10, 12));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        menu.add(createMenuButton("Dashboard", "Dashboard"));
        menu.add(Box.createVerticalStrut(8));
        menu.add(createMenuButton("Send Transaction", "Transaction"));
        menu.add(Box.createVerticalStrut(8));
        menu.add(createMenuButton("Packet Monitor", "Packets"));
        menu.add(Box.createVerticalStrut(8));
        menu.add(createMenuButton("Transaction History", "History"));

        sidebar.add(menu, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(15, 18, 22, 18));
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JLabel connection = new JLabel("NETWORK STATUS");
        connection.setForeground(MUTED);
        connection.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel online = new JLabel("  ONLINE");
        online.setForeground(GREEN);
        online.setFont(new Font("Segoe UI", Font.BOLD, 13));

        bottom.add(connection);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(online);

        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createMenuButton(String text, String page) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setForeground(MUTED);
        button.setBackground(SIDEBAR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(0, 18, 0, 10));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> cardLayout.show(contentPanel, page));

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                button.setBackground(CARD);
                button.setForeground(WHITE);
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(SIDEBAR);
                button.setForeground(MUTED);
            }
        });

        return button;
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    private JPanel createDashboard() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 30, 28, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Network Dashboard");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel desc = new JLabel(
                "Secure banking communication and network performance"
        );
        desc.setForeground(MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(desc);

        JButton sendButton = new JButton("SEND TRANSACTION");
        stylePrimaryButton(sendButton);

        sendButton.addActionListener(
                e -> cardLayout.show(contentPanel, "Transaction")
        );

        header.add(titlePanel, BorderLayout.WEST);
        header.add(sendButton, BorderLayout.EAST);

        page.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(28, 0, 0, 0));
        center.setLayout(new BorderLayout(0, 22));

        JPanel metrics = new JPanel(new GridLayout(1, 4, 15, 0));
        metrics.setOpaque(false);

        sentValue = new JLabel("0");
        receivedValue = new JLabel("0");
        lostValue = new JLabel("0");
        retransValue = new JLabel("0");

        metrics.add(metricCard("PACKETS SENT", sentValue, BLUE));
        metrics.add(metricCard("PACKETS RECEIVED", receivedValue, GREEN));
        metrics.add(metricCard("PACKETS LOST", lostValue, RED));
        metrics.add(metricCard("RETRANSMISSIONS", retransValue, ORANGE));

        center.add(metrics, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 18, 0));
        lower.setOpaque(false);

        lower.add(createNetworkOverview());
        lower.add(createSecurityOverview());

        center.add(lower, BorderLayout.CENTER);

        page.add(center, BorderLayout.CENTER);

        return page;
    }

    private JPanel metricCard(
            String title,
            JLabel value,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(51, 65, 85)),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel label = new JLabel(title);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));

        value.setForeground(accent);
        value.setFont(new Font("Segoe UI", Font.BOLD, 28));

        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    private JPanel createNetworkOverview() {

        JPanel panel = baseCard();

        JLabel title = sectionTitle("NETWORK ROUTING");

        panel.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(networkLine(
                "Branch A",
                "Router 1",
                BLUE
        ));

        body.add(networkLine(
                "Branch B",
                "Router 3",
                CYAN
        ));

        body.add(networkLine(
                "Branch C",
                "Router 2",
                GREEN
        ));

        body.add(networkLine(
                "Central Server",
                "ONLINE",
                GREEN
        ));

        panel.add(body, BorderLayout.CENTER);

        return panel;
    }

    private JPanel networkLine(
            String node,
            String state,
            Color color) {

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(12, 0, 12, 0));

        JLabel name = new JLabel(node);
        name.setForeground(WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel status = new JLabel(state);
        status.setForeground(color);
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));

        row.add(name, BorderLayout.WEST);
        row.add(status, BorderLayout.EAST);

        return row;
    }

    private JPanel createSecurityOverview() {

        JPanel panel = baseCard();

        panel.add(
                sectionTitle("SECURITY & PROTOCOLS"),
                BorderLayout.NORTH
        );

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(protocolRow("Encryption", "ACTIVE", GREEN));
        body.add(protocolRow("CRC Error Detection", "ACTIVE", GREEN));
        body.add(protocolRow("Sliding Window", "ACTIVE", BLUE));
        body.add(protocolRow("Go-Back-N ARQ", "ACTIVE", ORANGE));
        body.add(protocolRow("Dijkstra Routing", "ACTIVE", CYAN));

        panel.add(body, BorderLayout.CENTER);

        return panel;
    }

    private JPanel protocolRow(
            String name,
            String value,
            Color color) {

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel left = new JLabel(name);
        left.setForeground(WHITE);

        JLabel right = new JLabel(value);
        right.setForeground(color);
        right.setFont(new Font("Segoe UI", Font.BOLD, 11));

        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);

        return row;
    }

    // =========================================================
    // TRANSACTION PAGE
    // =========================================================

    private JPanel createTransactionPage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 30, 28, 30));

        JLabel title = new JLabel("Send Bank Transaction");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
                "Create an encrypted transaction and transmit it through the banking network."
        );
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        page.add(heading, BorderLayout.NORTH);

        JPanel main = new JPanel(new GridLayout(1, 2, 20, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(25, 0, 0, 0));

        main.add(createTransactionForm());
        main.add(createConsole());

        page.add(main, BorderLayout.CENTER);

        return page;
    }

    private JPanel createTransactionForm() {

        JPanel card = baseCard();

        card.add(
                sectionTitle("TRANSACTION DETAILS"),
                BorderLayout.NORTH
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 4, 9, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        transactionIdField = new JTextField("TX1001");
        accountField = new JTextField("ACC4587");
        amountField = new JTextField("25000");

        branchBox = new JComboBox<>(
                new String[]{
                        "BRANCH_A",
                        "BRANCH_B",
                        "BRANCH_C",
                        "BRANCH_D"
                }
        );

        typeBox = new JComboBox<>(
                new String[]{
                        "TRANSFER",
                        "DEPOSIT",
                        "WITHDRAWAL"
                }
        );

        windowSpinner = new JSpinner(
                new SpinnerNumberModel(4, 1, 20, 1)
        );

        lossSpinner = new JSpinner(
                new SpinnerNumberModel(20, 0, 90, 5)
        );

        int row = 0;

        addField(
                form, gbc, row++,
                "Transaction ID",
                transactionIdField
        );

        addField(
                form, gbc, row++,
                "Source Branch",
                branchBox
        );

        addField(
                form, gbc, row++,
                "Account Number",
                accountField
        );

        addField(
                form, gbc, row++,
                "Amount",
                amountField
        );

        addField(
                form, gbc, row++,
                "Transaction Type",
                typeBox
        );

        addField(
                form, gbc, row++,
                "Sliding Window",
                windowSpinner
        );

        addField(
                form, gbc, row++,
                "Packet Loss (%)",
                lossSpinner
        );

        JButton send = new JButton("SECURE TRANSMIT");
        stylePrimaryButton(send);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 4, 5, 4);

        form.add(send, gbc);

        send.addActionListener(e -> sendTransaction());

        card.add(form, BorderLayout.CENTER);

        return card;
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent component) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;

        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));

        panel.add(l, gbc);

        gbc.gridx = 1;

        styleInput(component);

        panel.add(component, gbc);
    }

    private void styleInput(JComponent component) {

        component.setPreferredSize(new Dimension(250, 38));

        if (component instanceof JTextField) {

            JTextField field = (JTextField) component;

            field.setBackground(CARD2);
            field.setForeground(WHITE);
            field.setCaretColor(WHITE);
            field.setBorder(new CompoundBorder(
                    new LineBorder(new Color(71, 85, 105)),
                    new EmptyBorder(5, 10, 5, 10)
            ));
        }
    }

    // =========================================================
    // CONSOLE
    // =========================================================

    private JPanel createConsole() {

        JPanel card = baseCard();

        card.add(
                sectionTitle("TRANSMISSION LOG"),
                BorderLayout.NORTH
        );

        consoleArea = new JTextArea();

        consoleArea.setEditable(false);
        consoleArea.setBackground(new Color(8, 15, 28));
        consoleArea.setForeground(new Color(134, 239, 172));
        consoleArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        consoleArea.setLineWrap(true);
        consoleArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(consoleArea);
        scroll.setBorder(new LineBorder(new Color(51, 65, 85)));

        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    // =========================================================
    // PACKET PAGE
    // =========================================================

    private JPanel createPacketsPage() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 30, 28, 30));

        JLabel title = new JLabel("Packet Monitor");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        header.add(title, BorderLayout.WEST);

        statusLabel = new JLabel("READY");
        statusLabel.setForeground(GREEN);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        header.add(statusLabel, BorderLayout.EAST);

        page.add(header, BorderLayout.NORTH);

        packetModel = new DefaultTableModel(
                new Object[]{
                        "SEQ", "DATA", "CRC", "STATUS", "ACK"
                }, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        packetTable = new JTable(packetModel);

        styleTable(packetTable);

        JScrollPane scroll = new JScrollPane(packetTable);
        scroll.setBorder(new LineBorder(new Color(51, 65, 85)));
        scroll.getViewport().setBackground(CARD);

        JPanel bottom = baseCard();

        JPanel route = new JPanel(new BorderLayout());
        route.setOpaque(false);

        JLabel routeTitle = new JLabel("DIJKSTRA SHORTEST ROUTE");
        routeTitle.setForeground(MUTED);
        routeTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));

        routeLabel = new JLabel(
                "BRANCH_A  ->  ROUTER_3  ->  CENTRAL_SERVER"
        );
        routeLabel.setForeground(CYAN);
        routeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        route.add(routeTitle, BorderLayout.NORTH);
        route.add(routeLabel, BorderLayout.CENTER);

        bottom.add(route, BorderLayout.CENTER);

        page.add(scroll, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        return page;
    }

    // =========================================================
    // HISTORY
    // =========================================================

    private JPanel createHistoryPage() {

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 30, 28, 30));

        JLabel title = new JLabel("Transaction History");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        page.add(title, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(
                new Object[]{
                        "Transaction ID",
                        "Branch",
                        "Account",
                        "Amount",
                        "Type",
                        "Status"
                }, 0
        );

        historyTable = new JTable(historyModel);
        styleTable(historyTable);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(new LineBorder(new Color(51, 65, 85)));

        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // =========================================================
    // SEND TRANSACTION
    // =========================================================

    private void sendTransaction() {

        String txId = transactionIdField.getText().trim();
        String branch = (String) branchBox.getSelectedItem();
        String account = accountField.getText().trim();
        String amountText = amountField.getText().trim();
        String type = (String) typeBox.getSelectedItem();

        int windowSize =
                (Integer) windowSpinner.getValue();

        int lossPercent =
                (Integer) lossSpinner.getValue();

        if (txId.isEmpty()
                || account.isEmpty()
                || amountText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all transaction fields.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid positive amount.",
                    "Invalid Amount",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        cardLayout.show(contentPanel, "Packets");

        packetModel.setRowCount(0);
        consoleArea.setText("");

        statusLabel.setText("TRANSMITTING...");
        statusLabel.setForeground(ORANGE);

        appendLog("==========================================");
        appendLog("SECURE BANKING NETWORK");
        appendLog("==========================================");
        appendLog("");

        appendLog("Transaction ID : " + txId);
        appendLog("Branch         : " + branch);
        appendLog("Account        : " + account);
        appendLog("Amount         : " + amount);
        appendLog("Type           : " + type);
        appendLog("");

        String original =
                txId + "|" +
                branch + "|" +
                account + "|" +
                amount + "|" +
                type;

        appendLog("Original Transaction:");
        appendLog(original);
        appendLog("");

        // ---------------- ENCRYPTION ----------------

        String key = "BANKSECURE2026";

        String encrypted =
                Encryption.encrypt(original, key);

        appendLog("[1] ENCRYPTION");
        appendLog("Encryption: SUCCESS");
        appendLog("Encrypted data generated.");
        appendLog("");

        // ---------------- PACKETIZATION ----------------

        int packetSize = 8;

        ArrayList<Packet> packets =
                new ArrayList<>();

        for (int i = 0;
             i < encrypted.length();
             i += packetSize) {

            int end =
                    Math.min(
                            i + packetSize,
                            encrypted.length()
                    );

            String data =
                    encrypted.substring(i, end);

            String crc =
                    CRC.calculateCRC(data);

            Packet packet =
                    new Packet(
                            packets.size(),
                            data,
                            crc
                    );

            packets.add(packet);
        }

        appendLog("[2] PACKETIZATION");
        appendLog(
                "Packet Size: "
                        + packetSize
                        + " characters"
        );

        appendLog(
                "Total Packets: "
                        + packets.size()
        );

        appendLog("");

        // ---------------- DIJKSTRA ----------------

        appendLog("[3] DIJKSTRA ROUTING");

        String[] nodes = {
                "BRANCH_A",
                "BRANCH_B",
                "BRANCH_C",
                "BRANCH_D",
                "ROUTER_1",
                "ROUTER_2",
                "ROUTER_3",
                "CENTRAL_SERVER"
        };

        int[][] graph = new int[8][8];

        connect(graph, 0, 4, 4);
        connect(graph, 0, 6, 5);

        connect(graph, 1, 5, 3);
        connect(graph, 1, 6, 4);

        connect(graph, 2, 5, 2);
        connect(graph, 2, 6, 6);

        connect(graph, 3, 4, 3);
        connect(graph, 3, 5, 5);

        connect(graph, 4, 7, 6);
        connect(graph, 5, 7, 5);
        connect(graph, 6, 7, 2);

        int source = 0;

        if (branch.equals("BRANCH_B")) source = 1;
        if (branch.equals("BRANCH_C")) source = 2;
        if (branch.equals("BRANCH_D")) source = 3;

        String route =
                calculateRoute(
                        graph,
                        source,
                        7,
                        nodes
                );

        routeLabel.setText(route);

        appendLog("Shortest Route: " + route);
        appendLog("");

        // ---------------- CRC ----------------

        appendLog("[4] CRC ERROR DETECTION");

        for (Packet packet : packets) {

            boolean valid =
                    CRC.verifyCRC(
                            packet.getData(),
                            packet.getCRC()
                    );

            appendLog(
                    "Packet "
                            + packet.getSequenceNumber()
                            + " -> "
                            + (valid
                            ? "CRC VALID"
                            : "CRC ERROR")
            );
        }

        appendLog("");

        // ---------------- TRANSMISSION ----------------

        appendLog("[5] SLIDING WINDOW + GO-BACK-N");
        appendLog(
                "Window Size: "
                        + windowSize
        );

        appendLog(
                "Packet Loss Probability: "
                        + lossPercent
                        + "%"
        );

        Random random = new Random();

        int sent = 0;
        int received = 0;
        int lost = 0;
        int retransmissions = 0;

        long startTime =
                System.nanoTime();

        int i = 0;

        while (i < packets.size()) {

            int end =
                    Math.min(
                            i + windowSize,
                            packets.size()
                    );

            appendLog("");
            appendLog(
                    "Window ["
                            + i
                            + " - "
                            + (end - 1)
                            + "]"
            );

            int failed = -1;

            for (int j = i; j < end; j++) {

                Packet packet = packets.get(j);

                boolean isLost =
                        random.nextInt(100)
                                < lossPercent;

                sent++;

                if (isLost && failed == -1) {

                    packet.setLost(true);

                    lost++;

                    failed = j;

                    packetModel.addRow(
                            new Object[]{
                                    packet.getSequenceNumber(),
                                    packet.getData(),
                                    packet.getCRC(),
                                    "LOST",
                                    "NO"
                            }
                    );

                    appendLog(
                            "Packet "
                                    + packet.getSequenceNumber()
                                    + " -> LOST"
                    );

                    appendLog(
                            "ACK "
                                    + packet.getSequenceNumber()
                                    + " -> NOT RECEIVED"
                    );

                    break;

                } else {

                    packet.setAcknowledged(true);

                    received++;

                    packetModel.addRow(
                            new Object[]{
                                    packet.getSequenceNumber(),
                                    packet.getData(),
                                    packet.getCRC(),
                                    "RECEIVED",
                                    "YES"
                            }
                    );

                    appendLog(
                            "Packet "
                                    + packet.getSequenceNumber()
                                    + " -> RECEIVED"
                    );

                    appendLog(
                            "ACK "
                                    + packet.getSequenceNumber()
                    );
                }
            }

            if (failed != -1) {

                appendLog("");
                appendLog(
                        "GO-BACK-N RECOVERY"
                );

                appendLog(
                        "Lost Packet: "
                                + packets.get(failed)
                                .getSequenceNumber()
                );

                for (int j = failed; j < end; j++) {

                    Packet packet =
                            packets.get(j);

                    sent++;
                    retransmissions++;

                    packet.setLost(false);
                    packet.setAcknowledged(true);

                    appendLog(
                            "Retransmitting Packet "
                                    + packet.getSequenceNumber()
                    );

                    appendLog(
                            "Packet "
                                    + packet.getSequenceNumber()
                                    + " -> RECEIVED"
                    );

                    appendLog(
                            "ACK "
                                    + packet.getSequenceNumber()
                    );
                }
            }

            i = end;
        }

        long finishTime =
                System.nanoTime();

        double seconds =
                (finishTime - startTime)
                        / 1_000_000_000.0;

        if (seconds < 0.001)
            seconds = 0.001;

        double packetLoss =
                sent == 0
                        ? 0
                        : (lost * 100.0 / sent);

        double throughput =
                received / seconds;

        double delay =
                received == 0
                        ? 0
                        : ((sent + retransmissions)
                        * 1.0 / received);

        totalSent += sent;
        totalReceived += received;
        totalLost += lost;
        totalRetransmissions += retransmissions;

        sentValue.setText(
                String.valueOf(totalSent)
        );

        receivedValue.setText(
                String.valueOf(totalReceived)
        );

        lostValue.setText(
                String.valueOf(totalLost)
        );

        retransValue.setText(
                String.valueOf(totalRetransmissions)
        );

        appendLog("");
        appendLog("[6] FINAL CRC VERIFICATION");

        for (Packet packet : packets) {

            boolean valid =
                    CRC.verifyCRC(
                            packet.getData(),
                            packet.getCRC()
                    );

            appendLog(
                    "Packet "
                            + packet.getSequenceNumber()
                            + " -> "
                            + (valid
                            ? "CRC VALID"
                            : "CRC ERROR")
            );
        }

        // ---------------- DECRYPTION ----------------

        String decrypted =
                Encryption.decrypt(
                        encrypted,
                        key
                );

        appendLog("");
        appendLog("[7] DECRYPTION");
        appendLog("Decrypted Transaction:");
        appendLog(decrypted);

        appendLog("");
        appendLog("==========================================");
        appendLog("TRANSACTION STATUS: SUCCESS");
        appendLog("==========================================");

        appendLog("");
        appendLog("Packets Sent       : " + sent);
        appendLog("Packets Received   : " + received);
        appendLog("Packets Lost       : " + lost);
        appendLog(
                String.format(
                        "Packet Loss        : %.2f%%",
                        packetLoss
                )
        );

        appendLog(
                "Retransmissions    : "
                        + retransmissions
        );

        appendLog(
                String.format(
                        "Throughput         : %.2f packets/sec",
                        throughput
                )
        );

        appendLog(
                String.format(
                        "Average Delay      : %.2f ms",
                        delay
                )
        );

        String congestion;

        if (packetLoss >= 40)
            congestion = "HIGH";
        else if (packetLoss >= 15)
            congestion = "MEDIUM";
        else
            congestion = "LOW";

        appendLog(
                "Congestion Level   : "
                        + congestion
        );

        statusLabel.setText("TRANSACTION SUCCESS");
        statusLabel.setForeground(GREEN);

        historyModel.addRow(
                new Object[]{
                        txId,
                        branch,
                        account,
                        String.format("%.2f", amount),
                        type,
                        "SUCCESS"
                }
        );

        throughputValue =
                new JLabel(
                        String.format(
                                "%.2f packets/sec",
                                throughput
                        )
                );

        delayValue =
                new JLabel(
                        String.format(
                                "%.2f ms",
                                delay
                        )
                );
    }

    // =========================================================
    // ROUTING
    // =========================================================

    private void connect(
            int[][] graph,
            int a,
            int b,
            int cost) {

        graph[a][b] = cost;
        graph[b][a] = cost;
    }

    private String calculateRoute(
            int[][] graph,
            int source,
            int destination,
            String[] names) {

        int n = graph.length;

        int[] dist =
                new int[n];

        int[] parent =
                new int[n];

        boolean[] visited =
                new boolean[n];

        Arrays.fill(
                dist,
                Integer.MAX_VALUE
        );

        Arrays.fill(
                parent,
                -1
        );

        dist[source] = 0;

        for (int count = 0;
             count < n;
             count++) {

            int u = -1;

            int min =
                    Integer.MAX_VALUE;

            for (int i = 0;
                 i < n;
                 i++) {

                if (!visited[i]
                        && dist[i] < min) {

                    min = dist[i];
                    u = i;
                }
            }

            if (u == -1)
                break;

            visited[u] = true;

            for (int v = 0;
                 v < n;
                 v++) {

                if (graph[u][v] > 0
                        && !visited[v]
                        && dist[u]
                        != Integer.MAX_VALUE
                        && dist[u] + graph[u][v]
                        < dist[v]) {

                    dist[v] =
                            dist[u]
                                    + graph[u][v];

                    parent[v] = u;
                }
            }
        }

        ArrayList<String> path =
                new ArrayList<>();

        int current =
                destination;

        while (current != -1) {

            path.add(
                    names[current]
            );

            current =
                    parent[current];
        }

        Collections.reverse(path);

        return String.join(
                "  ->  ",
                path
        );
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private JPanel baseCard() {

        JPanel panel =
                new JPanel(new BorderLayout());

        panel.setBackground(CARD);

        panel.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(51, 65, 85)
                        ),
                        new EmptyBorder(
                                20, 22, 20, 22
                        )
                )
        );

        return panel;
    }

    private JLabel sectionTitle(
            String text) {

        JLabel label =
                new JLabel(text);

        label.setForeground(MUTED);
        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        11
                )
        );

        label.setBorder(
                new EmptyBorder(
                        0, 0, 15, 0
                )
        );

        return label;
    }

    private void stylePrimaryButton(
            JButton button) {

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12
                )
        );

        button.setBorder(
                new EmptyBorder(
                        12, 20, 12, 20
                )
        );

        button.setFocusPainted(false);
        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    private void styleTable(
            JTable table) {

        table.setBackground(CARD);
        table.setForeground(WHITE);

        table.setGridColor(
                new Color(51, 65, 85)
        );

        table.setRowHeight(38);

        table.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12
                )
        );

        JTableHeader header =
                table.getTableHeader();

        header.setBackground(
                new Color(15, 23, 42)
        );

        header.setForeground(
                MUTED
        );

        header.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        11
                )
        );

        header.setPreferredSize(
                new Dimension(0, 40)
        );

        table.setSelectionBackground(
                new Color(37, 99, 235)
        );

        table.setSelectionForeground(
                Color.WHITE
        );
    }

    private void appendLog(
            String message) {

        if (consoleArea == null)
            return;

        consoleArea.append(
                message + "\n"
        );

        consoleArea.setCaretPosition(
                consoleArea.getDocument()
                        .getLength()
        );
    }

    // =========================================================
    // MAIN
    // =========================================================

    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                    UIManager
                            .getSystemLookAndFeelClassName()
            );

        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(
                () -> {

                    BankingGUI gui =
                            new BankingGUI();

                    gui.setVisible(true);
                }
        );
    }
}
