package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.notification.NotificationLevel;
import ma.project.dentalTech.repository.modules.agenda.api.RdvRepository;
import ma.project.dentalTech.repository.modules.cabinet.api.RevenuesRepository;
import ma.project.dentalTech.repository.modules.patient.api.PatientRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NotificationsPanel extends JPanel {

    private final JPanel listContainer;
    private final UserPrincipal principal;
    private final List<NotificationData> currentNotifications = new ArrayList<>();

    public NotificationsPanel(UserPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());
        setOpaque(false);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(30, 40, 20, 40));

        JLabel title = new JLabel("Centre de notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JButton btnMarkAllRead = new JButton("Tout marquer comme lu");
        btnMarkAllRead.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnMarkAllRead.setBackground(new Color(20, 30, 50, 200));
        btnMarkAllRead.setForeground(Color.WHITE);
        btnMarkAllRead.setFocusPainted(false);
        btnMarkAllRead.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMarkAllRead.addActionListener(e -> clearAll());

        header.add(title, BorderLayout.WEST);
        header.add(btnMarkAllRead, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // List
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setOpaque(false);
        listContainer.setBorder(new EmptyBorder(10, 40, 40, 40));

        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Auto Refresh when panel is shown
        addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                loadNotifications();
            }

            @Override
            public void ancestorRemoved(AncestorEvent event) {
            }

            @Override
            public void ancestorMoved(AncestorEvent event) {
            }
        });

        // Initial Load
        loadNotifications();
    }

    private void clearAll() {
        currentNotifications.clear();
        refreshList();
        JOptionPane.showMessageDialog(this, "Toutes les notifications ont été marquées comme lues.", "Succès",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadNotifications() {
        listContainer.removeAll();
        listContainer.add(new JLabel("Chargement..."));
        listContainer.revalidate();
        listContainer.repaint();

        SwingWorker<List<NotificationData>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<NotificationData> doInBackground() {
                List<NotificationData> data = new ArrayList<>();
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    RdvRepository rdvRepo = context.rdvRepository();
                    PatientRepository patientRepo = context.patientRepository();
                    RevenuesRepository revRepo = context.revenuesRepository();

                    LocalDate today = LocalDate.now();
                    LocalDateTime now = LocalDateTime.now();

                    // Determine Role
                    boolean isMedecin = principal.roles()
                            .contains(ma.project.dentalTech.entities.enums.RoleType.MEDECIN);
                    boolean isAdmin = principal.roles().contains(ma.project.dentalTech.entities.enums.RoleType.ADMIN);

                    if (rdvRepo != null && patientRepo != null) {
                        List<RDV> todaysRdvs = rdvRepo.findTodayRdv(principal.cabinetId());

                        for (RDV rdv : todaysRdvs) {
                            if (rdv.getDateHeure() == null)
                                continue;
                            if (rdv.getDateHeure().isBefore(now.minusHours(1)))
                                continue; // Skip old

                            // FILTER: If Medecin, only show their own appointments
                            if (isMedecin && !java.util.Objects.equals(rdv.getMedecinId(), principal.id())) {
                                continue;
                            }

                            Patient p = patientRepo.findById(rdv.getPatientId());
                            String pName = (p != null) ? p.getNom() + " " + p.getPrenom() : "Patient Inconnu";

                            String msg = "Consultation avec " + pName;
                            NotificationLevel level = NotificationLevel.INFO;

                            // Urgent if within next 2 hours
                            if (rdv.getDateHeure().isAfter(now) && rdv.getDateHeure().isBefore(now.plusHours(2))) {
                                level = NotificationLevel.URGENT;
                                msg += " (Imminent)";
                            }
                            data.add(new NotificationData("Rappel Rendez-vous", msg, level, rdv.getDateHeure()));
                        }
                    }

                    // 2. New Patients Today (Everyone sees this)
                    if (patientRepo != null) {
                        List<Patient> allPatients = patientRepo.findAllByCabinetId(principal.cabinetId());
                        for (Patient p : allPatients) {
                            if (p.getDateCreation() != null && p.getDateCreation().toLocalDate().isEqual(today)) {
                                data.add(new NotificationData("Nouveau Patient",
                                        "Dossier créé: " + p.getNom() + " " + p.getPrenom(),
                                        NotificationLevel.INFO, p.getDateCreation()));
                            }
                        }
                    }

                    // 3. New Revenues Today (HIDE FOR DOCTORS)
                    if (revRepo != null && !isMedecin) {
                        List<Revenues> allRevenues = revRepo.findAllByCabinetId(principal.cabinetId());
                        for (Revenues r : allRevenues) {
                            if (r.getDate() != null && r.getDate().toLocalDate().isEqual(today)) {
                                data.add(new NotificationData("Nouveau Revenu",
                                        String.format("Ajouté: %.2f MAD - %s", r.getMontant(), r.getTitre()),
                                        NotificationLevel.WARNING, r.getDate()));
                            }
                        }
                    }

                    // System Welcome
                    if (principal != null) {
                        String roleName = isMedecin ? "Dr." : (isAdmin ? "Admin" : "Sec.");
                        data.add(new NotificationData("Système", "Bienvenue, " + roleName + " " + principal.nom(),
                                NotificationLevel.INFO, now));
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Sort by time descending
                data.sort(Comparator.comparing(NotificationData::time).reversed());
                return data;
            }

            @Override
            protected void done() {
                try {
                    List<NotificationData> result = get();
                    currentNotifications.clear();
                    currentNotifications.addAll(result);
                    refreshList();
                } catch (Exception e) {
                    listContainer.removeAll();
                    listContainer.add(new JLabel("Erreur de chargement."));
                }
            }
        };
        worker.execute();
    }

    private void refreshList() {
        listContainer.removeAll();

        if (currentNotifications.isEmpty()) {
            JPanel emptyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            emptyPanel.setOpaque(false);
            JLabel lbl = new JLabel("Aucune nouvelle notification.");
            lbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            lbl.setForeground(new Color(180, 180, 200));
            emptyPanel.add(lbl);
            listContainer.add(emptyPanel);
        } else {
            for (NotificationData data : currentNotifications) {
                listContainer.add(new NotificationCard(data));
                listContainer.add(Box.createVerticalStrut(10)); // Gap
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    // --- Helpers ---

    private record NotificationData(String title, String message, NotificationLevel level, LocalDateTime time) {
    }

    private static class NotificationCard extends JPanel {
        public NotificationCard(NotificationData data) {
            setLayout(new BorderLayout(15, 0));
            setBackground(new Color(20, 30, 50, 180));
            setBorder(new EmptyBorder(15, 20, 15, 20));
            setMaximumSize(new Dimension(800, 80));

            // Icon / Stripe based on level
            Color levelColor = switch (data.level) {
                case URGENT -> new Color(231, 76, 60);
                case WARNING -> new Color(243, 156, 18);
                default -> new Color(52, 152, 219);
            };

            // Left stripe
            JPanel stripe = new JPanel();
            stripe.setPreferredSize(new Dimension(4, 50));
            stripe.setBackground(levelColor);
            add(stripe, BorderLayout.WEST);

            // Text Content
            JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
            textPanel.setOpaque(false);

            JLabel lblTitle = new JLabel(data.title.toUpperCase());
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblTitle.setForeground(levelColor);

            JLabel lblMsg = new JLabel(data.message);
            lblMsg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lblMsg.setForeground(new Color(220, 220, 220));

            textPanel.add(lblTitle);
            textPanel.add(lblMsg);

            add(textPanel, BorderLayout.CENTER);

            // Time
            JLabel lblTime = new JLabel(formatTime(data.time));
            lblTime.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            lblTime.setForeground(new Color(150, 150, 150));
            add(lblTime, BorderLayout.EAST);
        }

        private String formatTime(LocalDateTime t) {
            if (t.toLocalDate().isEqual(LocalDate.now())) {
                return t.format(DateTimeFormatter.ofPattern("HH:mm"));
            }
            return t.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        }

        @Override
        protected void paintComponent(Graphics g) {
            // Rounded bg
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        }
    }
}
