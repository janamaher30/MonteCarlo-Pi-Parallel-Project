package montecarlo;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class CsvExporter {

    public static void exportResults(List<ExperimentResult> results, Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("method,N,tasks,threads,pi,abs_error,time_ms,speedup\n");
            for (ExperimentResult r : results) {
                String speedup = Double.isNaN(r.getSpeedup()) ? "" : String.format(Locale.ROOT, "%.3f", r.getSpeedup());
                writer.write(String.format(Locale.ROOT, "%s,%d,%d,%d,%.8f,%.8f,%.3f,%s%n", r.getMethod(), r.getTotalPoints(), r.getNumTasks(), r.getNumThreads(), r.getEstimatedPi(), r.getAbsoluteError(), r.getRuntime(), speedup));
            }
        }
    }
}