import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StockMarket {

    private List<Stock> stocks;
    private Random random;

    public StockMarket() {

        stocks = new ArrayList<>();
        random = new Random();

        stocks.add(new Stock(
            "TCS", "Tata Consultancy Services", 3500
        ));

        stocks.add(new Stock(
            "INFY", "Infosys", 1800
        ));

        stocks.add(new Stock(
            "RELIANCE", "Reliance Industries", 1450
        ));

        stocks.add(new Stock(
            "HDFC", "HDFC Bank", 1700
        ));

        stocks.add(new Stock(
            "WIPRO", "Wipro", 550
        ));

        stocks.add(new Stock(
            "ITC", "ITC Limited", 450
        ));

        stocks.add(new Stock(
            "SBIN", "State Bank of India", 800
        ));

        stocks.add(new Stock(
            "TATAMOTORS", "Tata Motors", 700
        ));
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    public Stock getStock(String symbol) {

        for (Stock stock : stocks) {

            if (stock.getSymbol().equalsIgnoreCase(symbol)) {
                return stock;
            }
        }

        return null;
    }

    public void updateMarketPrices() {

        for (Stock stock : stocks) {

            double change =
                (random.nextDouble() * 0.04) - 0.02;

            double newPrice =
                stock.getPrice() * (1 + change);

            stock.setPrice(newPrice);
        }
    }

    // This method fixes your current error
    public void setStockPrice(String symbol, double price) {

        Stock stock = getStock(symbol);

        if (stock != null && price > 0
                && Double.isFinite(price)) {

            stock.setPrice(price);
        }
    }
}