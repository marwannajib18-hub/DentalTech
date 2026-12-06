package ma.project.dentalTech.mvc.controllers.otherModules.api;

import javax.swing.*;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;

public interface UsersController {
    javax.swing.JComponent getView(UserPrincipal principal);

    java.util.List<ma.project.dentalTech.entities.users.Utilisateur> getAllUsers(Long cabinetId);

    java.util.List<ma.project.dentalTech.entities.cabinet.CabinetMedical> getAllCabinets();

    void saveUser(ma.project.dentalTech.entities.users.Utilisateur user);

    void updateUser(ma.project.dentalTech.entities.users.Utilisateur user);

    void deleteUser(ma.project.dentalTech.entities.users.Utilisateur user);
}
