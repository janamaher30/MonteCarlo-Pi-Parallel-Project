package montecarlo;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class ChartWriter {
    private static final int WIDTH = 900, HEIGHT = 550;
    private static final int LEFT = 90, RIGHT = 30, TOP = 50, BOTTOM = 70;
    private static final int PLOT_W = WIDTH - LEFT - RIGHT;
    private static final int PLOT_H = HEIGHT - TOP - BOTTOM;

    public static void drawConvergence(
            List<ConvergenceExperiment.Sample> samples,
            Path file) throws IOException {
        if (samples == null || samples.isEmpty()) {
            throw new IllegalArgumentException("Samples cannot be null or empty");
        }
        if (file == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }
        double minLog = Double.MAX_VALUE;
        double maxLog = -Double.MAX_VALUE;
        double maxError = 0;
        for (ConvergenceExperiment.Sample s : samples) {
            if (s.getN() <= 0) {
                throw new IllegalArgumentException("N must be positive");
            }
            double log = Math.log10(s.getN());
            minLog = Math.min(minLog, log);
            maxLog = Math.max(maxLog, log);
            maxError = Math.max(maxError, s.getAbsoluteError());
        }
        double xMin = minLog - 0.2;
        double xMax = maxLog + 0.2;
        double margin = Math.max(maxError * 1.15, 0.0001);
        double yMin = Math.PI - margin;
        double yMax = Math.PI + margin;
        BufferedImage image = new BufferedImage(
                WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB
        );
        Graphics2D g = image.createGraphics();

        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(Color.BLACK);
            g.drawRect(LEFT, TOP, PLOT_W, PLOT_H);
            g.drawString("Estimated pi versus N (each dot is one run)", LEFT, 30);
            g.drawString("N (log scale)", LEFT + PLOT_W / 2 - 35, HEIGHT - 20);
            g.drawString("estimated pi", 10, 30);
            for (int k = (int) Math.ceil(minLog);
                    k <= (int) Math.floor(maxLog); k++) {
                int x = toX(k, xMin, xMax);
                g.setColor(Color.LIGHT_GRAY);
                g.drawLine(x, TOP, x, TOP + PLOT_H);
                g.setColor(Color.BLACK);
                g.drawString(
                        String.format(Locale.ROOT, "%,d",
                                Math.round(Math.pow(10, k))),
                        x - 25, TOP + PLOT_H + 20
                );
            }
            for (int i = 0; i <= 4; i++) {
                double value = yMin + i * (yMax - yMin) / 4;
                int y = toY(value, yMin, yMax);
                g.setColor(Color.LIGHT_GRAY);
                g.drawLine(LEFT, y, LEFT + PLOT_W, y);
                g.setColor(Color.BLACK);
                g.drawString(
                        String.format(Locale.ROOT, "%.4f", value),
                        20, y + 4
                );
            }
            int yPi = toY(Math.PI, yMin, yMax);
            g.setColor(Color.BLUE);
            g.drawLine(LEFT, yPi, LEFT + PLOT_W, yPi);
            g.drawString("Math.PI", LEFT + PLOT_W - 60, yPi + 18);
            g.setColor(Color.RED);
            for (ConvergenceExperiment.Sample s : samples) {
                int x = toX(Math.log10(s.getN()), xMin, xMax);
                int y = toY(s.getEstimate(), yMin, yMax);
                g.fillOval(x - 3, y - 3, 7, 7);
            }
        } finally {
            g.dispose();
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!ImageIO.write(image, "png", file.toFile())) {
            throw new IOException("Could not write PNG image");
        }
    }
    private static int toX(double value, double min, double max) {
        return (int) (
                LEFT + (value - min) / (max - min) * PLOT_W
        );
    }
    private static int toY(double value, double min, double max) {
        return (int) (
                TOP + (max - value) / (max - min) * PLOT_H
        );
    }
}
