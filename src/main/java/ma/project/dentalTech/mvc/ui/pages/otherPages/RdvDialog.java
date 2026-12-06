package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.entities.enums.StatutRDV;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.entities.users.Medecin;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RdvDialog extends JDialog {

    private final RDV rdv;
    private final LocalDate defaultDate;
    private final Long cabinetId;
    private boolean confirmed = false;

    // Components
    private JComboBox<Patient> cbPatient;
    private JComboBox<Medecin> cbMedecin;
    private JTextField tfDate; // YYYY-MM-DD
    private JTextField tfHeure; // HH:mm
    private JTextArea taMotif;

    public RdvDialog(Window owner, RDV rdvToEdit) {
        this(owner, rdvToEdit, null, null);
    }

    public RdvDialog(Window owner, RDV rdvToEdit, LocalDate defaultDate, Long cabinetId) {
        super(owner, rdvToEdit == null ? "Nouveau RDV" : "Modifier RDV", ModalityType.APPLICATION_MODAL);
        this.rdv = rdvToEdit == null ? new RDV() : rdvToEdit;
        this.defaultDate = defaultDate;
        this.cabinetId = cabinetId;
        initUI();
    }

    private void initUI() {
        setSize(450, 400);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Load Data
        List<Patient> patients = cabinetId == null
                ? ApplicationContext.getInstance().patientRepository().findAll()
                : ApplicationContext.getInstance().patientRepository().findAllByCabinetId(cabinetId);
        List<Medecin> medecins = cabinetId == null
                ? ApplicationContext.getInstance().medecinRepository().findAll()
                : ApplicationContext.getInstance().medecinRepository().findAllByCabinetId(cabinetId);

        // 1. Patient
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Patient:"), gbc);
        cbPatient = new JComboBox<>(patients.toArray(new Patient[0]));
        cbPatient.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Patient p) {
                    setText(p.getNom().toUpperCase() + " " + p.getPrenom());
                }
                return this;
            }
        });
        gbc.gridx = 1;
        formPanel.add(cbPatient, gbc);

        // 2. Medecin
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Médecin:"), gbc);
        cbMedecin = new JComboBox<>(medecins.toArray(new Medecin[0]));
        cbMedecin.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Medecin m) {
                    setText("Dr. " + m.getNom());
                }
                return this;
            }
        });
        gbc.gridx = 1;
        formPanel.add(cbMedecin, gbc);

        // 3. Date
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        tfDate = new JTextField();
        gbc.gridx = 1;
        formPanel.add(tfDate, gbc);

        // 4. Heure
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Heure (HH:mm):"), gbc);
        tfHeure = new JTextField();
        gbc.gridx = 1;
        formPanel.add(tfHeure, gbc);

        // 5. Motif
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Motif:"), gbc);
        taMotif = new JTextArea(3, 20);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(taMotif), gbc);

        // Pre-fill if edit
        if (rdv.getId() != null) {
            if (rdv.getPatientId() != null) {
                for (int i = 0; i < cbPatient.getItemCount(); i++) {
                    Patient p = cbPatient.getItemAt(i);
                    if (p.getId().equals(rdv.getPatientId())) {
                        cbPatient.setSelectedIndex(i);
                        break;
                    }
                }
            }
            if (rdv.getMedecinId() != null) {
                for (int i = 0; i < cbMedecin.getItemCount(); i++) {
                    Medecin m = cbMedecin.getItemAt(i);
                    if (m.getId().equals(rdv.getMedecinId())) {
                        cbMedecin.setSelectedIndex(i);
                        break;
                    }
                }
            }
            if (rdv.getDateHeure() != null) {
                tfDate.setText(rdv.getDateHeure().toLocalDate().toString());
                tfHeure.setText(rdv.getDateHeure().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            }
            taMotif.setText(rdv.getMotif());
        } else {
            tfDate.setText(defaultDate != null ? defaultDate.toString() : LocalDate.now().toString());
            tfHeure.setText("09:00");
        }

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
        try {
            Patient p = (Patient) cbPatient.getSelectedItem();
            Medecin m = (Medecin) cbMedecin.getSelectedItem();

            if (p == null || m == null) {
                Alert.warning(this, "Sélectionnez un patient et un médecin.");
                return;
            }

            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            LocalTime time = LocalTime.parse(tfHeure.getText().trim());

            rdv.setPatientId(p.getId());
            rdv.setMedecinId(m.getId());
            rdv.setCabinetId(cabinetId != null ? cabinetId : 1L);
            rdv.setDateHeure(LocalDateTime.of(date, time));
            rdv.setMotif(taMotif.getText().trim());
            if (rdv.getStatut() == null)
                rdv.setStatut(StatutRDV.PLANIFIE);

            confirmed = true;
            dispose();

        } catch (Exception e) {
            Alert.error(this, "Format de date ou heure invalide (YYYY-MM-DD / HH:mm).");
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public RDV getRdv() {
        return rdv;
    }
}
