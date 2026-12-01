package montecarlo;
import java.util.concurrent.ThreadLocalRandom;
public class SequentialPiEstimator implements PiEstimator {
    @Override
    public double estimatePi(SimulationConfig config) {
        long totalPoints = config.getTotalPoints();
        long insideCircle = 0;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (long i = 0; i < totalPoints; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            if (x * x + y * y <= 1.0) {
                insideCircle++;
            }
        }
        return 4.0 * insideCircle / totalPoints;
    }
}
