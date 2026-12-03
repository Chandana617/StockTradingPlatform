import java.util.HashMap;
import java.util.Map;

public class User {

    private String username;
    private double balance;
    private double initialInvestment;

    private Map<String, Integer> holdings;

    public User(String username, double balance) {
        this.username = username;
        this.balance = balance;
        this.initialInvestment = balance;
        this.holdings = new HashMap<>();
    }

    public String getUsername() {
        return username;
    }

    public double getBalance() {
        return balance;
    }

    public double getInitialInvestment() {
        return initialInvestment;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public void setBalance(double balance) {
        if (balance >= 0 && Double.isFinite(balance)) {
            this.balance = balance;
        }
    }

    public void setInitialInvestment(double amount) {
        if (amount > 0 && Double.isFinite(amount)) {
            this.initialInvestment = amount;
        }
    }

    public void buyStock(Stock stock, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero!"
            );
        }

        double cost = stock.getPrice() * quantity;

        if (balance < cost) {
            throw new IllegalArgumentException(
                "Insufficient balance!"
            );
        }

        balance -= cost;

        String symbol = stock.getSymbol();

        holdings.put(
            symbol,
            holdings.getOrDefault(symbol, 0) + quantity
        );
    }

    public void sellStock(Stock stock, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero!"
            );
        }

        String symbol = stock.getSymbol();

        int available = holdings.getOrDefault(symbol, 0);

        if (available < quantity) {
            throw new IllegalArgumentException(
                "Not enough shares available!"
            );
        }

        balance += stock.getPrice() * quantity;

        int remaining = available - quantity;

        if (remaining == 0) {
            holdings.remove(symbol);
        } else {
            holdings.put(symbol, remaining);
        }
    }

    public void addHolding(String symbol, int quantity) {
        if (quantity > 0) {
            holdings.put(
                symbol,
                holdings.getOrDefault(symbol, 0) + quantity
            );
        }
    }

    public double getPortfolioValue(StockMarket market) {

        double total = 0;

        for (Map.Entry<String, Integer> entry :
                holdings.entrySet()) {

            Stock stock = market.getStock(entry.getKey());

            if (stock != null) {
                total += stock.getPrice() * entry.getValue();
            }
        }

        return total;
    }

    public double getTotalAssets(StockMarket market) {
        return balance + getPortfolioValue(market);
    }

    public double getProfitLoss(StockMarket market) {
        return getTotalAssets(market) - initialInvestment;
    }
}