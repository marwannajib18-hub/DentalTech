package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.entities.cabinet.Charges;
import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.mvc.controllers.otherModules.api.CaisseController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.tables.CustomTable;
import ma.project.dentalTech.mvc.ui.palette.tables.models.GenericTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CaissePanel extends JPanel {

    private final CaisseController controller;
    private final UserPrincipal principal;

    private CardLayout cardLayout;
    private JPanel cards;

    // Toggle Buttons
    private JButton btnRev, btnDep;

    public CaissePanel(UserPrincipal principal, CaisseController controller) {
        this.principal = principal;
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // Header Switcher
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchPanel.setOpaque(false);

        btnRev = createToggle("Revenus (Entrées)", true);
        btnRev.addActionListener(e -> showTab("REV"));

        btnDep = createToggle("Dépenses (Sorties)", false);
        btnDep.addActionListener(e -> showTab("DEP"));

        switchPanel.add(btnRev);
        switchPanel.add(Box.createHorizontalStrut(10));
        switchPanel.add(btnDep);

        header.add(switchPanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Content
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setOpaque(false);

        cards.add(new RevenueTab(), "REV");
        cards.add(new ChargeTab(), "DEP");

        add(cards, BorderLayout.CENTER);

        showTab("REV");
    }

    private void showTab(String name) {
        cardLayout.show(cards, name);
        updateToggle(name.equals("REV"));
    }

    private JButton createToggle(String text, boolean active) {
        JButton b = new JButton(text);
        b.setFont(new Font("Optima", Font.BOLD, 16));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void updateToggle(boolean revActive) {
        if (revActive) {
            btnRev.setForeground(new Color(0, 230, 255));
            btnDep.setForeground(new Color(150, 150, 150));
        } else {
            btnRev.setForeground(new Color(150, 150, 150));
            btnDep.setForeground(new Color(0, 230, 255));
        }
    }

    // --- REVENUS ---

    private class RevenueTab extends JPanel {
        private GenericTableModel<Revenues> model;
        private CustomTable table;

        public RevenueTab() {
            setLayout(new BorderLayout(10, 10));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 0, 0, 0));

            // Header (Add Button)
            JPanel h = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            h.setOpaque(false);
            JButton addBtn = new CustomButton("+ Ajouter Revenu", new Color(46, 204, 113), Color.WHITE);
            addBtn.addActionListener(e -> addRevenue());
            h.add(addBtn);
            add(h, BorderLayout.NORTH);

            // Table
            String[] cols = { "ID", "Titre", "Montant (MAD)", "Date", "Actions" };
            model = new GenericTableModel<>(cols, (r, i) -> switch (i) {
                case 0 -> r.getId();
                case 1 -> r.getTitre();
                case 2 -> String.format("%.2f", r.getMontant());
                case 3 ->
                    r.getDate() != null ? r.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
                case 4 -> "ACTIONS";
                default -> "";
            });

            table = new CustomTable(model);
            table.getColumnModel().getColumn(4).setCellRenderer(new ActionsRenderer());
            table.getColumnModel().getColumn(4).setCellEditor(new RevenueActionsEditor());
            table.getColumnModel().getColumn(4).setPreferredWidth(120);

            JScrollPane sp = new JScrollPane(table);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            sp.setBorder(BorderFactory.createEmptyBorder());
            add(sp, BorderLayout.CENTER);

            load();
        }

        private void load() {
            new SwingWorker<List<Revenues>, Void>() {
                @Override
                protected List<Revenues> doInBackground() {
                    return controller.getAllRevenues(principal.cabinetId());
                }

                @Override
                protected void done() {
                    try {
                        model.setData(get());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }.execute();
        }

        private void addRevenue() {
            CaisseEntryDialog dlg = new CaisseEntryDialog(SwingUtilities.getWindowAncestor(this), "Nouveau Revenu",
                    null, null);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) {
                Revenues r = new Revenues();
                r.setTitre(dlg.getTitre());
                r.setMontant(dlg.getMontant());
                r.setDate(LocalDateTime.now());
                r.setUtilisateurId(principal.id());
                r.setCabinetId(resolveCabinetId());
                try {
                    controller.addRevenue(r);
                    load();
                    Alert.success(CaissePanel.this, "Revenu ajouté.");
                } catch (Exception e) {
                    e.printStackTrace();
                    Alert.error(CaissePanel.this, "Erreur ajout.");
                }
            }
        }

        private class RevenueActionsEditor extends DefaultCellEditor {
            private JPanel panel;
            private JButton edit = new JButton("✎");
            private JButton del = new JButton("🗑");
            private Revenues current;

            public RevenueActionsEditor() {
                super(new JCheckBox());
                panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
                panel.setOpaque(false);
                style(edit, new Color(241, 196, 15));
                style(del, new Color(231, 76, 60));
                panel.add(edit);
                panel.add(del);

                edit.addActionListener(e -> {
                    fireEditingStopped();
                    if (current != null) {
                        CaisseEntryDialog dlg = new CaisseEntryDialog(
                                SwingUtilities.getWindowAncestor(CaissePanel.this), "Modifier Revenu",
                                current.getTitre(), current.getMontant());
                        dlg.setVisible(true);
                        if (dlg.isConfirmed()) {
                            current.setTitre(dlg.getTitre());
                            current.setMontant(dlg.getMontant());
                            try {
                                controller.updateRevenue(current);
                                load();
                                Alert.success(CaissePanel.this, "Revenu mis a jour.");
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                Alert.error(CaissePanel.this, "Erreur modification revenu: " + ex.getMessage());
                            }
                        }
                    }
                });
                del.addActionListener(e -> {
                    fireEditingStopped();
                    if (current != null && Alert.confirm(CaissePanel.this, "Supprimer ce revenu ?")) {
                        try {
                            controller.deleteRevenue(current);
                            load();
                            Alert.success(CaissePanel.this, "Revenu supprime.");
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            Alert.error(CaissePanel.this, "Erreur suppression revenu: " + ex.getMessage());
                        }
                    }
                });
            }

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                    int column) {
                current = model.getRow(row);
                panel.setOpaque(true);
                panel.setBackground(table.getSelectionBackground());
                return panel;
            }

            @Override
            public Object getCellEditorValue() {
                return "";
            }
        }
    }

    // --- DEPENSES ---

    private class ChargeTab extends JPanel {
        private GenericTableModel<Charges> model;
        private CustomTable table;

        public ChargeTab() {
            setLayout(new BorderLayout(10, 10));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 0, 0, 0));

            JPanel h = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            h.setOpaque(false);
            JButton addBtn = new CustomButton("+ Ajouter Dépense", new Color(231, 76, 60), Color.WHITE);
            addBtn.addActionListener(e -> addCharge());
            h.add(addBtn);
            add(h, BorderLayout.NORTH);

            String[] cols = { "ID", "Titre", "Montant (MAD)", "Date", "Actions" };
            model = new GenericTableModel<>(cols, (c, i) -> switch (i) {
                case 0 -> c.getId();
                case 1 -> c.getTitre();
                case 2 -> String.format("%.2f", c.getMontant());
                case 3 ->
                    c.getDate() != null ? c.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
                case 4 -> "ACTIONS";
                default -> "";
            });

            table = new CustomTable(model);
            table.getColumnModel().getColumn(4).setCellRenderer(new ActionsRenderer());
            table.getColumnModel().getColumn(4).setCellEditor(new ChargeActionsEditor());
            table.getColumnModel().getColumn(4).setPreferredWidth(120);

            JScrollPane sp = new JScrollPane(table);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            sp.setBorder(BorderFactory.createEmptyBorder());
            add(sp, BorderLayout.CENTER);

            load();
        }

        private void load() {
            new SwingWorker<List<Charges>, Void>() {
                @Override
                protected List<Charges> doInBackground() {
                    return controller.getAllCharges(principal.cabinetId());
                }

                @Override
                protected void done() {
                    try {
                        model.setData(get());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }.execute();
        }

        private void addCharge() {
            CaisseEntryDialog dlg = new CaisseEntryDialog(SwingUtilities.getWindowAncestor(this), "Nouvelle Dépense",
                    null, null);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) {
                Charges c = new Charges();
                c.setTitre(dlg.getTitre());
                c.setMontant(dlg.getMontant());
                c.setDate(LocalDateTime.now());
                c.setUtilisateurId(principal.id());
                c.setCabinetId(resolveCabinetId());
                try {
                    controller.addCharge(c);
                    load();
                    Alert.success(CaissePanel.this, "Dépense ajoutée.");
                } catch (Exception e) {
                    e.printStackTrace();
                    Alert.error(CaissePanel.this, "Erreur ajout.");
                }
            }
        }

        private class ChargeActionsEditor extends DefaultCellEditor {
            private JPanel panel;
            private JButton edit = new JButton("✎");
            private JButton del = new JButton("🗑");
            private Charges current;

            public ChargeActionsEditor() {
                super(new JCheckBox());
                panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
                panel.setOpaque(false);
                style(edit, new Color(241, 196, 15));
                style(del, new Color(231, 76, 60));
                panel.add(edit);
                panel.add(del);

                edit.addActionListener(e -> {
                    fireEditingStopped();
                    if (current != null) {
                        CaisseEntryDialog dlg = new CaisseEntryDialog(
                                SwingUtilities.getWindowAncestor(CaissePanel.this), "Modifier Dépense",
                                current.getTitre(), current.getMontant());
                        dlg.setVisible(true);
                        if (dlg.isConfirmed()) {
                            current.setTitre(dlg.getTitre());
                            current.setMontant(dlg.getMontant());
                            try {
                                controller.updateCharge(current);
                                load();
                                Alert.success(CaissePanel.this, "Depense mise a jour.");
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                Alert.error(CaissePanel.this, "Erreur modification depense: " + ex.getMessage());
                            }
                        }
                    }
                });
                del.addActionListener(e -> {
                    fireEditingStopped();
                    if (current != null && Alert.confirm(CaissePanel.this, "Supprimer cette dépense ?")) {
                        try {
                            controller.deleteCharge(current);
                            load();
                            Alert.success(CaissePanel.this, "Depense supprimee.");
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            Alert.error(CaissePanel.this, "Erreur suppression depense: " + ex.getMessage());
                        }
                    }
                });
            }

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                    int column) {
                current = model.getRow(row);
                panel.setOpaque(true);
                panel.setBackground(table.getSelectionBackground());
                return panel;
            }

            @Override
            public Object getCellEditorValue() {
                return "";
            }
        }
    }

    // Common Renderer
    private class ActionsRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton edit = new JButton("✎");
        private final JButton del = new JButton("🗑");

        public ActionsRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 0));
            setOpaque(false);
            style(edit, new Color(241, 196, 15));
            style(del, new Color(231, 76, 60));
            add(edit);
            add(del);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            setOpaque(isSelected);
            setBackground(isSelected ? new Color(0, 230, 255) : new Color(0, 0, 0, 0));
            return this;
        }
    }

    private void style(JButton b, Color c) {
        b.setForeground(c);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private Long resolveCabinetId() {
        return principal.cabinetId() != null ? principal.cabinetId() : 1L;
    }
}
