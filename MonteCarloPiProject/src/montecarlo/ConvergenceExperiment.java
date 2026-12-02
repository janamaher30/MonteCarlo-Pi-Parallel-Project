package montecarlo;

import java.util.ArrayList;
import java.util.List;

public class ConvergenceExperiment {

    public static class Sample {
        private final long n;
        private final double estimate;

        public Sample(long n, double estimate) {
            this.n = n;
            this.estimate = estimate;
        }

        public long getN() { return n; }
        public double getEstimate() { return estimate; }
        public double getAbsoluteError() { return Math.abs(estimate - Math.PI); }
    }

    private final int trialsPerN;
    private final int maxExponent;
    private final int threads;

    public ConvergenceExperiment(int trialsPerN, int maxExponent, int threads) {
        this.trialsPerN = trialsPerN;
        this.maxExponent = maxExponent;
        this.threads = threads;
    }

    public List<Sample> run() {
        PiEstimator estimator = new ParallelPiEstimator();
        List<Sample> samples = new ArrayList<>();
        long n = 1000;
        for (int exponent = 3; exponent <= maxExponent; exponent++) {
            SimulationConfig config = new SimulationConfig(n, threads, threads);
            for (int trial = 0; trial < trialsPerN; trial++) {
                samples.add(new Sample(n, estimator.estimatePi(config)));
            }
            n *= 10;
        }
        return samples;
    }
}