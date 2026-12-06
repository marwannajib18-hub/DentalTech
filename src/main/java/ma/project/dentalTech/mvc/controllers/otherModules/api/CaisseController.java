package ma.project.dentalTech.mvc.controllers.otherModules.api;

import ma.project.dentalTech.entities.cabinet.Charges;
import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.JPanel;
import java.util.List;

public interface CaisseController {
    JPanel getView(UserPrincipal principal);

    List<Charges> getAllCharges(Long cabinetId);

    List<Revenues> getAllRevenues(Long cabinetId);

    void addCharge(Charges charge);

    void addRevenue(Revenues revenue);

    void updateCharge(Charges charge);

    void updateRevenue(Revenues revenue);

    void deleteCharge(Charges charge);

    void deleteRevenue(Revenues revenue);
}
