package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.entities.users.*;
import ma.project.dentalTech.mvc.controllers.otherModules.api.UsersController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.tables.CustomTable;
import ma.project.dentalTech.mvc.ui.palette.tables.models.GenericTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class UsersPanel extends JPanel {

    private final UsersController controller;
    private final UserPrincipal principal;
    private CustomTable table;
    private GenericTableModel<Utilisateur> model;

    public UsersPanel(UserPrincipal principal, UsersController controller) {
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

        JLabel lblTitle = new JLabel("Gestion des Utilisateurs");
        lblTitle.setFont(new Font("Optima", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JButton btAdd = new CustomButton("Nouvel Utilisateur", new Color(46, 204, 113), Color.WHITE);
        btAdd.addActionListener(
                e -> new UserDialog(SwingUtilities.getWindowAncestor(this), controller, null, this::refreshData));

        p.add(lblTitle, BorderLayout.WEST);
        p.add(btAdd, BorderLayout.EAST);
        return p;
    }

    private JComponent buildTable() {
        String[] cols = { "ID", "Type", "Login", "Nom", "Prénom", "Actions" };

        model = new GenericTableModel<>(cols, (user, col) -> switch (col) {
            case 0 -> user.getId();
            case 1 -> getUserType(user);
            case 2 -> user.getLogin() != null ? user.getLogin() : user.getEmail();
            case 3 -> user.getNom();
            case 4 -> user.getPrenom();
            case 5 -> "ACTIONS"; // Placeholder for renderer
            default -> "";
        });

        table = new CustomTable(model);

        // Custom Action Renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionsRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ActionsEditor());
        table.getColumnModel().getColumn(5).setPreferredWidth(120);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        return sp;
    }

    private String getUserType(Utilisateur u) {
        if (u instanceof Admin)
            return "Administrateur";
        if (u instanceof Medecin)
            return "Médecin";
        if (u instanceof Secretaire)
            return "Secrétaire";
        if (u instanceof Staff)
            return "Staff";
        return "Utilisateur";
    }

    private void refreshData() {
        new SwingWorker<List<Utilisateur>, Void>() {
            @Override
            protected List<Utilisateur> doInBackground() {
                return controller.getAllUsers(principal.cabinetId());
            }

            @Override
            protected void done() {
                try {
                    model.setData(get());
                } catch (Exception e) {
                    e.printStackTrace();
                    Alert.error(UsersPanel.this, "Erreur chargement utilisateurs.");
                }
            }
        }.execute();
    }

    // --- Actions (Edit/Delete) ---

    private class ActionsRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton edit = new JButton("✎");
        private final JButton del = new JButton("🗑");

        public ActionsRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 0));
            setOpaque(false); // Transparent bg
            // setBackground(Color.WHITE); // Removed
            style(edit, new Color(241, 196, 15));
            style(del, new Color(231, 76, 60));
            add(edit);
            add(del);
        }

        private void style(JButton b, Color c) {
            b.setForeground(c);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            // Glass effect or Transparent
            setOpaque(isSelected);
            setBackground(isSelected ? new Color(0, 230, 255) : new Color(0, 0, 0, 0)); // Cyan if selected, else
                                                                                        // transparent
            return this;
        }
    }

    private class ActionsEditor extends DefaultCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        private final JButton edit = new JButton("✎");
        private final JButton del = new JButton("🗑");
        private Utilisateur currentUser;

        public ActionsEditor() {
            super(new JCheckBox());
            panel.setOpaque(false);
            // panel.setBackground(Color.WHITE);
            style(edit, new Color(241, 196, 15));
            style(del, new Color(231, 76, 60));

            panel.add(edit);
            panel.add(del);

            edit.addActionListener(e -> {
                fireEditingStopped();
                if (currentUser != null)
                    new UserDialog(SwingUtilities.getWindowAncestor(UsersPanel.this), controller, currentUser,
                            UsersPanel.this::refreshData);
            });

            del.addActionListener(e -> {
                fireEditingStopped();
                if (currentUser != null) {
                    if (Alert.confirm(UsersPanel.this, "Supprimer " + currentUser.getNom() + " ?")) {
                        controller.deleteUser(currentUser);
                        refreshData();
                        Alert.success(UsersPanel.this, "Utilisateur supprimé.");
                    }
                }
            });
        }

        private void style(JButton b, Color c) {
            b.setForeground(c);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            currentUser = model.getRow(row);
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
