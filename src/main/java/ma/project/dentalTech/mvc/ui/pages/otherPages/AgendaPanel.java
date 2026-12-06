package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.entities.enums.StatutRDV;
import ma.project.dentalTech.entities.users.Medecin;
import ma.project.dentalTech.mvc.controllers.otherModules.api.AgendaController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AgendaPanel extends JPanel {

    private final UserPrincipal principal;
    private final AgendaController controller;

    private JTextField tfDateFilter;
    private JComboBox<Medecin> cbMedecinFilter;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<RDV> currentRdvs = new ArrayList<>();

    public AgendaPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getInstance().agendaController();
        initUI();
        refreshList();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setOpaque(false); // Important

        Color TEXT_COLOR = Color.WHITE;
        Color ACCENT_COLOR = new Color(0, 230, 255);
        Color DARK_BG = new Color(20, 30, 50, 200);

        // Top: Filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setOpaque(false);

        JLabel lblDate = new JLabel("Date (YYYY-MM-DD):");
        lblDate.setForeground(TEXT_COLOR);
        filterPanel.add(lblDate);

        tfDateFilter = new JTextField(LocalDate.now().toString(), 10);
        tfDateFilter.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent white for input
        filterPanel.add(tfDateFilter);

        JButton btnFilter = new JButton("Filtrer Date");
        btnFilter.setBackground(ACCENT_COLOR);
        btnFilter.setForeground(Color.BLACK);
        btnFilter.addActionListener(e -> refreshList());
        filterPanel.add(btnFilter);

        // Actions Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setOpaque(false);
        toolbar.setBorder(new javax.swing.border.LineBorder(new Color(100, 100, 100, 50)));

        JButton btnAdd = new JButton("Nouveau RDV");
        btnAdd.setBackground(new Color(0, 150, 0));
        btnAdd.setForeground(Color.BLACK);
        btnAdd.addActionListener(e -> showAddDialog());
        toolbar.add(btnAdd);

        JButton btnDelete = new JButton("Supprimer");
        btnDelete.setBackground(new Color(150, 0, 0));
        btnDelete.setForeground(Color.BLACK);
        btnDelete.addActionListener(e -> deleteSelected());
        toolbar.add(btnDelete);

        JButton btnTermine = new JButton("Marquer Terminé");
        btnTermine.addActionListener(e -> updateStatus(StatutRDV.TERMINE));
        toolbar.add(btnTermine);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setOpaque(false);
        topContainer.add(filterPanel, BorderLayout.NORTH);
        topContainer.add(toolbar, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        // Center: Table
        String[] columns = { "ID", "Date/Heure", "Patient ID", "Médecin ID", "Motif", "Statut" };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setBackground(DARK_BG);
        table.setForeground(TEXT_COLOR);
        table.setGridColor(new Color(100, 100, 100));
        table.setSelectionBackground(ACCENT_COLOR);
        table.setSelectionForeground(Color.BLACK);
        table.setFillsViewportHeight(true);
        table.setOpaque(false);

        table.getTableHeader().setBackground(new Color(0, 50, 100, 200));
        table.getTableHeader().setForeground(TEXT_COLOR);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        add(sp, BorderLayout.CENTER);
    }

    private void refreshList() {
        try {
            LocalDate date = LocalDate.parse(tfDateFilter.getText().trim());
            List<RDV> list = controller.getRdvsByDate(date, resolveCabinetId());
            currentRdvs = new ArrayList<>(list);

            tableModel.setRowCount(0);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm");

            for (int i = 0; i < currentRdvs.size(); i++) {
                RDV r = currentRdvs.get(i);
                Object[] row = {
                        i + 1,
                        r.getDateHeure().format(dtf), // Just Header since filtering by date
                        r.getPatientId(), // Ideally Name but requires lookup
                        r.getMedecinId(),
                        r.getMotif(),
                        r.getStatut()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            Alert.error(this, "Date invalide. Utilisez le format YYYY-MM-DD.");
        }
    }

    private void showAddDialog() {
        LocalDate selectedDate;
        try {
            selectedDate = LocalDate.parse(tfDateFilter.getText().trim());
        } catch (Exception e) {
            Alert.error(this, "Date invalide. Utilisez le format YYYY-MM-DD.");
            return;
        }

        RdvDialog dialog = new RdvDialog(SwingUtilities.getWindowAncestor(this), null, selectedDate, resolveCabinetId());
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            RDV rdv = dialog.getRdv();
            if (rdv.getCabinetId() == null) {
                rdv.setCabinetId(resolveCabinetId());
            }
            controller.createRdv(rdv, () -> {
                tfDateFilter.setText(rdv.getDateHeure().toLocalDate().toString());
                refreshList();
                Alert.success(this, "RDV enregistré.");
            });
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        int modelRow = table.convertRowIndexToModel(row);
        Long id = currentRdvs.get(modelRow).getId();
        if (Alert.confirm(this, "Supprimer ce RDV ?")) {
            controller.deleteRdv(id, this::refreshList);
        }
    }

    private void updateStatus(StatutRDV statut) {
        int row = table.getSelectedRow();
        if (row < 0) {
            Alert.error(this, "Veuillez sélectionner un rendez-vous.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Long id = currentRdvs.get(modelRow).getId();

        controller.updateRdvStatus(id, statut, () -> {
            refreshList();
            Alert.success(this, "Statut mis à jour.");
        });
    }

    private Long resolveCabinetId() {
        return principal.cabinetId() != null ? principal.cabinetId() : 1L;
    }
}
