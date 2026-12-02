package montecarlo;

public class SanityCheck {

    public static void main(String[] args) {
        SimulationConfig config = new SimulationConfig(17, 5, 2);
        long sum = 0;
        for (int i = 0; i < 5; i++) {
            sum += config.pointsForTask(i);
        }
        check(sum == 17 && config.pointsForTask(0) == 4 && config.pointsForTask(4) == 3, "work split");

        boolean rejected = false;
        try {
            new SimulationConfig(5, 10, 2);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        check(rejected, "invalid configuration rejected");

        double sequential = new SequentialPiEstimator().estimatePi(new SimulationConfig(10_000_000L, 1, 1));
        double parallel = new ParallelPiEstimator().estimatePi(new SimulationConfig(10_000_000L, 16, 4));
        check(Math.abs(sequential - Math.PI) < 0.01, "sequential close to pi: " + sequential);
        check(Math.abs(parallel - Math.PI) < 0.01, "parallel close to pi: " + parallel);
    }

    private static void check(boolean ok, String name) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
}