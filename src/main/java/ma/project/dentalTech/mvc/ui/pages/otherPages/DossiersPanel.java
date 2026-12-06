package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.dossierMedical.DossierMedical;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.controllers.otherModules.api.DossiersController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DossiersPanel extends JPanel {

    private final DossiersController controller;
    private final UserPrincipal principal;
    
    private JPanel contentArea;
    private Patient currentPatient;
    private DossierMedical currentDossier;
    
    // Components for edit
    private JTextArea notesArea;

    public DossiersPanel(UserPrincipal principal, DossiersController controller) {
        this.principal = principal;
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dossiers Médicaux");
        title.setFont(new Font("Optima", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Content
        contentArea = new JPanel(new BorderLayout());
        contentArea.setOpaque(false);
        add(contentArea, BorderLayout.CENTER);

        showDefaultView();
    }

    private void showDefaultView() {
        contentArea.removeAll();
        JLabel label = new JLabel("Veuillez sélectionner un patient depuis le module 'Patients' pour voir son dossier.", SwingConstants.CENTER);
        label.setFont(new Font("Optima", Font.ITALIC, 16));
        label.setForeground(Color.GRAY);
        contentArea.add(label, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    public void loadPatientDossier(Patient patient) {
        this.currentPatient = patient;
        // Async load
        new SwingWorker<DossierMedical, Void>() {
            @Override
            protected DossierMedical doInBackground() {
                return controller.getDossierForPatient(patient);
            }

            @Override
            protected void done() {
                try {
                    currentDossier = get();
                    showDossierView();
                } catch (Exception e) {
                    e.printStackTrace();
                    Alert.error(DossiersPanel.this, "Erreur chargement dossier.");
                }
            }
        }.execute();
    }

    private void showDossierView() {
        contentArea.removeAll();

        // 1. Patient Info Summary
        JPanel infoPanel = new JPanel(new GridLayout(1, 2));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createTitledBorder("Patient"));
        infoPanel.add(new JLabel("Nom: " + currentPatient.getNom().toUpperCase() + " " + currentPatient.getPrenom()));
        infoPanel.add(new JLabel("Tel: " + currentPatient.getTelephone()));

        // 2. Dossier Details (Tabs)
        JTabbedPane tabs = new JTabbedPane();
        
        // Tab 1: General Info & Notes
        JPanel notesPanel = new JPanel(new BorderLayout(10,10));
        notesPanel.setOpaque(false);
        notesPanel.setBorder(new EmptyBorder(10,10,10,10));
        
        notesArea = new JTextArea(currentDossier.getNotesInitiales());
        notesArea.setLineWrap(true);
        notesPanel.add(new JLabel("Notes / Antécédents:"), BorderLayout.NORTH);
        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);
        
        JButton saveBtn = new CustomButton("Enregistrer Modifications", new Color(46, 204, 113), Color.WHITE);
        saveBtn.addActionListener(e -> saveChanges());
        notesPanel.add(saveBtn, BorderLayout.SOUTH);

        tabs.addTab("Général", notesPanel);
        
        // Tab 2: Consultations
        ConsultationsPanel consultationsPanel = new ConsultationsPanel(principal);
        consultationsPanel.loadConsultations(currentPatient);
        tabs.addTab("Consultations (Actes)", consultationsPanel);

        // Assemble
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(infoPanel, BorderLayout.CENTER);

        contentArea.add(top, BorderLayout.NORTH);
        contentArea.add(tabs, BorderLayout.CENTER);

        contentArea.revalidate();
        contentArea.repaint();
    }

    private void saveChanges() {
        if(currentDossier == null) return;
        currentDossier.setNotesInitiales(notesArea.getText());
        
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.saveDossier(currentDossier);
                return null;
            }
            @Override
            protected void done() {
                Alert.success(DossiersPanel.this, "Dossier mis à jour.");
            }
        }.execute();
    }
}
