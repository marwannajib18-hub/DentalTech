package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.controllers.otherModules.api.PatientsController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.frames.DashboardUI;
import ma.project.dentalTech.mvc.ui.pages.pagesNames.ApplicationPages;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.tables.CustomTable;
import ma.project.dentalTech.mvc.ui.palette.tables.models.GenericTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientsPanel extends JPanel {

    private final PatientsController controller;
    private final UserPrincipal principal;
    private GenericTableModel<Patient> tableModel;
    private JTextField searchField;

    public PatientsPanel(UserPrincipal principal, PatientsController controller) {
        this.principal = principal;
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // Top Bar: Title + Search + Add Button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Gestion des Patients");
        title.setFont(new Font("Optima", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        topBar.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        searchField = new JTextField(15);
        searchField.putClientProperty("JTextField.placeholderText", "Rechercher par nom...");
        styleSearchField(searchField);
        JButton searchBtn = new CustomButton("Rechercher", new Color(52, 152, 219), Color.WHITE);
        searchBtn.addActionListener(e -> performSearch());

        JButton addBtn = new CustomButton("+ Nouveau Patient", new Color(46, 204, 113), Color.WHITE);
        addBtn.addActionListener(e -> openDialog(null));

        actions.add(searchField);
        actions.add(searchBtn);
        actions.add(addBtn);
        topBar.add(actions, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Nom", "Prénom", "Téléphone", "Email", "Date Naissance", "Actions" };
        tableModel = new GenericTableModel<>(cols, (p, col) -> switch (col) {
            case 0 -> p.getId();
            case 1 -> p.getNom();
            case 2 -> p.getPrenom();
            case 3 -> p.getTelephone();
            case 4 -> p.getEmail();
            case 5 ->
                p.getDateNaissance() != null ? p.getDateNaissance().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : "";
            case 6 -> "EDIT/DELETE";
            default -> "";
        });

        CustomTable table = new CustomTable(tableModel);

        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem viewDossierItem = new JMenuItem("Voir Dossier Médical");
        JMenuItem editItem = new JMenuItem("Modifier");
        JMenuItem deleteItem = new JMenuItem("Supprimer");
        contextMenu.add(viewDossierItem);
        contextMenu.add(editItem);
        contextMenu.add(deleteItem);
        table.setComponentPopupMenu(contextMenu);

        viewDossierItem.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Patient p = tableModel.getRow(table.convertRowIndexToModel(row));
                viewDossier(p);
            }
        });

        editItem.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Patient p = tableModel.getRow(table.convertRowIndexToModel(row));
                openDialog(p);
            }
        });

        deleteItem.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Patient p = tableModel.getRow(table.convertRowIndexToModel(row));
                if (JOptionPane.showConfirmDialog(this, "Supprimer " + p.getNom() + " ?", "Confirmation",
                        JOptionPane.YES_NO_OPTION) == 0) {
                    deletePatient(p);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // Refresh Button at bottom
        JButton refreshBtn = new CustomButton("Actualiser", Color.GRAY, Color.WHITE);
        refreshBtn.addActionListener(e -> loading());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);

        loadData();
    }

    private void viewDossier(Patient p) {
        Window win = SwingUtilities.getWindowAncestor(this);
        if (win instanceof DashboardUI dashboard) {
            dashboard.navigateTo(ApplicationPages.DOSSIERS_MEDICAUX);

            try {
                var dossiersController = ApplicationContext.getInstance().dossiersController();
                JPanel view = dossiersController.getView(principal);
                if (view instanceof DossiersPanel dp) {
                    dp.loadPatientDossier(p);
                }

            } catch (Exception e) {
                e.printStackTrace();
                Alert.error(this, "Impossible d'ouvrir le dossier.");
            }
        } else {
            Alert.error(this, "Erreur navigation (Fenêtre principale introuvable).");
        }
    }

    private void loading() {
        loadData();
    }

    private void loadData() {
        new SwingWorker<List<Patient>, Void>() {
            @Override
            protected List<Patient> doInBackground() {
                return controller.getAllPatients(resolveCabinetId());
            }

            @Override
            protected void done() {
                try {
                    tableModel.setData(get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void performSearch() {
        String txt = searchField.getText();
        if (txt == null || txt.isBlank()) {
            loadData();
            return;
        }
        new SwingWorker<List<Patient>, Void>() {
            @Override
            protected List<Patient> doInBackground() {
                return controller.searchPatients(txt);
            }

            @Override
            protected void done() {
                try {
                    tableModel.setData(get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void deletePatient(Patient p) {
        try {
            controller.deletePatient(p);
            loadData();
            Alert.success(this, "Patient supprimé.");
        } catch (Exception e) {
            e.printStackTrace();
            Alert.error(this, "Erreur de suppression (peut-être lié à des RDV ?).");
        }
    }

    private void openDialog(Patient existing) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                existing == null ? "Nouveau Patient" : "Modifier Patient", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField txtNom = new JTextField();
        JTextField txtPrenom = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtAdresse = new JTextField();
        JTextField txtDate = new JTextField();

        if (existing != null) {
            txtNom.setText(existing.getNom());
            txtPrenom.setText(existing.getPrenom());
            txtTel.setText(existing.getTelephone());
            txtEmail.setText(existing.getEmail());
            txtAdresse.setText(existing.getAdresse());
            if (existing.getDateNaissance() != null)
                txtDate.setText(existing.getDateNaissance().toString());
        } else {
            txtDate.setText("1990-01-01");
        }

        form.add(new JLabel("Nom:"));
        form.add(txtNom);
        form.add(new JLabel("Prénom:"));
        form.add(txtPrenom);
        form.add(new JLabel("Téléphone:"));
        form.add(txtTel);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Adresse:"));
        form.add(txtAdresse);
        form.add(new JLabel("Date Naissance (YYYY-MM-DD):"));
        form.add(txtDate);

        JButton saveBtn = new CustomButton("Enregistrer", new Color(46, 204, 113), Color.WHITE);
        saveBtn.addActionListener(e -> {
            try {
                Patient p = existing != null ? existing : new Patient();
                p.setNom(txtNom.getText());
                p.setPrenom(txtPrenom.getText());
                p.setTelephone(txtTel.getText());
                p.setEmail(txtEmail.getText());
                p.setAdresse(txtAdresse.getText());
                p.setDateNaissance(java.time.LocalDate.parse(txtDate.getText()));
                if (p.getDateCreation() == null)
                    p.setDateCreation(java.time.LocalDateTime.now());
                if (p.getCabinetId() == null)
                    p.setCabinetId(resolveCabinetId());

                p.setSexe(ma.project.dentalTech.entities.enums.Sexe.HOMME);
                p.setAssurance(ma.project.dentalTech.entities.enums.Assurance.Aucune);

                if (existing == null)
                    controller.addPatient(p);
                else
                    controller.updatePatient(p);

                dlg.dispose();
                loadData();
                Alert.success(this, "Patient enregistré.");
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert.error(this, "Erreur validation: " + ex.getMessage());
            }
        });

        dlg.add(form, BorderLayout.CENTER);
        JPanel pnlBtns = new JPanel();
        pnlBtns.add(saveBtn);
        dlg.add(pnlBtns, BorderLayout.SOUTH);

        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private Long resolveCabinetId() {
        return principal.cabinetId() != null ? principal.cabinetId() : 1L;
    }

    private void styleSearchField(JTextField field) {
        Color normalBorder = new Color(100, 120, 170);
        Color focusBorder = new Color(52, 152, 219);

        field.setOpaque(true);
        field.setBackground(new Color(18, 28, 52));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setSelectionColor(new Color(52, 152, 219));
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(normalBorder),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(focusBorder),
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(normalBorder),
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            }
        });
    }
}
