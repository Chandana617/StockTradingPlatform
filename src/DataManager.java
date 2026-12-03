import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DataManager {

    private static final String FILE_NAME = "portfolio.txt";

    public static void saveData(
            User user,
            StockMarket market,
            List<Transaction> transactions) {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(FILE_NAME))) {

            writer.write("BALANCE|" + user.getBalance());
            writer.newLine();

            writer.write(
                "INITIAL|" + user.getInitialInvestment()
            );
            writer.newLine();

            for (Stock stock : market.getStocks()) {

                writer.write(
                    "PRICE|" + stock.getSymbol() +
                    "|" + stock.getPrice()
                );

                writer.newLine();
            }

            for (Map.Entry<String, Integer> entry :
                    user.getHoldings().entrySet()) {

                writer.write(
                    "HOLDING|" + entry.getKey() +
                    "|" + entry.getValue()
                );

                writer.newLine();
            }

            for (Transaction transaction : transactions) {

                writer.write(
                    "TX|" + transaction.getType() +
                    "|" + transaction.getStockSymbol() +
                    "|" + transaction.getQuantity() +
                    "|" + transaction.getPrice() +
                    "|" + transaction.getDate()
                );

                writer.newLine();
            }

            System.out.println("Portfolio saved successfully!");

        } catch (IOException e) {

            System.out.println(
                "Error saving data: " + e.getMessage()
            );
        }
    }

    public static List<Transaction> loadData(
            User user,
            StockMarket market) {

        List<Transaction> transactions = new ArrayList<>();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return transactions;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", 6);

                try {

                    switch (parts[0]) {

                        case "BALANCE":

                            user.setBalance(
                                Double.parseDouble(parts[1])
                            );

                            break;

                        case "INITIAL":

                            user.setInitialInvestment(
                                Double.parseDouble(parts[1])
                            );

                            break;

                        case "PRICE":

                            market.setStockPrice(
                                parts[1],
                                Double.parseDouble(parts[2])
                            );

                            break;

                        case "HOLDING":

                            user.addHolding(
                                parts[1],
                                Integer.parseInt(parts[2])
                            );

                            break;

                        case "TX":

                            if (parts.length == 6) {

                                transactions.add(
                                    new Transaction(
                                        parts[1],
                                        parts[2],
                                        Integer.parseInt(parts[3]),
                                        Double.parseDouble(parts[4]),
                                        parts[5]
                                    )
                                );
                            }

                            break;
                    }

                } catch (NumberFormatException |
                         ArrayIndexOutOfBoundsException e) {

                    System.out.println(
                        "Skipping invalid saved record."
                    );
                }
            }

            System.out.println("Portfolio loaded successfully!");

        } catch (IOException e) {

            System.out.println(
                "Error loading data: " + e.getMessage()
            );
        }

        return transactions;
    }
}