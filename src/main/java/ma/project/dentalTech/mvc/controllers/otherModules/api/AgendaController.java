package ma.project.dentalTech.mvc.controllers.otherModules.api;

import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

public interface AgendaController {

    JComponent getView(UserPrincipal principal);

    List<RDV> getRdvsByDate(LocalDate date, Long cabinetId);

    List<RDV> getRdvsByMedecin(Long medecinId);

    void createRdv(RDV rdv, Runnable onSuccess);

    void updateRdv(RDV rdv, Runnable onSuccess);

    void deleteRdv(Long rdvId, Runnable onSuccess);

    void updateRdvStatus(Long rdvId, ma.project.dentalTech.entities.enums.StatutRDV status, Runnable onSuccess);
}
