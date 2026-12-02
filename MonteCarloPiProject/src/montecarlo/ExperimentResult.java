package montecarlo;

public class ExperimentResult {
    private final String method;
    private final long totalPoints;
    private final int numTasks;
    private final int numThreads;
    private final double estimatedPi;
    private final double runtime;
    private final double absoluteError;
    private final double speedup;

    public ExperimentResult(String method, long totalPoints, int numTasks, int numThreads, double estimatedPi, double runtime, double absoluteError, double speedup) {
        this.method = method;
        this.totalPoints = totalPoints;
        this.numTasks = numTasks;
        this.numThreads = numThreads;
        this.estimatedPi = estimatedPi;
        this.runtime = runtime;
        this.absoluteError = absoluteError;
        this.speedup = speedup;
    }

    public String getMethod() {
        return method;
    }
    public long getTotalPoints() {
        return totalPoints;
    }
    public int getNumTasks() {
        return numTasks;
    }
    public int getNumThreads() {
        return numThreads;
    }
    public double getEstimatedPi() {
        return estimatedPi;
    }
    public double getRuntime() {
        return runtime;
    }
    public double getAbsoluteError() {
        return absoluteError;
    }
    public double getSpeedup() {
        return speedup;
    }

    @Override
    public String toString() {
        return String.format("%s | N=%d | Threads: %d | Pi: %.6f | Error: %.6f | Runtime: %.3f ms | Speedup: %.2fx", method, totalPoints, numThreads, estimatedPi, absoluteError, runtime, speedup);
    }
}