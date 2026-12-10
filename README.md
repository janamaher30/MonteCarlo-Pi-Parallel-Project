# Monte Carlo Estimation of Pi - Parallel Processing Project

Estimates pi with a Monte Carlo simulation, once sequentially and once in parallel using ExecutorService, Callable and Future, then benchmarks the two and reports runtime, speedup and absolute error.

## Project Structure

```text
MonteCarloPiProject/
  src/montecarlo/
    SimulationConfig.java        parameters: totalPoints, numTasks, numThreads
    PiEstimator.java             interface: double estimatePi(SimulationConfig)
    SequentialPiEstimator.java   single-threaded estimator
    ParallelPiEstimator.java     fixed thread pool, submits Callable tasks
    ParallelTask.java            one Callable<Long> per share of the points
    ExperimentResult.java        one measured row of the benchmark
    PiExperimentRunner.java      runs the benchmark, prints the table
    ConvergenceExperiment.java   repeated runs for the convergence chart
    CsvExporter.java             writes results/results.csv
    ChartWriter.java             writes results/convergence.png
    ScatterPlot.java             writes results/points_scatter.png
    SanityCheck.java             correctness and validation checks
    Main.java                    entry point
  results/
    results.csv                  measured benchmark output
    convergence.png              estimate of pi against N
    points_scatter.png           the sampled points, inside and outside the quarter circle
  build.xml, nbproject/          NetBeans project files
```

## Requirements

JDK 17 or newer. No external libraries. The NetBeans project targets Java 17.

## Build and Run

In NetBeans: open the project folder and press Run (F6).

From the command line, inside `MonteCarloPiProject`:

**Windows Command Prompt:**

```cmd
if not exist build\classes mkdir build\classes
javac -d build\classes src\montecarlo\*.java
java -cp build\classes montecarlo.Main
```

**macOS or Linux:**

```bash
mkdir -p build/classes
javac -d build/classes src/montecarlo/*.java
java -cp build/classes montecarlo.Main
```

Main writes `results/results.csv`, `results/convergence.png` and `results/points_scatter.png` relative to the working directory, so run it from the project folder.

## Correctness Check

```cmd
java -cp build\classes montecarlo.SanityCheck
```

On macOS or Linux use `java -cp build/classes montecarlo.SanityCheck`.

It checks the work split, that an invalid configuration is rejected, and that both estimators land within 0.01 of Math.PI on 10,000,000 points.

## What the Benchmark Measures

- N = 100,000 / 1,000,000 / 10,000,000 points
- Thread pool sizes 1, 2, 4 and 8, with 4 tasks per thread
- 3 warm-up runs, then the average of 10 timed runs per configuration
- Speedup = sequential time / parallel time for the same N
- Absolute error = average of |estimate - Math.PI| across the 10 timed runs
- Convergence chart: 10 independent runs for each N, from 1,000 to 10,000,000 points
- Scatter plot: 5,000 sampled points, drawn in one colour inside the quarter circle and another outside, with the resulting estimate in the title

## Method Notes

- Each task uses `ThreadLocalRandom.current()`, so no two tasks share a generator and there is no contention on a single seed.
- `SimulationConfig.pointsForTask` splits N evenly across tasks and gives the remainder to the first tasks, so no point is counted twice or skipped.
- The parallel estimator aggregates the partial hit counts as `long`, so the sum cannot overflow, and divides once at the end.
- The scatter plot uses a fixed seed, so the picture is the same on every machine.
