package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import ma.project.dentalTech.entities.dossierMedical.Consultation;
import ma.project.dentalTech.mvc.controllers.otherModules.api.ConsultationController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.repository.modules.dossierMedical.api.ConsultationRepository;

import javax.swing.*;
import java.util.Collections;
import java.util.List;

public class ConsultationControllerImpl implements ConsultationController {

    private final ConsultationRepository consultationRepository;

    public ConsultationControllerImpl(ConsultationRepository consultationRepository) {
        this.consultationRepository = consultationRepository;
    }

    @Override
    public JComponent getView(UserPrincipal principal) {
        // Not used directly as a standalone page commonly, but could be.
        return new JLabel("Consultation View - Not Implemented Standalone");
    }

    @Override
    public List<Consultation> getConsultationsByPatient(Long patientId) {
        if (patientId == null) return Collections.emptyList();
        return consultationRepository.findByPatientId(patientId);
    }

    @Override
    public void createConsultation(Consultation consultation, List<Long> acteIds, Runnable onSuccess) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                // 1. Create Consultation
                consultationRepository.create(consultation);
                // 2. Link Acts
                if (consultation.getId() != null && acteIds != null && !acteIds.isEmpty()) {
                    consultationRepository.linkActs(consultation.getId(), acteIds);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // check exceptions
                    if (onSuccess != null) onSuccess.run();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de l'enregistrement de la consultation : " + e.getMessage(),
                            "Erreur Consultation",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    @Override
    public void deleteConsultation(Long consultationId, Runnable onSuccess) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                consultationRepository.deleteById(consultationId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null) onSuccess.run();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de la suppression de la consultation : " + e.getMessage(),
                            "Erreur Consultation",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
