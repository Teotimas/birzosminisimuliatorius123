package Models;
import java.util.*;

public class Portfolio {
    private double cash;
    private int shares;
    private final double percentageFee; // 0.001 for 0.1%
    private final double fixedFee;


    public Portfolio(double initialCash, double percentageFee, double fixedFee) {
        this.cash = initialCash;
        this.shares = 0;
        this.percentageFee = percentageFee;
        this.fixedFee = fixedFee;
    }


    public double getCash() {
        return cash;
    }


    public int getShares() {
        return shares;
    }


    public double getNetWorth(double currentPrice) {
        return cash + shares * currentPrice;
    }

    public int buy(int qty, double price) {
        if (qty <= 0) return 0;
        double cost = qty * price;
        double fee = Math.max(fixedFee, cost * percentageFee);
        double total = cost + fee;
        if (total > cash) {
            int affordable = (int) Math.floor((cash - fixedFee) / (price * (1 + percentageFee)));
            if (affordable <= 0) return 0;
            double realCost = affordable * price;
            double realFee = Math.max(fixedFee, realCost * percentageFee);
            cash -= realCost + realFee;
            shares += affordable;
            return affordable;
        } else {
            cash -= total;
            shares += qty;
            return qty;
        }
    }

    public int sell(int qty, double price) {
        if (qty <= 0) return 0;
        int toSell = Math.min(qty, shares);
        if (toSell == 0) return 0;
        double proceeds = toSell * price;
        double fee = Math.max(fixedFee, proceeds * percentageFee);
        cash += proceeds - fee;
        shares -= toSell;
        return toSell;
    }
}