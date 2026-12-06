package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.project.dentalTech.entities.dossierMedical.DossierMedical;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.controllers.otherModules.api.DossiersController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.otherPages.DossiersPanel;
import ma.project.dentalTech.repository.modules.dossierMedical.api.DossierMedicalRepository;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
public class DossiersControllerImpl implements DossiersController {

    private final DossierMedicalRepository repository;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) cached = new DossiersPanel(principal, this);
        return cached;
    }

    @Override
    public DossierMedical getDossierForPatient(Patient patient) {
        Optional<DossierMedical> existing = repository.findByPatientId(patient.getId());
        if (existing.isPresent()) {
            return existing.get();
        } else {
            // Create new
            DossierMedical dm = new DossierMedical();
            dm.setPatientId(patient.getId());
            dm.setDateCreation(LocalDateTime.now());
            dm.setNotesInitiales("Dossier créé automatiquement.");
            dm.setCabinetId(patient.getCabinetId() != null ? patient.getCabinetId() : 1L);
            repository.create(dm); // will set ID
            return dm;
        }
    }

    @Override
    public void saveDossier(DossierMedical dossier) {
        if (dossier.getId() == null) {
            repository.create(dossier);
        } else {
            repository.update(dossier);
        }
    }
}
