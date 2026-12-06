package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.entities.cabinet.CabinetMedical;
import ma.project.dentalTech.mvc.controllers.otherModules.api.CabinetsController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.tables.CustomTable;
import ma.project.dentalTech.mvc.ui.palette.tables.models.GenericTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class CabinetsPanel extends JPanel {

    private final CabinetsController controller;
    private final UserPrincipal principal;
    private CustomTable table;
    private GenericTableModel<CabinetMedical> model;

    public CabinetsPanel(UserPrincipal principal, CabinetsController controller) {
        this.principal = principal;
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        refreshData();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel lblTitle = new JLabel("Gestion des Cabinets");
        lblTitle.setFont(new Font("Optima", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JButton btNew = new CustomButton("Nouveau Cabinet", new Color(46, 204, 113), Color.WHITE);
        btNew.addActionListener(e -> openDialog(null));

        p.add(lblTitle, BorderLayout.WEST);
        p.add(btNew, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buildTable() {
        String[] columns = { "ID", "Nom", "Email", "Téléphone", "Actions" };

        model = new GenericTableModel<>(columns, (c, i) -> switch (i) {
            case 0 -> c.getId();
            case 1 -> c.getNom();
            case 2 -> c.getEmail();
            case 3 -> c.getTel1();
            case 4 -> "ACTIONS";
            default -> "";
        });

        table = new CustomTable(model);

        // Configure Action Column
        table.getColumnModel().getColumn(4).setCellRenderer(new ActionsRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new ActionsEditor());
        table.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private void refreshData() {
        new SwingWorker<List<CabinetMedical>, Void>() {
            @Override
            protected List<CabinetMedical> doInBackground() {
                return controller.getAllCabinets();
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

    private void openDialog(CabinetMedical c) {
        new CabinetDialog(SwingUtilities.getWindowAncestor(this), controller, c, this::refreshData);
    }

    // --- Inner Classes for Actions ---

    private class ActionsEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton edit = new JButton("✎");
        private JButton del = new JButton("🗑");
        private CabinetMedical current;

        public ActionsEditor() {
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
                    openDialog(current);
                }
            });

            del.addActionListener(e -> {
                fireEditingStopped();
                if (current != null) {
                    if (Alert.confirm(CabinetsPanel.this, "Voulez-vous supprimer ce cabinet ?")) {
                        try {
                            controller.deleteCabinet(current);
                            refreshData();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            Alert.error(CabinetsPanel.this, "Erreur suppression");
                        }
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            current = model.getRow(row);
            panel.setBackground(table.getSelectionBackground());
            panel.setOpaque(true);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    private class ActionsRenderer extends JPanel implements TableCellRenderer {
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
            setBackground(isSelected ? table.getSelectionBackground() : new Color(0, 0, 0, 0));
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
}
