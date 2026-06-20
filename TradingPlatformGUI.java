package com.trading.simulator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Swing GUI: contains display and input code only; trades are delegated to TradingPlatform. */
public class TradingPlatformGUI extends JFrame {
    private final TradingPlatform platform;
    private final DataStore dataStore;
    private final DefaultTableModel marketModel = marketModel();
    private final DefaultTableModel portfolioModel = nonEditableModel(new String[]{"Symbol", "Quantity", "Avg. Cost", "Current Price", "Market Value", "Profit / Loss"});
    private final DefaultTableModel transactionModel = nonEditableModel(new String[]{"Timestamp", "Type", "Symbol", "Quantity", "Price", "Total"});
    private final TableRowSorter<DefaultTableModel> marketSorter = new TableRowSorter<>(marketModel);
    private final JComboBox<String> stockSelector = new JComboBox<>();
    private final JTextField quantityField = new JTextField("1", 8);
    private final JLabel cashValue = new JLabel();
    private final JLabel portfolioValue = new JLabel();
    private final JLabel netWorthValue = new JLabel();
    private final JLabel dailyPnlValue = new JLabel();
    private final JLabel gainerValue = new JLabel();
    private final JLabel loserValue = new JLabel();
    private final JLabel tradeStatus = new JLabel("Choose a stock and enter a quantity.");
    private final JLabel updatedAt = new JLabel();
    private final Color background = new Color(15, 23, 42);
    private final Color surface = new Color(30, 41, 59);
    private final Color muted = new Color(148, 163, 184);
    private final Color green = new Color(34, 197, 94);
    private final Color red = new Color(248, 113, 113);

    public TradingPlatformGUI(TradingPlatform platform, DataStore dataStore) {
        this.platform = platform;
        this.dataStore = dataStore;
        setTitle("Stock Trading Platform Simulator");
        setSize(1100, 720);
        setMinimumSize(new Dimension(850, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        buildInterface();
        refreshAll();
        // Periodic ticks simulate a live market; users can still refresh manually.
        new Timer(15_000, event -> refreshMarketPrices()).start();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { saveAndClose(); }
        });
    }

    private void buildInterface() {
        getContentPane().setBackground(background);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        add(createHeader(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("Dashboard", createDashboard());
        tabs.addTab("Market Watch", createMarketWatch());
        tabs.addTab("Trade Desk", createTradeDesk());
        tabs.addTab("Portfolio", createPortfolio());
        tabs.addTab("Transactions", createTransactions());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(background);
        JPanel titleBox = new JPanel(new GridLayout(2, 1)); titleBox.setBackground(background);
        JLabel title = new JLabel("Stock Trading Platform Simulator"); title.setForeground(Color.WHITE); title.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel user = new JLabel("Virtual account: " + platform.getUser().getUsername()); user.setForeground(muted); user.setFont(new Font("SansSerif", Font.PLAIN, 14));
        titleBox.add(title); titleBox.add(user);
        JButton save = createButton("Save Data", new Color(37, 99, 235)); save.addActionListener(e -> saveData());
        header.add(titleBox, BorderLayout.WEST); header.add(save, BorderLayout.EAST);
        return header;
    }

    private JPanel createDashboard() {
        JPanel page = pagePanel(new BorderLayout(10, 10));
        JPanel cards = new JPanel(new GridLayout(2, 2, 10, 10)); cards.setOpaque(false);
        cards.add(metricCard("Available Cash", cashValue, Color.WHITE));
        cards.add(metricCard("Portfolio Value", portfolioValue, Color.WHITE));
        cards.add(metricCard("Net Worth", netWorthValue, new Color(96, 165, 250)));
        cards.add(metricCard("Daily Profit / Loss", dailyPnlValue, green));
        page.add(cards, BorderLayout.NORTH);
        JPanel summary = new JPanel(new GridLayout(4, 1, 5, 5)); summary.setBackground(surface); summary.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JLabel heading = new JLabel("Market Summary"); heading.setForeground(Color.WHITE); heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        gainerValue.setForeground(green); loserValue.setForeground(red); updatedAt.setForeground(muted);
        summary.add(heading); summary.add(gainerValue); summary.add(loserValue); summary.add(updatedAt);
        page.add(summary, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT)); actions.setOpaque(false);
        JButton refresh = createButton("Refresh Market Prices", new Color(8, 145, 178)); refresh.addActionListener(e -> refreshMarketPrices());
        actions.add(refresh); page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createMarketWatch() {
        JPanel page = pagePanel(new BorderLayout(8, 8));
        JPanel controls = new JPanel(new BorderLayout(8, 0)); controls.setOpaque(false);
        JTextField search = new JTextField(); search.setToolTipText("Search by stock symbol or company");
        search.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JLabel label = new JLabel(" Search stocks: "); label.setForeground(Color.WHITE);
        controls.add(label, BorderLayout.WEST); controls.add(search, BorderLayout.CENTER);
        JButton refresh = createButton("Refresh", new Color(8, 145, 178)); refresh.addActionListener(e -> refreshMarketPrices()); controls.add(refresh, BorderLayout.EAST);
        JTable table = createTable(marketModel); table.setRowSorter(marketSorter); addMarketRenderers(table);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = search.getText().trim();
                marketSorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
            }
        });
        page.add(controls, BorderLayout.NORTH); page.add(new JScrollPane(table), BorderLayout.CENTER);
        return page;
    }

    private JPanel createTradeDesk() {
        JPanel page = pagePanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 16, 16)); form.setBackground(surface); form.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        addFormRow(form, "Stock", stockSelector);
        addFormRow(form, "Quantity", quantityField);
        JLabel currentPrice = new JLabel("Select a stock to see its market price."); currentPrice.setForeground(muted);
        stockSelector.addActionListener(e -> {
            Stock selected = platform.getMarket().findStock((String) stockSelector.getSelectedItem());
            currentPrice.setText(selected == null ? "" : "Current price: " + Money.format(selected.getCurrentPrice()));
        });
        form.add(new JLabel("")); form.add(currentPrice);
        JButton buy = createButton("Buy Stock", green); buy.addActionListener(e -> executeTrade(true));
        JButton sell = createButton("Sell Stock", new Color(220, 38, 38)); sell.addActionListener(e -> executeTrade(false));
        form.add(buy); form.add(sell);
        tradeStatus.setForeground(muted); form.add(new JLabel("Status")); form.add(tradeStatus);
        page.add(form, BorderLayout.NORTH);
        JLabel note = new JLabel("Orders execute immediately at the currently displayed simulated price."); note.setForeground(muted); note.setBorder(BorderFactory.createEmptyBorder(16, 40, 0, 0));
        page.add(note, BorderLayout.CENTER);
        return page;
    }

    private JPanel createPortfolio() {
        JPanel page = pagePanel(new BorderLayout(8, 8));
        JTable table = createTable(portfolioModel); addPriceRenderers(table, 2, 3, 4, 5);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        JLabel report = new JLabel("Portfolio performance is calculated against weighted average purchase cost."); report.setForeground(muted);
        page.add(report, BorderLayout.SOUTH); return page;
    }

    private JPanel createTransactions() {
        JPanel page = pagePanel(new BorderLayout());
        JTable table = createTable(transactionModel); addPriceRenderers(table, 4, 5);
        page.add(new JScrollPane(table), BorderLayout.CENTER); return page;
    }

    private void executeTrade(boolean isBuy) {
        String symbol = (String) stockSelector.getSelectedItem();
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            String confirmation = isBuy ? platform.buyStock(symbol, quantity) : platform.sellStock(symbol, quantity);
            boolean successful = confirmation.startsWith("BUY confirmed") || confirmation.startsWith("SELL confirmed");
            tradeStatus.setText(confirmation); tradeStatus.setForeground(successful ? green : red);
            if (successful) {
                refreshAll();
                JOptionPane.showMessageDialog(this, confirmation, "Transaction Confirmation", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException exception) {
            tradeStatus.setText("Quantity must be a whole number."); tradeStatus.setForeground(red);
        }
    }

    private void refreshMarketPrices() { platform.getMarket().refreshPrices(); refreshAll(); }

    private void refreshAll() {
        refreshMarketTable(); refreshPortfolioTable(); refreshTransactionTable(); refreshSelector(); refreshDashboard();
    }
    private void refreshMarketTable() {
        marketModel.setRowCount(0);
        for (Stock stock : platform.getMarket().getStocks()) marketModel.addRow(new Object[]{stock.getSymbol(), stock.getCompanyName(), stock.getCurrentPrice(), stock.getDailyChangePercent()});
    }
    private void refreshPortfolioTable() {
        portfolioModel.setRowCount(0);
        for (Portfolio.Holding h : platform.getUser().getPortfolio().getHoldings()) {
            Stock stock = platform.getMarket().findStock(h.getSymbol());
            if (stock == null) continue;
            double value = h.getQuantity() * stock.getCurrentPrice();
            double profit = value - h.getQuantity() * h.getAveragePurchasePrice();
            portfolioModel.addRow(new Object[]{h.getSymbol(), h.getQuantity(), h.getAveragePurchasePrice(), stock.getCurrentPrice(), value, profit});
        }
    }
    private void refreshTransactionTable() {
        transactionModel.setRowCount(0);
        for (int i = platform.getTransactions().size() - 1; i >= 0; i--) {
            Transaction t = platform.getTransactions().get(i);
            transactionModel.addRow(new Object[]{t.getFormattedTimestamp(), t.getType(), t.getSymbol(), t.getQuantity(), t.getPrice(), t.getTotal()});
        }
    }
    private void refreshSelector() {
        String prior = (String) stockSelector.getSelectedItem();
        DefaultComboBoxModel<String> choices = new DefaultComboBoxModel<>();
        for (Stock stock : platform.getMarket().getStocks()) choices.addElement(stock.getSymbol());
        stockSelector.setModel(choices);
        if (prior != null) stockSelector.setSelectedItem(prior);
    }
    private void refreshDashboard() {
        User user = platform.getUser(); Portfolio p = user.getPortfolio(); Market market = platform.getMarket();
        cashValue.setText(Money.format(user.getBalance())); portfolioValue.setText(Money.format(p.getMarketValue(market))); netWorthValue.setText(Money.format(platform.getNetWorth()));
        double daily = p.getDailyProfitLoss(market); dailyPnlValue.setText((daily >= 0 ? "+" : "") + Money.format(daily)); dailyPnlValue.setForeground(daily >= 0 ? green : red);
        Stock gainer = market.getTopGainer(); Stock loser = market.getTopLoser();
        gainerValue.setText("Top gainer: " + gainer.getSymbol() + " (" + String.format("%+.2f%%", gainer.getDailyChangePercent()) + ")");
        loserValue.setText("Top loser: " + loser.getSymbol() + " (" + String.format("%+.2f%%", loser.getDailyChangePercent()) + ")");
        updatedAt.setText("Last market update: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss")));
    }

    private void saveData() {
        try { dataStore.save(platform); JOptionPane.showMessageDialog(this, "Account, holdings, and history saved to the storage folder.", "Saved", JOptionPane.INFORMATION_MESSAGE); }
        catch (IOException exception) { JOptionPane.showMessageDialog(this, "Could not save data: " + exception.getMessage(), "Save error", JOptionPane.ERROR_MESSAGE); }
    }
    private void saveAndClose() { try { dataStore.save(platform); } catch (IOException exception) { System.err.println("Save error: " + exception.getMessage()); } dispose(); }

    private JPanel pagePanel(BorderLayout layout) { JPanel panel = new JPanel(layout); panel.setBackground(background); panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4)); return panel; }
    private JPanel metricCard(String title, JLabel value, Color valueColor) {
        JPanel card = new JPanel(new GridLayout(2, 1)); card.setBackground(surface); card.setBorder(BorderFactory.createEmptyBorder(17, 20, 17, 20));
        JLabel heading = new JLabel(title); heading.setForeground(muted); heading.setFont(new Font("SansSerif", Font.PLAIN, 14));
        value.setForeground(valueColor); value.setFont(new Font("SansSerif", Font.BOLD, 22)); card.add(heading); card.add(value); return card;
    }
    private void addFormRow(JPanel panel, String label, Component field) { JLabel heading = new JLabel(label); heading.setForeground(Color.WHITE); heading.setFont(new Font("SansSerif", Font.BOLD, 14)); panel.add(heading); panel.add(field); }
    private JButton createButton(String title, Color color) { JButton button = new JButton(title); button.setForeground(Color.WHITE); button.setBackground(color); button.setFocusPainted(false); button.setFont(new Font("SansSerif", Font.BOLD, 13)); return button; }
    private JTable createTable(DefaultTableModel model) { JTable table = new JTable(model); table.setRowHeight(27); table.setFont(new Font("SansSerif", Font.PLAIN, 13)); table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13)); return table; }
    private void addPriceRenderers(JTable table, int... columns) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) {
                if (value instanceof Double) {
                    double number = (Double) value;
                    setText(Money.format(number)); setHorizontalAlignment(SwingConstants.RIGHT); setForeground(number < 0 ? red : Color.DARK_GRAY);
                } else super.setValue(value);
            }
        };
        for (int column : columns) table.getColumnModel().getColumn(column).setCellRenderer(renderer);
    }
    private void addMarketRenderers(JTable table) {
        addPriceRenderers(table, 2);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) {
                double change = value instanceof Double ? (Double) value : 0;
                setText(String.format("%+.2f%%", change));
                setHorizontalAlignment(SwingConstants.RIGHT);
                setForeground(change >= 0 ? new Color(21, 128, 61) : new Color(185, 28, 28));
            }
        });
    }
    private static DefaultTableModel nonEditableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int row, int column) { return false; } };
    }
    private static DefaultTableModel marketModel() {
        return new DefaultTableModel(new String[]{"Symbol", "Company", "Current Price", "Daily Change"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) { return column >= 2 ? Double.class : String.class; }
        };
    }
}
