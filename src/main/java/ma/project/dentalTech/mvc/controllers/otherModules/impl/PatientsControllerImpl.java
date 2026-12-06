package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import javax.swing.JPanel;

import lombok.RequiredArgsConstructor;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.controllers.otherModules.api.PatientsController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.otherPages.PatientsPanel;
import ma.project.dentalTech.repository.modules.patient.api.PatientRepository;

import java.util.List;

@RequiredArgsConstructor
public class PatientsControllerImpl implements PatientsController {

    private final PatientRepository patientRepository;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) {
            cached = new PatientsPanel(principal, this);
        }
        return cached;
    }

    @Override
    public List<Patient> getAllPatients(Long cabinetId) {
        if (cabinetId == null) {
            return patientRepository.findAll();
        }
        return patientRepository.findAllByCabinetId(cabinetId);
    }

    @Override
    public List<Patient> searchPatients(String keyword) {
        return patientRepository.findByNom(keyword);
    }

    @Override
    public void addPatient(Patient patient) {
        patientRepository.save(patient);
    }

    @Override
    public void updatePatient(Patient patient) {
        patientRepository.update(patient);
    }

    @Override
    public void deletePatient(Patient patient) {
        patientRepository.delete(patient.getId());
    }
}
