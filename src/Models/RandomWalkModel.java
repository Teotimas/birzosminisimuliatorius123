package Models;
import java.util.*;
import Interfaces.PriceModel;

public class RandomWalkModel implements PriceModel {
    private final Random rnd = new Random();
    private final double vol;

    public RandomWalkModel(double vol) {
        this.vol = vol;
    }

    @Override
    public double nextPrice(double currentPrice, int step) {
        double shock = rnd.nextGaussian() * vol * currentPrice;
        double next = currentPrice + shock;
        return Math.max(0.01, next);
    }
}