import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private String type;
    private String stockSymbol;
    private int quantity;
    private double price;
    private String date;

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public Transaction(String type, String stockSymbol,
                       int quantity, double price) {

        this(type, stockSymbol, quantity, price,
             LocalDateTime.now().format(FORMATTER));
    }

    public Transaction(String type, String stockSymbol,
                       int quantity, double price, String date) {

        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getDate() {
        return date;
    }

    public String getDetails() {
        return date + " | " + type + " | " +
               stockSymbol + " | " + quantity +
               " shares | Rs. " +
               String.format("%.2f", price * quantity);
    }
}