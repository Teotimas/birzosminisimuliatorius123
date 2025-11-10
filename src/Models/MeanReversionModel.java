package Models;
import java.util.*;
import Interfaces.PriceModel;

public class MeanReversionModel implements PriceModel {
    private final Random rnd = new Random();
    private final double longTermMean;
    private final double speed;
    private final double vol;

    public MeanReversionModel(double longTermMean, double speed, double vol) {
        this.longTermMean = longTermMean;
        this.speed = speed;
        this.vol = vol;
    }

    @Override
    public double nextPrice(double currentPrice, int step) {
        double drift = speed * (longTermMean - currentPrice);
        double shock = rnd.nextGaussian() * vol * currentPrice;
        double next = currentPrice + drift + shock;
        return Math.max(0.01, next);
    }
}