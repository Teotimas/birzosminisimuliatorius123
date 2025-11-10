import Interfaces.PriceModel;
import Models.Market;
import Models.MeanReversionModel;
import Models.Portfolio;
import Models.RandomWalkModel;

import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    static volatile boolean running = true;
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        double initialPrice = 10.0;
        double initialCash = 1000;
        double durationSeconds = 100;
        double updateInterval = 2;

        System.out.println("Choose price model:");
        System.out.println("1 - Random Walk");
        System.out.println("2 - Mean Reversion");
        System.out.print("Enter choice [1 or 2]: ");
        int choice = sc.nextInt();

        PriceModel model;

        if (choice == 1) {
            double volatility = 0.02;
            model = new RandomWalkModel(volatility);
            System.out.println("Using Random Walk Model.");
        } else if (choice == 2) {
            double longTermMean = 20.0;
            double reversionSpeed = 0.05;
            double volatility = 0.02;
            model = new MeanReversionModel(longTermMean, reversionSpeed, volatility);
            System.out.println("Using Mean Reversion Model.");
        } else {
            System.out.println("Invalid choice, defaulting to Random Walk Model.");
            model = new RandomWalkModel(0.02);
        }

        Market market = new Market(model, initialPrice);
        Portfolio portfolio = new Portfolio(initialCash, 0.001, 1.0);

        long endTime = System.currentTimeMillis() + (long)(durationSeconds * 1000);


        long finalEndTime = endTime;
        Thread marketThread = new Thread(() -> {
            while (running && System.currentTimeMillis() < finalEndTime) {
                try {
                    Thread.sleep((long)(updateInterval * 1000));
                } catch (InterruptedException ignored) {}
                double newPrice = market.step();
                drawUI(market, portfolio);
                System.out.printf("[Market] New price: %.2f%n", newPrice);
            }
        });

        marketThread.start();

        System.out.println("Game started! You have " + durationSeconds + " seconds.");
        System.out.println("Commands: BUY <qty>, SELL <qty>, HOLD, STATUS, QUIT");

        while (System.currentTimeMillis() < endTime) {
            if (portfolio.getNetWorth(market.getCurrentPrice()) <= 0) {
                System.out.println("You are bankrupt! Game over.");
                break;
            }
            System.out.print("> ");
            String line = sc.nextLine().trim();
            String[] parts = line.split("\\s+");
            if (parts.length == 0) continue;

            String cmd = parts[0].toUpperCase();
            double price = market.getCurrentPrice();

            switch (cmd) {
                case "BUY":
                    int qty = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
                    int bought = portfolio.buy(qty, price);
                    System.out.printf("Bought %d @ %.2f%n", bought, price);
                    break;
                case "SELL":
                    int sqty = parts.length > 1 ? Integer.parseInt(parts[1]) : portfolio.getShares();
                    int sold = portfolio.sell(sqty, price);
                    System.out.printf("Sold %d @ %.2f%n", sold, price);
                    break;
                case "STATUS":
                    System.out.printf("Cash: %.2f | Shares: %d | Net worth: %.2f | Price: %.2f%n",
                            portfolio.getCash(), portfolio.getShares(),
                            portfolio.getNetWorth(price), price);
                    break;
                case "QUIT":
                    endTime = System.currentTimeMillis();
                    running = false;
                    marketThread.interrupt();
                    break;
                default:
                    System.out.println("Unknown command.");
            }
        }

        System.out.println("\nGame ended!");
        System.out.printf("Final price: %.2f | Net worth: %.2f%n",
                market.getCurrentPrice(), portfolio.getNetWorth(market.getCurrentPrice()));
    }

    private static void drawUI(Market market, Portfolio portfolio) {
        double price = market.getCurrentPrice();
        double net = portfolio.getNetWorth(price);


        System.out.println(new String(new char[50]).replace("\0", "\r\n"));


        System.out.println("                                            ");
        System.out.println("┌──────────────────────────────────────────┐");
        System.out.printf ("│ Price: %-10.2f Shares: %-6d          %n", price, portfolio.getShares());
        System.out.printf ("│ Cash:  %-10.2f Net Worth: %-10.2f %n", portfolio.getCash(), net);
        System.out.println("├──────────────────────────────────────────┤");
        System.out.println("│ Commands: BUY <qty>, SELL <qty>, STATUS  │");
        System.out.println("│ HOLD (do nothing), QUIT (exit game)      │");
        System.out.println("└──────────────────────────────────────────┘");
    }
}
