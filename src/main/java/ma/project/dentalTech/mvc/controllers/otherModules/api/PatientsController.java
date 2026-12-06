package ma.project.dentalTech.mvc.controllers.otherModules.api;

import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.JPanel;
import java.util.List;

public interface PatientsController {
    JPanel getView(UserPrincipal principal);

    List<Patient> getAllPatients(Long cabinetId);

    List<Patient> searchPatients(String keyword);

    void addPatient(Patient patient);

    void updatePatient(Patient patient);

    void deletePatient(Patient patient);
}
