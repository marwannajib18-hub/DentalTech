package ma.project.dentalTech.mvc.controllers.otherModules.api;

import ma.project.dentalTech.entities.dossierMedical.Consultation;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.*;
import java.util.List;

public interface ConsultationController {

    JComponent getView(UserPrincipal principal);

    List<Consultation> getConsultationsByPatient(Long patientId);
    
    void createConsultation(Consultation consultation, List<Long> acteIds, Runnable onSuccess);
    
    void deleteConsultation(Long consultationId, Runnable onSuccess);
}
