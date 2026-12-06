package ma.project.dentalTech.mvc.ui.pages.dashboardPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.service.statisticsModule.api.StatisticsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class SecretaryDashboardPanel extends JPanel {

    private final StatCard cardRdv;
    private final StatCard cardPatients;
    private final StatCard cardInvoices; // Managed Invoices
    private Image backgroundImage;
    private final UserPrincipal principal;

    public SecretaryDashboardPanel(UserPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());
        setOpaque(false);
        // Background handled by parent

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(25, 30, 15, 30));

        JLabel title = new JLabel("Espace Secrétaire");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Gestion de l'accueil et des rendez-vous - " + principal.nom());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(180, 180, 200));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        header.add(titleBlock, BorderLayout.WEST);

        // --- Stats Row (Circular) ---
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(10, 30, 20, 30));

        cardRdv = new StatCard("RDV Aujourd'hui", new Color(231, 76, 60)); // Red for urgency
        cardPatients = new StatCard("Nouveaux Patients", new Color(46, 204, 113)); // Green for growth
        cardInvoices = new StatCard("Factures En Attente", new Color(243, 156, 18)); // Orange for warning

        statsPanel.add(cardRdv);
        statsPanel.add(cardPatients);
        statsPanel.add(cardInvoices);

        // --- Bottom Section ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(0, 30, 30, 30));

        TimelinePanel timelinePanel = new TimelinePanel();
        bottomPanel.add(timelinePanel, BorderLayout.CENTER);

        // --- Main Layout ---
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
        // Background handled by parent
    }

    private void loadStatistics() {
        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                try {
                    StatisticsService service = ApplicationContext.getInstance().statisticsService();
                    if (service == null)
                        return new Object[] { 0, 0 };

                    int rdv = service.getTodayRdvCount(principal.cabinetId());
                    int patients = service.getPointsTotal(principal.cabinetId()); // Total for now

                    // Mock invoice count as we don't have that specific endpoint yet
                    int unpaidInvoices = 5;

                    return new Object[] { rdv, patients, unpaidInvoices };
                } catch (Exception e) {
                    return new Object[] { 0, 0, 0 };
                }
            }

            @Override
            protected void done() {
                try {
                    Object[] results = get();
                    int r = (Integer) results[0];
                    int p = (Integer) results[1];
                    int inv = (Integer) results[2];

                    cardRdv.setValue(r, 20, String.valueOf(r));
                    cardPatients.setValue(p, 200, String.valueOf(p));
                    cardInvoices.setValue(inv, 10, String.valueOf(inv));

                } catch (InterruptedException | ExecutionException e) {
                    // ignore
                }
            }
        };
        worker.execute();
    }

    // ==============================================================================================
    // INNER CLASSES (Reused for consistency)
    // ==============================================================================================

    private static class StatCard extends JPanel {
        private final JLabel valueLabel;
        private final CircularProgressBar progressBar;

        public StatCard(String title, Color themeColor) {
            setLayout(new BorderLayout());
            setOpaque(false);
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
            // Glass Dark
            g2.setColor(new Color(20, 30, 50, 180));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            // Border
            g2.setColor(new Color(255, 255, 255, 20));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            super.paintComponent(g);
        }
    }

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
            int size = Math.min(getWidth(), getHeight()) - 20;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(60, 60, 80)); // Dark Track
            g2.drawArc(x, y, size, size, 0, 360);
            g2.setColor(color);
            if (max <= 0)
                max = 1;
            double percentage = (double) progress / max;
            if (percentage > 1.0)
                percentage = 1.0;
            int angle = (int) (percentage * 360);
            g2.drawArc(x, y, size, size, 90, -angle);
        }
    }

    // Decorative Timeline
    private static class TimelinePanel extends JPanel {
        public TimelinePanel() {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(20, 20, 20, 20));
            JLabel lbl = new JLabel("Aperçu de la semaine (Activités)");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setForeground(new Color(200, 200, 200));
            add(lbl, BorderLayout.NORTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Glass Dark
            g2.setColor(new Color(20, 30, 50, 180));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            // Draw simple bars
            int w = getWidth();
            int h = getHeight();
            int pad = 40;
            int barWidth = 30;
            int gap = (w - 2 * pad) / 7;

            g2.setColor(new Color(52, 152, 219));
            for (int i = 0; i < 7; i++) {
                int barH = (int) (Math.random() * (h - 2 * pad));
                g2.fillRoundRect(pad + i * gap, h - pad - barH, barWidth, barH, 10, 10);
            }
            g2.dispose();
        }
    }
}
