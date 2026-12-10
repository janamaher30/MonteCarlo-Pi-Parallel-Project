package montecarlo;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Random;
public class ScatterPlot {
    private static final int SIZE = 820;
    private static final int MARGIN = 100;
    private static final int PLOT = SIZE - 2 * MARGIN;
    private static final int DOT = 4;
    private static final Color INSIDE_COLOR = new Color(31, 119, 180);
    private static final Color OUTSIDE_COLOR = new Color(214, 39, 40);

    public static void drawPointScatter(int points, long seed, Path file) throws IOException {
        if (points <= 0) {
            throw new IllegalArgumentException("points must be positive");
        }
        if (file == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }
        Random random = new Random(seed);
        double[] xs = new double[points];
        double[] ys = new double[points];
        boolean[] inside = new boolean[points];
        int insideCount = 0;
        for (int i = 0; i < points; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            xs[i] = x;
            ys[i] = y;
            inside[i] = x * x + y * y <= 1.0;
            if (inside[i]) {
                insideCount++;
            }
        }
        double estimate = 4.0 * insideCount / points;
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, SIZE, SIZE);
            g.setColor(Color.BLACK);
            g.drawRect(MARGIN, MARGIN, PLOT, PLOT);
            for (int i = 0; i < points; i++) {
                int px = MARGIN + (int) Math.round(xs[i] * PLOT);
                int py = MARGIN + PLOT - (int) Math.round(ys[i] * PLOT);
                g.setColor(inside[i] ? INSIDE_COLOR : OUTSIDE_COLOR);
                g.fillOval(px - DOT / 2, py - DOT / 2, DOT, DOT);
            }
            g.setColor(Color.BLACK);
            g.drawArc(MARGIN - PLOT, MARGIN, 2 * PLOT, 2 * PLOT, 0, 90);
            g.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g.drawString("0", MARGIN - 5, MARGIN + PLOT + 20);
            g.drawString("1", MARGIN + PLOT - 5, MARGIN + PLOT + 20);
            g.drawString("1", MARGIN - 20, MARGIN + 5);
            g.drawString("x", MARGIN + PLOT / 2, MARGIN + PLOT + 25);
            g.drawString("y", MARGIN - 35, MARGIN + PLOT / 2);
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.drawString(String.format(Locale.ROOT,
                    "Monte Carlo points: %d samples, estimate of pi = %.4f",
                    points, estimate), MARGIN - 20, 40);
            g.setFont(new Font("SansSerif", Font.PLAIN, 15));
            g.drawString(String.format(Locale.ROOT,
                    "blue: inside the quarter circle (%d points)   red: outside (%d points)",
                    insideCount, points - insideCount), MARGIN - 20, 65);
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

    public static void main(String[] args) throws IOException {
        Path file = Paths.get("results", "points_scatter.png");
        drawPointScatter(5000, 42L, file);
        System.out.println("Saved " + file);
    }
}
