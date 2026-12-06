package ma.project.dentalTech.mvc.controllers.otherModules.api;

import javax.swing.*;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.entities.cabinet.CabinetMedical;

public interface CabinetsController {
    JPanel getView(UserPrincipal principal);

    java.util.List<CabinetMedical> getAllCabinets();

    void saveCabinet(CabinetMedical cabinet);

    void deleteCabinet(CabinetMedical cabinet);
}
