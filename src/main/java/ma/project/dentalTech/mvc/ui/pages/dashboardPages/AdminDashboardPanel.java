package ma.project.dentalTech.mvc.ui.pages.dashboardPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.service.statisticsModule.api.StatisticsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;
import java.util.concurrent.ExecutionException;

public class AdminDashboardPanel extends JPanel {

    private final StatCard cardUsers;
    private final StatCard cardPatients;
    private final StatCard cardRdv;
    private final StatCard cardRevenue;
    private Image backgroundImage;
    private final UserPrincipal principal;

    public AdminDashboardPanel(UserPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());
        setOpaque(false);
        // Note: Global background is handled by DashboardUI

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(25, 30, 15, 30));

        JLabel title = new JLabel("Tableau de bord");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Vue globale et statistiques");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(180, 180, 200));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        header.add(titleBlock, BorderLayout.WEST);

        // --- Stats Row (Circular) ---
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(10, 30, 20, 30));

        cardUsers = new StatCard("Personnel", new Color(52, 152, 219));
        cardPatients = new StatCard("Patients", new Color(46, 204, 113));
        cardRdv = new StatCard("RDV du Jour", new Color(231, 76, 60));
        cardRevenue = new StatCard("Revenus (MAD)", new Color(155, 89, 182));

        statsPanel.add(cardUsers);
        statsPanel.add(cardPatients);
        statsPanel.add(cardRdv);
        statsPanel.add(cardRevenue);

        // --- Bottom Section (Graph/Chart Placeholder) ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(0, 30, 30, 30));

        SalesGraphPanel graphPanel = new SalesGraphPanel();
        bottomPanel.add(graphPanel, BorderLayout.CENTER);

        // --- Main Layout Assembly ---
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setOpaque(false);
        centerContainer.add(statsPanel, BorderLayout.NORTH);
        centerContainer.add(bottomPanel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);

        // Load Data
        loadStatistics();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Background is handled by parent frame
    }

    private void loadStatistics() {
        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                try {
                    StatisticsService service = ApplicationContext.getInstance().statisticsService();
                    if (service == null)
                        return new Object[] { 0, 0, 0, 0.0 };

                    int users = service.getUsersTotal(principal.cabinetId());
                    int patients = service.getPointsTotal(principal.cabinetId());
                    int rdv = service.getTodayRdvCount(principal.cabinetId());
                    double rev = service.getMonthlyRevenue(principal.cabinetId());

                    return new Object[] { users, patients, rdv, rev };
                } catch (Exception e) {
                    return new Object[] { 0, 0, 0, 0.0 };
                }
            }

            @Override
            protected void done() {
                try {
                    Object[] results = get();
                    // Update Cards
                    // For progress simulation, we use arbitrary max values or just animate the
                    // circle full
                    // Users (Target: 20?), Patients (Target: 100?), RDV (Target: 20?), Rev (Target
                    // 10000?)

                    int u = (Integer) results[0];
                    int p = (Integer) results[1];
                    int r = (Integer) results[2];
                    double rev = (Double) results[3];

                    cardUsers.setValue(u, 20, String.valueOf(u));
                    cardPatients.setValue(p, 100, String.valueOf(p));
                    cardRdv.setValue(r, 15, String.valueOf(r));
                    cardRevenue.setValue((int) rev, 5000, String.format("%.0f", rev));

                } catch (InterruptedException | ExecutionException e) {
                    // ignore
                }
            }
        };
        worker.execute();
    }

    // ==============================================================================================
    // INNER CLASSES FOR CUSTOM UI
    // ==============================================================================================

    /**
     * A card showing a Circular Progress Bar and a Value
     */
    private static class StatCard extends JPanel {
        private final JLabel valueLabel;
        private final CircularProgressBar progressBar;

        public StatCard(String title, Color themeColor) {
            setLayout(new BorderLayout());
            setOpaque(false); // Transparent to show parent glass background if needed, but we draw our own

            // Styles
            setBorder(new EmptyBorder(15, 15, 15, 15));

            JLabel titleLabel = new JLabel(title.toUpperCase());
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            titleLabel.setForeground(new Color(200, 200, 200));
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

            progressBar = new CircularProgressBar(themeColor);
            progressBar.setPreferredSize(new Dimension(100, 100));

            valueLabel = new JLabel("0");
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
            valueLabel.setForeground(Color.WHITE);
            valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

            // To center the value inside the circle, we can use a LayeredPane or just
            // Overlap layout.
            // Simplified: Draw text in the CircularProgressBar paintComponent OR put label
            // below.
            // Let's put label inside the circle for that "Perfect" look.
            progressBar.setLayout(new GridBagLayout());
            progressBar.add(valueLabel);

            add(titleLabel, BorderLayout.NORTH);
            add(progressBar, BorderLayout.CENTER);
        }

        public void setValue(int current, int max, String textDisplay) {
            progressBar.setProgress(current, max);
            valueLabel.setText(textDisplay);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Card Background (GLASS DARK)
            g2.setColor(new Color(20, 30, 50, 180));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            // Soft White/Cyan Border
            g2.setColor(new Color(255, 255, 255, 20));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

            super.paintComponent(g);
        }
    }

    /**
     * Circular Progress Bar Component
     */
    private static class CircularProgressBar extends JPanel {
        private int progress = 0;
        private int max = 100;
        private final Color color;

        public CircularProgressBar(Color color) {
            this.color = color;
            setOpaque(false);
        }

        public void setProgress(int val, int max) {
            this.progress = val;
            this.max = max;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int size = Math.min(getWidth(), getHeight()) - 20; // Padding
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Background Circle (Track)
            g2.setColor(new Color(60, 60, 80)); // Dark track
            g2.drawArc(x, y, size, size, 0, 360);

            // Foreground Circle (Progress)
            g2.setColor(color);
            // Calculate angle: (progress / max) * 360
            // Ensure max > 0
            if (max <= 0)
                max = 1;
            double percentage = (double) progress / max;
            if (percentage > 1.0)
                percentage = 1.0;
            int angle = (int) (percentage * 360);

            // Start from top (90 degrees)
            g2.drawArc(x, y, size, size, 90, -angle);
        }
    }

    /**
     * Decorative Graph Panel to fill bottom space
     */
    private static class SalesGraphPanel extends JPanel {
        public SalesGraphPanel() {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel lbl = new JLabel("Historique des Revenus (Simulation)");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setForeground(new Color(200, 200, 200));
            add(lbl, BorderLayout.NORTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Card Bg (GLASS DARK)
            g2.setColor(new Color(20, 30, 50, 180));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            // Draw a pseudo-curve
            int w = getWidth();
            int h = getHeight();
            int pad = 40;

            // Draw axis lines
            g2.setColor(new Color(100, 100, 120));
            g2.drawLine(pad, h - pad, w - pad, h - pad); // X
            g2.drawLine(pad, pad, pad, h - pad); // Y

            // Points
            int[] points = { 10, 25, 15, 40, 35, 30, 60, 55, 80, 70, 90, 85 };
            int numPoints = points.length;
            int stepX = (w - 2 * pad) / (numPoints - 1);

            Path2D path = new Path2D.Double();
            path.moveTo(pad, h - pad - (points[0] * (h - 2 * pad) / 100.0));

            for (int i = 0; i < numPoints; i++) {
                double px = pad + i * stepX;
                double py = h - pad - (points[i] * (h - 2 * pad) / 100.0);
                if (i == 0)
                    path.moveTo(px, py);
                else
                    path.lineTo(px, py);

                // Dot
                g2.setColor(new Color(52, 152, 219));
                g2.fillOval((int) px - 4, (int) py - 4, 8, 8);
            }

            // Stroke Line
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(52, 152, 219));
            g2.draw(path);

            // Fill area under curve
            path.lineTo(pad + (numPoints - 1) * stepX, h - pad);
            path.lineTo(pad, h - pad);
            path.closePath();

            GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219, 50), 0, h, new Color(52, 152, 219, 0));
            g2.setPaint(gp);
            g2.fill(path);

            g2.dispose();
        }
    }
}
