package montecarlo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PiExperimentRunner {
    private final long[] pointCounts;
    private final int[] threadCounts;
    private final int tasksPerThread;
    private final int warmupRuns;
    private final int repeatCount;
    private final PiEstimator sequentialEstimator = new SequentialPiEstimator();
    private final PiEstimator parallelEstimator = new ParallelPiEstimator();

    public PiExperimentRunner(long[] pointCounts, int[] threadCounts, int tasksPerThread, int warmupRuns, int repeatCount) {
        this.pointCounts = pointCounts;
        this.threadCounts = threadCounts;
        this.tasksPerThread = tasksPerThread;
        this.warmupRuns = warmupRuns;
        this.repeatCount = repeatCount;
    }
    public List<ExperimentResult> runExperiments() {
        List<ExperimentResult> results = new ArrayList<>();
        System.out.println("========== MONTE CARLO PI EXPERIMENTS ==========");
        System.out.println("Actual PI = " + Math.PI);
        System.out.printf(Locale.US, "%-12s %-12s %-7s %-9s %-16s %-14s %-14s %-10s%n",
                "Points (N)", "Method", "Tasks", "Threads", "Estimated PI", "Time (ms)", "Abs. Error", "Speedup");
        System.out.println("-----------------------------------------------------------------------------------------------");
        for (long totalPoints : pointCounts) {
            SimulationConfig sequentialConfig = new SimulationConfig(totalPoints, 1, 1);
            ExperimentResult sequentialResult = measure("Sequential", sequentialEstimator, sequentialConfig);
            printResult(sequentialResult);
            results.add(sequentialResult);
            for (int numThreads : threadCounts) {
                int numTasks = numThreads * tasksPerThread;
                SimulationConfig parallelConfig = new SimulationConfig(totalPoints, numTasks, numThreads);
                ExperimentResult parallelStats = measure("Parallel", parallelEstimator, parallelConfig);
                double speedup = sequentialResult.getRuntime() / parallelStats.getRuntime();
                ExperimentResult parallelResult = new ExperimentResult("Parallel", totalPoints, numTasks, numThreads, parallelStats.getEstimatedPi(), parallelStats.getRuntime(), parallelStats.getAbsoluteError(), speedup);
                printResult(parallelResult);
                results.add(parallelResult);
            }
            System.out.println();
        }
        return results;
    }
    private ExperimentResult measure(String method, PiEstimator estimator, SimulationConfig config) {
        for (int i = 0; i < warmupRuns; i++) {
            estimator.estimatePi(config);
        }
        double totalPi = 0.0;
        double totalTime = 0.0;
        double totalError = 0.0;
        for (int i = 0; i < repeatCount; i++) {
            long startTime = System.nanoTime();
            double estimatedPi = estimator.estimatePi(config);
            long endTime = System.nanoTime();
            totalPi += estimatedPi;
            totalTime += (endTime - startTime) / 1_000_000.0;
            totalError += Math.abs(estimatedPi - Math.PI);
        }
        return new ExperimentResult(method, config.getTotalPoints(), config.getNumTasks(), config.getNumThreads(), totalPi / repeatCount, totalTime / repeatCount, totalError / repeatCount, Double.NaN);
    }
    private void printResult(ExperimentResult r) {
        String speedupText = Double.isNaN(r.getSpeedup()) ? "-" : String.format(Locale.US, "%.3f", r.getSpeedup());
        System.out.printf(Locale.US, "%-12d %-12s %-7d %-9d %-16.8f %-14.3f %-14.8f %-10s%n", r.getTotalPoints(), r.getMethod(), r.getNumTasks(), r.getNumThreads(), r.getEstimatedPi(), r.getRuntime(), r.getAbsoluteError(), speedupText);
    }
}