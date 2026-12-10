package montecarlo;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException {
        long[] pointCounts = {100_000L, 1_000_000L, 10_000_000L};
        int[] threadCounts = {1, 2, 4, 8};
        int tasksPerThread = 4;
        int warmupRuns = 3;
        int repeatCount = 10;
        System.out.println("Available cores: " + Runtime.getRuntime().availableProcessors());
        PiExperimentRunner runner = new PiExperimentRunner(pointCounts, threadCounts, tasksPerThread, warmupRuns, repeatCount);
        List<ExperimentResult> results = runner.runExperiments();
        CsvExporter.exportResults(results, Paths.get("results", "results.csv"));
        List<ConvergenceExperiment.Sample> samples = new ConvergenceExperiment(10, 7, 4).run();
        ChartWriter.drawConvergence(samples, Paths.get("results", "convergence.png"));
        ScatterPlot.drawPointScatter(5000, 42L, Paths.get("results", "points_scatter.png"));
        System.out.println("Saved results/results.csv, results/convergence.png and results/points_scatter.png");
    }
}