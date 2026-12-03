import javax.swing.SwingUtilities;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        StockMarket market = new StockMarket();

        User user = new User("Chandana", 100000);

        List<Transaction> transactions =
            DataManager.loadData(user, market);

        SwingUtilities.invokeLater(() -> {

            new StockTradingGUI(
                user,
                market,
                transactions
            );

        });
    }
}