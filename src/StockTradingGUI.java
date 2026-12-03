import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

public class StockTradingGUI extends JFrame {

    private User user;
    private StockMarket market;
    private List<Transaction> transactions;

    private DefaultTableModel marketModel;
    private DefaultTableModel portfolioModel;

    private JTable marketTable;
    private JTable portfolioTable;

    private JLabel balanceLabel;
    private JLabel portfolioValueLabel;
    private JLabel totalValueLabel;
    private JLabel profitLossLabel;

    private JTextField symbolField;
    private JTextField quantityField;

    private JTextArea transactionArea;

    public StockTradingGUI(
            User user,
            StockMarket market,
            List<Transaction> transactions) {

        this.user = user;
        this.market = market;
        this.transactions = transactions;

        setTitle("Stock Trading Platform");
        setSize(1150, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        createInterface();
        refreshTables();
        loadTransactionHistory();

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                savePortfolio();

                dispose();
            }
        });

        setVisible(true);
    }

    private void createInterface() {

        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
            "STOCK TRADING PLATFORM",
            SwingConstants.CENTER
        );

        heading.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        heading.setForeground(new Color(25, 70, 130));

        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        add(heading, BorderLayout.NORTH);

        // Main tables
        JPanel mainPanel = new JPanel(
            new GridLayout(1, 2, 10, 10)
        );

        // Market table
        String[] marketColumns = {
            "Symbol",
            "Company Name",
            "Price (Rs.)"
        };

        marketModel = new DefaultTableModel(
            marketColumns, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        marketTable = new JTable(marketModel);
        marketTable.setRowHeight(25);

        JScrollPane marketScroll =
            new JScrollPane(marketTable);

        JPanel marketPanel =
            new JPanel(new BorderLayout());

        marketPanel.setBorder(
            BorderFactory.createTitledBorder(
                "STOCK MARKET DATA"
            )
        );

        marketPanel.add(
            marketScroll,
            BorderLayout.CENTER
        );

        mainPanel.add(marketPanel);

        // Portfolio table
        String[] portfolioColumns = {
            "Symbol",
            "Quantity",
            "Price (Rs.)",
            "Value (Rs.)"
        };

        portfolioModel = new DefaultTableModel(
            portfolioColumns, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        portfolioTable = new JTable(portfolioModel);
        portfolioTable.setRowHeight(25);

        JScrollPane portfolioScroll =
            new JScrollPane(portfolioTable);

        JPanel portfolioPanel =
            new JPanel(new BorderLayout());

        portfolioPanel.setBorder(
            BorderFactory.createTitledBorder(
                "MY PORTFOLIO"
            )
        );

        portfolioPanel.add(
            portfolioScroll,
            BorderLayout.CENTER
        );

        mainPanel.add(portfolioPanel);

        add(mainPanel, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel();

        bottomPanel.setLayout(
            new BoxLayout(
                bottomPanel,
                BoxLayout.Y_AXIS
            )
        );

        // Account information
        JPanel accountPanel = new JPanel(
            new GridLayout(2, 2, 15, 8)
        );

        accountPanel.setBorder(
            BorderFactory.createTitledBorder(
                "ACCOUNT SUMMARY"
            )
        );

        balanceLabel = new JLabel();
        portfolioValueLabel = new JLabel();
        totalValueLabel = new JLabel();
        profitLossLabel = new JLabel();

        accountPanel.add(balanceLabel);
        accountPanel.add(portfolioValueLabel);
        accountPanel.add(totalValueLabel);
        accountPanel.add(profitLossLabel);

        bottomPanel.add(accountPanel);

        // Trading controls
        JPanel tradePanel = new JPanel(
            new FlowLayout(
                FlowLayout.CENTER, 10, 10
            )
        );

        tradePanel.setBorder(
            BorderFactory.createTitledBorder(
                "BUY / SELL STOCKS"
            )
        );

        symbolField = new JTextField(9);
        quantityField = new JTextField(6);

        JButton buyButton = new JButton("BUY");
        JButton sellButton = new JButton("SELL");

        JButton updateButton =
            new JButton("UPDATE MARKET");

        JButton saveButton =
            new JButton("SAVE PORTFOLIO");

        tradePanel.add(new JLabel("Stock Symbol:"));
        tradePanel.add(symbolField);

        tradePanel.add(new JLabel("Quantity:"));
        tradePanel.add(quantityField);

        tradePanel.add(buyButton);
        tradePanel.add(sellButton);
        tradePanel.add(updateButton);
        tradePanel.add(saveButton);

        bottomPanel.add(tradePanel);

        // Transaction history
        JPanel historyPanel =
            new JPanel(new BorderLayout());

        historyPanel.setBorder(
            BorderFactory.createTitledBorder(
                "TRANSACTION HISTORY"
            )
        );

        transactionArea = new JTextArea(5, 50);
        transactionArea.setEditable(false);
        transactionArea.setFont(
            new Font("Monospaced", Font.PLAIN, 12)
        );

        JScrollPane historyScroll =
            new JScrollPane(transactionArea);

        historyPanel.add(
            historyScroll,
            BorderLayout.CENTER
        );

        bottomPanel.add(historyPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        buyButton.addActionListener(e -> buyStock());

        sellButton.addActionListener(e -> sellStock());

        updateButton.addActionListener(e -> updateMarket());

        saveButton.addActionListener(e -> savePortfolio());
    }

    // BUY STOCK
    private void buyStock() {

        try {

            String symbol =
                symbolField.getText().trim().toUpperCase();

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            Stock stock = market.getStock(symbol);

            if (stock == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Invalid stock symbol!"
                );

                return;
            }

            user.buyStock(stock, quantity);

            Transaction transaction = new Transaction(
                "BUY",
                symbol,
                quantity,
                stock.getPrice()
            );

            transactions.add(transaction);

            refreshTables();
            loadTransactionHistory();
            savePortfolio();
            clearFields();

            JOptionPane.showMessageDialog(
                this,
                "Stock purchased successfully!"
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Enter a valid quantity!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );
        }
    }

    // SELL STOCK
    private void sellStock() {

        try {

            String symbol =
                symbolField.getText().trim().toUpperCase();

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            Stock stock = market.getStock(symbol);

            if (stock == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Invalid stock symbol!"
                );

                return;
            }

            user.sellStock(stock, quantity);

            Transaction transaction = new Transaction(
                "SELL",
                symbol,
                quantity,
                stock.getPrice()
            );

            transactions.add(transaction);

            refreshTables();
            loadTransactionHistory();
            savePortfolio();
            clearFields();

            JOptionPane.showMessageDialog(
                this,
                "Stock sold successfully!"
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Enter a valid quantity!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );
        }
    }

    // UPDATE MARKET PRICES
    private void updateMarket() {

        market.updateMarketPrices();

        refreshTables();

        savePortfolio();

        JOptionPane.showMessageDialog(
            this,
            "Market prices updated successfully!"
        );
    }

    // REFRESH TABLES AND ACCOUNT DETAILS
    private void refreshTables() {

        marketModel.setRowCount(0);

        for (Stock stock : market.getStocks()) {

            marketModel.addRow(new Object[] {

                stock.getSymbol(),

                stock.getCompanyName(),

                String.format(
                    "%.2f",
                    stock.getPrice()
                )
            });
        }

        portfolioModel.setRowCount(0);

        for (Map.Entry<String, Integer> entry :
                user.getHoldings().entrySet()) {

            Stock stock =
                market.getStock(entry.getKey());

            if (stock != null) {

                double value =
                    stock.getPrice() * entry.getValue();

                portfolioModel.addRow(new Object[] {

                    stock.getSymbol(),

                    entry.getValue(),

                    String.format(
                        "%.2f",
                        stock.getPrice()
                    ),

                    String.format(
                        "%.2f",
                        value
                    )
                });
            }
        }

        double portfolioValue =
            user.getPortfolioValue(market);

        double totalAssets =
            user.getTotalAssets(market);

        double profitLoss =
            user.getProfitLoss(market);

        balanceLabel.setText(
            "Available Balance: Rs. " +
            String.format("%.2f", user.getBalance())
        );

        portfolioValueLabel.setText(
            "Portfolio Value: Rs. " +
            String.format("%.2f", portfolioValue)
        );

        totalValueLabel.setText(
            "Total Assets: Rs. " +
            String.format("%.2f", totalAssets)
        );

        profitLossLabel.setText(
            "Profit/Loss: Rs. " +
            String.format("%.2f", profitLoss)
        );

        if (profitLoss >= 0) {

            profitLossLabel.setForeground(
                new Color(0, 140, 0)
            );

        } else {

            profitLossLabel.setForeground(Color.RED);
        }
    }

    // DISPLAY TRANSACTION HISTORY
    private void loadTransactionHistory() {

        transactionArea.setText("");

        for (Transaction transaction : transactions) {

            transactionArea.append(
                transaction.getDetails() + "\n"
            );
        }
    }

    // SAVE PORTFOLIO
    private void savePortfolio() {

        DataManager.saveData(
            user,
            market,
            transactions
        );
    }

    // CLEAR INPUT FIELDS
    private void clearFields() {

        symbolField.setText("");
        quantityField.setText("");
    }
}