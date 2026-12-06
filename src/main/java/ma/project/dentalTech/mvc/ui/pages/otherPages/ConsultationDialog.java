package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.dossierMedical.Acte;
import ma.project.dentalTech.entities.dossierMedical.Consultation;
import ma.project.dentalTech.entities.enums.StatutRDV;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ConsultationDialog extends JDialog {

    private final Consultation consultation;
    private final List<Long> selectedActeIds = new ArrayList<>();
    private boolean confirmed = false;

    // Components
    private JTextField tfDiagnostic;
    private JTextArea taTraitement;
    private JTextArea taObservation;
    private JList<Acte> listActes;

    public ConsultationDialog(Window owner) {
        super(owner, "Nouvelle Consultation", ModalityType.APPLICATION_MODAL);
        this.consultation = new Consultation();
        this.consultation.setDateConsultation(LocalDateTime.now());
        
        initUI();
    }

    private void initUI() {
        setSize(500, 600);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Diagnostic
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Diagnostic:"), gbc);
        
        tfDiagnostic = new JTextField();
        gbc.gridy = 1;
        formPanel.add(tfDiagnostic, gbc);

        // Traitement
        gbc.gridy = 2;
        formPanel.add(new JLabel("Traitement:"), gbc);
        
        taTraitement = new JTextArea(3, 20);
        gbc.gridy = 3;
        formPanel.add(new JScrollPane(taTraitement), gbc);
        
        // Observation
        gbc.gridy = 4;
        formPanel.add(new JLabel("Observation:"), gbc);
        
        taObservation = new JTextArea(3, 20);
        gbc.gridy = 5;
        formPanel.add(new JScrollPane(taObservation), gbc);

        // Actes Selector
        gbc.gridy = 6;
        formPanel.add(new JLabel("Actes Réalisés:"), gbc);
        
        DefaultListModel<Acte> model = new DefaultListModel<>();
        try {
            List<Acte> allActes = ApplicationContext.getInstance().acteRepository().findAll();
            for (Acte a : allActes) {
                model.addElement(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        listActes = new JList<>(model);
        listActes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listActes.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Acte) {
                    setText(((Acte) value).getNom() + " (" + ((Acte) value).getTarifBase() + " Dhs)");
                }
                return this;
            }
        });

        gbc.gridy = 7;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(listActes), gbc);


        // Buttons
        JPanel btnPanel = new JPanel();
        JButton okBtn = new JButton("Enregistrer");
        JButton cancelBtn = new JButton("Annuler");

        okBtn.addActionListener(e -> onOK());
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void onOK() {
        if (tfDiagnostic.getText().trim().isEmpty()) {
            Alert.warning(this, "Veuillez entrer un diagnostic.");
            return;
        }

        consultation.setDiagnostic(tfDiagnostic.getText().trim());
        consultation.setTraitement(taTraitement.getText().trim());
        consultation.setObservationMedecin(taObservation.getText().trim());
        consultation.setStatut(StatutRDV.TERMINE); // Default to Termine

        List<Acte> selected = listActes.getSelectedValuesList();
        selectedActeIds.clear();
        for (Acte a : selected) {
            selectedActeIds.add(a.getId());
        }

        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Consultation getConsultation() {
        return consultation;
    }

    public List<Long> getSelectedActeIds() {
        return selectedActeIds;
    }
}
