package ma.project.dentalTech.mvc.controllers.otherModules.api;

import ma.project.dentalTech.entities.dossierMedical.DossierMedical;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.JPanel;

public interface DossiersController {
    JPanel getView(UserPrincipal principal);

    // Fetch or create dossier
    DossierMedical getDossierForPatient(Patient patient);
    void saveDossier(DossierMedical dossier);
}
