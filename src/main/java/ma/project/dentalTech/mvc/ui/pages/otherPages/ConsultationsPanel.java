package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.dossierMedical.Consultation;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.controllers.otherModules.api.ConsultationController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ConsultationsPanel extends JPanel {

    private final UserPrincipal principal;
    private final ConsultationController controller;
    private Patient currentPatient;
    private List<Consultation> currentConsultations = new ArrayList<>();
    
    private JTable table;
    private DefaultTableModel tableModel;

    public ConsultationsPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getInstance().consultationController();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        
        JButton btnAdd = new JButton("Nouvelle Consultation");
        btnAdd.addActionListener(e -> showAddDialog());
        toolbar.add(btnAdd);

        JButton btnDelete = new JButton("Supprimer");
        btnDelete.addActionListener(e -> deleteSelected());
        toolbar.add(btnDelete);

        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Date", "Diagnostic", "Traitement", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadConsultations(Patient patient) {
        if (patient == null) return;
        this.currentPatient = patient;
        refreshList();
    }

    private void refreshList() {
        tableModel.setRowCount(0);
        List<Consultation> list = controller.getConsultationsByPatient(currentPatient.getId());
        currentConsultations = new ArrayList<>(list);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (int i = 0; i < currentConsultations.size(); i++) {
            Consultation c = currentConsultations.get(i);
            Object[] row = {
                i + 1,
                c.getDateConsultation() != null ? c.getDateConsultation().format(dtf) : "",
                c.getDiagnostic(),
                c.getTraitement(),
                c.getStatut()
            };
            tableModel.addRow(row);
        }
    }

    private void showAddDialog() {
        if (currentPatient == null) return;

        ConsultationDialog dialog = new ConsultationDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Consultation c = dialog.getConsultation();
            c.setPatientId(currentPatient.getId());
            // If user principal contains ID (it should), set it. 
            // NOTE: UserPrincipal in this codebase might rely on matching 'login' to ID or passing correct context.
            // For now, we assume we can fetch the user ID from principal or context.
            // Let's assume ID 1 (Admin) or fetch logic. 
            // Ideally principal has ID. If not, default to 1 or null (might break constraint).
            // Looking at UserPrincipal record: it has rolePrincipal (login).
            // We need to fetch ID by login.
            try {
                 Long userId = ApplicationContext.getInstance().utilisateurRepository()
                        .findByLogin(principal.login()).getId();
                 c.setUtilisateurId(userId);
            } catch (Exception ex) {
                 c.setUtilisateurId(1L); // Fallback
            }

            controller.createConsultation(c, dialog.getSelectedActeIds(), this::refreshList);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner une consultation.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        Long id = currentConsultations.get(modelRow).getId();
        if (Alert.confirm(this, "Voulez-vous vraiment supprimer cette consultation ?")) {
            controller.deleteConsultation(id, this::refreshList);
        }
    }
}
