package Models;
import Interfaces.PriceModel;

import java.util.*;


public class Market {
    private final PriceModel model;
    private final List<Double> priceHistory = new ArrayList<>();
    private int step = 0;

    public Market(PriceModel model, double initialPrice) {
        this.model = model;
        priceHistory.add(initialPrice);
    }

    public double getCurrentPrice() {
        return priceHistory.get(priceHistory.size() - 1);
    }

    public double step() {
        double current = getCurrentPrice();
        double next = model.nextPrice(current, step);
        priceHistory.add(next);
        step++;
        return next;
    }


    public List<Double> getPriceHistory() {
        return Collections.unmodifiableList(priceHistory);
    }

    public OptionalDouble sma(int window) {
        if (window <= 0) return OptionalDouble.empty();
        List<Double> h = priceHistory;
        if (h.size() < window) return OptionalDouble.empty();
        double sum = 0.0;
        for (int i = h.size() - window; i < h.size(); i++) sum += h.get(i);
        return OptionalDouble.of(sum / window);
    }
}