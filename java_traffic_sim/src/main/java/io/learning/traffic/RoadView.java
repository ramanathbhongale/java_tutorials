package io.learning.traffic;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Draws the junction from above: two roads, three lanes per direction, lane
 * arrows, zebra crossings, signal lamps, queued cars, moving traffic and
 * walkers. Headless: one PNG per simulation tick, no window.
 */
public final class RoadView {

    private static final int W = 1920;
    private static final int H = 1080;

    private static final int CX = W / 2;
    private static final int CY = H / 2;
    private static final int LANE_W = 42;
    private static final int HALF = 3 * LANE_W;        // 126
    private static final int EDGE_NS = CX - HALF;      // 834
    private static final int EDGE_NS_END = CX + HALF;  // 1086
    private static final int EDGE_EW = CY - HALF;      // 414
    private static final int EDGE_EW_END = CY + HALF;  // 666

    private static final Color GROUND = new Color(13, 21, 31);
    private static final Color VERGE = new Color(18, 30, 43);
    private static final Color PAVEMENT = new Color(42, 54, 70);
    private static final Color ASPHALT = new Color(30, 39, 51);
    private static final Color LINE = new Color(203, 213, 225);
    private static final Color YELLOW = new Color(234, 179, 8);
    private static final Color MUTED = new Color(148, 163, 184);
    private static final Color AMBER = new Color(245, 158, 11);
    private static final Color GREEN = new Color(52, 211, 153);
    private static final Color RED = new Color(239, 68, 68);
    private static final Color PANEL = new Color(9, 14, 26, 210);

    private static final Font BRAND = new Font("Segoe UI", Font.BOLD, 30);
    private static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 21);
    private static final Font PHASE = new Font("Segoe UI", Font.BOLD, 30);
    private static final Font MONO = new Font("Consolas", Font.PLAIN, 20);

    private static final Color[] CARS = {
            new Color(214, 226, 240), new Color(148, 168, 192),
            new Color(120, 160, 200), new Color(200, 176, 130),
            new Color(150, 190, 160), new Color(180, 150, 170),
    };

    private static final double SPEED = 300;       // pixels per second
    private static final double WALK_SPEED = 55;
    private static final double CAR_LEN = 32;
    private static final double CAR_WID = 16;
    private static final int SETBACK = 46;      // stop line sits before the crossing
    private static final double GAP_BEHIND_LINE = CAR_LEN / 2 + 24;

    /** Stop-line point for each movement: the head of its queue. */
    private static final Map<Movement, double[]> LANE = buildLanes();
    private static final Map<Movement, double[][]> PATHS = buildPaths();

    public void save(Simulator simulator, Path file) throws IOException {
        BufferedImage image = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE);
            paint(g, simulator);
        } finally {
            g.dispose();
        }
        ImageIO.write(image, "png", file.toFile());
    }

    private void paint(Graphics2D g, Simulator sim) {
        g.setColor(GROUND);
        g.fillRect(0, 0, W, H);

        g.setColor(VERGE);
        g.fillRect(EDGE_NS - LANE_W, 0, 2 * HALF + 2 * LANE_W, H);
        g.fillRect(0, EDGE_EW - LANE_W, W, 2 * HALF + 2 * LANE_W);
        g.setColor(PAVEMENT);
        g.fillRect(EDGE_NS - 26, 0, 2 * HALF + 52, H);
        g.fillRect(0, EDGE_EW - 26, W, 2 * HALF + 52);
        g.setColor(ASPHALT);
        g.fillRect(EDGE_NS, 0, 2 * HALF, H);
        g.fillRect(0, EDGE_EW, W, 2 * HALF);

        markings(g);
        for (Movement movement : Movement.values()) {
            arrow(g, movement);
        }
        lamps(g, sim);
        queues(g, sim);
        moving(g, sim);
        walkers(g, sim);
        hud(g, sim);
    }

    private void markings(Graphics2D g) {
        g.setColor(YELLOW);
        g.setStroke(new BasicStroke(3));
        for (int d : new int[]{-3, 3}) {
            g.drawLine(CX + d, 0, CX + d, EDGE_EW - 26);
            g.drawLine(CX + d, EDGE_EW_END + 26, CX + d, H);
            g.drawLine(0, CY + d, EDGE_NS - 26, CY + d);
            g.drawLine(EDGE_NS_END + 26, CY + d, W, CY + d);
        }

        g.setColor(LINE);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10, new float[]{26, 22}, 0));
        for (int d : new int[]{-LANE_W, LANE_W}) {
            g.drawLine(CX + d, 0, CX + d, EDGE_EW - 26);
            g.drawLine(CX + d, EDGE_EW_END + 26, CX + d, H);
            g.drawLine(0, CY + d, EDGE_NS - 26, CY + d);
            g.drawLine(EDGE_NS_END + 26, CY + d, W, CY + d);
        }

        g.setStroke(new BasicStroke(7));
        g.setColor(new Color(226, 232, 240, 225));
        g.drawLine(EDGE_NS, EDGE_EW - SETBACK, CX, EDGE_EW - SETBACK);
        g.drawLine(CX, EDGE_EW_END + SETBACK, EDGE_NS_END, EDGE_EW_END + SETBACK);
        g.drawLine(EDGE_NS - SETBACK, EDGE_EW, EDGE_NS - SETBACK, CY);
        g.drawLine(EDGE_NS_END + SETBACK, CY, EDGE_NS_END + SETBACK, EDGE_EW_END);

        zebra(g, CX, EDGE_EW - 20, false);
        zebra(g, CX, EDGE_EW_END + 20, false);
        zebra(g, EDGE_NS - 20, CY, true);
        zebra(g, EDGE_NS_END + 20, CY, true);
    }

    /** Ten bars centred on the crossing line: over the vertical or the horizontal road. */
    private void zebra(Graphics2D g, int cx, int cy, boolean overHorizontal) {
        int bars = 10;
        int step = 24;
        int span = (bars - 1) * step + 13;
        int start = (overHorizontal ? cy : cx) - span / 2;
        g.setColor(new Color(203, 213, 225, 150));
        for (int i = 0; i < bars; i++) {
            if (overHorizontal) {
                g.fillRect(cx - 15, start + i * step, 30, 13);
            } else {
                g.fillRect(start + i * step, cy - 15, 13, 30);
            }
        }
    }

    private void arrow(Graphics2D g, Movement movement) {
        double[] lane = LANE.get(movement);
        double[] dir = direction(movement);
        double bx = lane[0] - dir[0] * 118;
        double by = lane[1] - dir[1] * 118;

        AffineTransform old = g.getTransform();
        g.translate(bx, by);
        g.rotate(Math.atan2(dir[1], dir[0]));
        g.setColor(new Color(203, 213, 225, 175));
        if (movement.turn() == Movement.Turn.THROUGH) {
            g.fill(new Rectangle2D.Double(-22, -4, 30, 8));
            Path2D head = new Path2D.Double();
            head.moveTo(8, -11);
            head.lineTo(27, 0);
            head.lineTo(8, 11);
            head.closePath();
            g.fill(head);
        } else {
            int side = movement.turn() == Movement.Turn.LEFT ? -1 : 1;
            g.fill(new Rectangle2D.Double(-22, -4, 32, 8));
            g.fill(new Rectangle2D.Double(2, side < 0 ? -20 : 0, 8, 20));
            Path2D head = new Path2D.Double();
            head.moveTo(0, side * 20);
            head.lineTo(12, side * 20);
            head.lineTo(6, side * 34);
            head.closePath();
            g.fill(head);
        }
        g.setTransform(old);
    }

    private void lamps(Graphics2D g, Simulator sim) {
        for (Movement movement : Movement.values()) {
            double[] lane = LANE.get(movement);
            boolean green = sim.isGreen(movement);
            g.setColor(new Color(0, 0, 0, 120));
            g.fill(new Ellipse2D.Double(lane[0] - 9, lane[1] - 9, 18, 18));
            g.setColor(green ? GREEN : RED);
            g.fill(new Ellipse2D.Double(lane[0] - 7, lane[1] - 7, 14, 14));
        }
    }

    private void queues(Graphics2D g, Simulator sim) {
        for (Movement movement : Movement.values()) {
            int count = Math.min(sim.waiting(movement), 9);
            if (count == 0) {
                continue;
            }
            double[] lane = LANE.get(movement);
            double[] dir = direction(movement);
            for (int i = 0; i < count; i++) {
                double back = GAP_BEHIND_LINE + i * (CAR_LEN + 10);
                car(g, lane[0] - dir[0] * back, lane[1] - dir[1] * back, dir,
                        color(i * 7 + movement.ordinal()));
            }
        }
    }

    private void moving(Graphics2D g, Simulator sim) {
        for (Simulator.OnRoad vehicle : sim.onRoad()) {
            double[] at = along(PATHS.get(vehicle.movement()),
                    SPEED * (sim.now() - vehicle.releasedAt()));
            if (at == null) {
                continue;
            }
            double[] dir = {Math.cos(at[2]), Math.sin(at[2])};
            car(g, at[0], at[1], dir, color(vehicle.movement().ordinal() * 3
                    + (int) Math.round(vehicle.releasedAt() * 10)));
        }
    }

    private void car(Graphics2D g, double x, double y, double[] dir, Color colour) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(Math.atan2(dir[1], dir[0]));
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new RoundRectangle2D.Double(-CAR_LEN / 2 + 2, -CAR_WID / 2 + 2,
                CAR_LEN, CAR_WID, 7, 7));
        g.setColor(colour);
        g.fill(new RoundRectangle2D.Double(-CAR_LEN / 2, -CAR_WID / 2,
                CAR_LEN, CAR_WID, 7, 7));
        g.setColor(new Color(15, 23, 42, 150));
        g.fill(new RoundRectangle2D.Double(3, -CAR_WID / 2 + 3,
                CAR_LEN / 2 - 4, CAR_WID - 6, 4, 4));
        g.setTransform(old);
    }

    private void walkers(Graphics2D g, Simulator sim) {
        for (Simulator.Walker walker : sim.walkers()) {
            double[] p = crossing(walker.crossing(), walker.forward(),
                    WALK_SPEED * (sim.now() - walker.releasedAt()));
            if (p == null) {
                continue;
            }
            g.setColor(new Color(0, 0, 0, 110));
            g.fill(new Ellipse2D.Double(p[0] - 8, p[1] - 5, 16, 15));
            g.setColor(new Color(241, 245, 249));
            g.fill(new Ellipse2D.Double(p[0] - 6, p[1] - 8, 12, 12));
            g.setColor(new Color(59, 130, 246));
            g.fill(new Ellipse2D.Double(p[0] - 3, p[1] - 5, 6, 6));
        }
    }

    private double[] crossing(int index, boolean forward, double t) {
        double span = 2 * HALF;
        double k = t / span;
        if (k > 1) {
            return null;
        }
        double f = forward ? k : 1 - k;
        return switch (index) {
            case 0 -> new double[]{EDGE_NS + span * f, EDGE_EW - 20};
            case 1 -> new double[]{EDGE_NS_END + 20, EDGE_EW + span * f};
            case 2 -> new double[]{EDGE_NS_END - span * f, EDGE_EW_END + 20};
            default -> new double[]{EDGE_NS - 20, EDGE_EW_END - span * f};
        };
    }

    private void hud(Graphics2D g, Simulator sim) {
        panel(g, 40, 34, 500, 92);
        g.setFont(BRAND);
        g.setColor(AMBER);
        g.drawString("Learning Java with Ram", 62, 76);
        g.setFont(SMALL);
        g.setColor(MUTED);
        g.drawString("four-way junction · policy " + sim.policyName()
                + " · 12 movements", 62, 106);

        String phase = sim.inGap() ? "all red gap" : sim.phase().id();
        int pw = 340;
        panel(g, W - 40 - pw, 34, pw, 92);
        g.setFont(PHASE);
        g.setColor(sim.inGap() ? AMBER : GREEN);
        g.drawString(phase, W - 62 - pw + 22, 74);
        g.setFont(MONO);
        g.setColor(MUTED);
        g.drawString(String.format(Locale.ROOT, "%.1f s left", sim.phaseRemaining()),
                W - 62 - pw + 22, 104);

        Metrics m = sim.metrics();
        panel(g, 40, H - 78, 720, 44);
        g.setFont(MONO);
        g.setColor(MUTED);
        g.drawString(String.format(Locale.ROOT,
                "served %d · avg %4.1f s · p95 %5.1f s · queue %d",
                m.vehiclesServed(), m.averageVehicleWait(), m.p95VehicleWait(),
                sim.totalWaiting()), 62, H - 49);

        panel(g, W - 280, H - 78, 240, 44);
        g.setColor(MUTED);
        g.drawString(String.format(Locale.ROOT, "t = %6.1f s", sim.now()),
                W - 258, H - 49);
    }

    private static void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(PANEL);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
    }

    private static Color color(int n) {
        return CARS[Math.floorMod(n, CARS.length)];
    }

    private static double[] direction(Movement movement) {
        return switch (movement.approach()) {
            case 'N' -> new double[]{0, 1};
            case 'S' -> new double[]{0, -1};
            case 'E' -> new double[]{-1, 0};
            default -> new double[]{1, 0};
        };
    }

    /** Position and heading at arc length s, or null when the path is used up. */
    private static double[] along(double[][] path, double s) {
        double left = s;
        for (int i = 0; i < path.length - 1; i++) {
            double dx = path[i + 1][0] - path[i][0];
            double dy = path[i + 1][1] - path[i][1];
            double len = Math.hypot(dx, dy);
            if (left <= len) {
                double k = left / len;
                return new double[]{path[i][0] + dx * k, path[i][1] + dy * k,
                        Math.atan2(dy, dx)};
            }
            left -= len;
        }
        return null;
    }

    private static Map<Movement, double[]> buildLanes() {
        Map<Movement, double[]> lanes = new EnumMap<>(Movement.class);
        lanes.put(Movement.N_THROUGH, new double[]{897, EDGE_EW - SETBACK});
        lanes.put(Movement.N_LEFT, new double[]{939, EDGE_EW - SETBACK});
        lanes.put(Movement.N_RIGHT, new double[]{855, EDGE_EW - SETBACK});
        lanes.put(Movement.S_THROUGH, new double[]{1023, EDGE_EW_END + SETBACK});
        lanes.put(Movement.S_LEFT, new double[]{981, EDGE_EW_END + SETBACK});
        lanes.put(Movement.S_RIGHT, new double[]{1065, EDGE_EW_END + SETBACK});
        lanes.put(Movement.E_THROUGH, new double[]{EDGE_NS_END + SETBACK, 477});
        lanes.put(Movement.E_LEFT, new double[]{EDGE_NS_END + SETBACK, 519});
        lanes.put(Movement.E_RIGHT, new double[]{EDGE_NS_END + SETBACK, 435});
        lanes.put(Movement.W_THROUGH, new double[]{EDGE_NS - SETBACK, 603});
        lanes.put(Movement.W_LEFT, new double[]{EDGE_NS - SETBACK, 561});
        lanes.put(Movement.W_RIGHT, new double[]{EDGE_NS - SETBACK, 645});
        return lanes;
    }

    /** Each path starts at the head of the queue, so a released car never jumps. */
    private static Map<Movement, double[][]> buildPaths() {
        Map<Movement, double[][]> p = new EnumMap<>(Movement.class);
        p.put(Movement.N_THROUGH, new double[][]{{897, 328}, {897, 1120}});
        p.put(Movement.N_LEFT, new double[][]{{939, 328}, {939, 560}, {1000, 603}, {1960, 603}});
        p.put(Movement.N_RIGHT, new double[][]{{855, 328}, {828, 432}, {760, 435}, {-40, 435}});
        p.put(Movement.S_THROUGH, new double[][]{{1023, 752}, {1023, -40}});
        p.put(Movement.S_LEFT, new double[][]{{981, 752}, {981, 560}, {920, 477}, {-40, 477}});
        p.put(Movement.S_RIGHT, new double[][]{{1065, 752}, {1065, 645}, {1130, 645}, {1960, 645}});
        p.put(Movement.E_THROUGH, new double[][]{{1172, 477}, {-40, 477}});
        p.put(Movement.E_LEFT, new double[][]{{1172, 519}, {1000, 519}, {939, 560}, {939, 1120}});
        p.put(Movement.E_RIGHT, new double[][]{{1172, 435}, {1023, 435}, {1023, 395}, {1023, -40}});
        p.put(Movement.W_THROUGH, new double[][]{{748, 603}, {1960, 603}});
        p.put(Movement.W_LEFT, new double[][]{{748, 561}, {920, 561}, {981, 500}, {981, -40}});
        p.put(Movement.W_RIGHT, new double[][]{{748, 645}, {900, 645}, {897, 700}, {897, 1120}});
        return p;
    }
}
