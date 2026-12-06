package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import lombok.RequiredArgsConstructor;
import ma.project.dentalTech.mvc.controllers.otherModules.api.UsersController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.otherPages.UsersPanel;

@RequiredArgsConstructor
public class UsersControllerImpl implements UsersController {

    private javax.swing.JComponent cached;

    @Override
    public javax.swing.JComponent getView(UserPrincipal principal) {
        if (cached == null)
            cached = new UsersPanel(principal, this);
        return cached;
    }

    @Override
    public java.util.List<ma.project.dentalTech.entities.users.Utilisateur> getAllUsers(Long cabinetId) {
        return ma.project.dentalTech.configuration.ApplicationContext.getInstance()
                .utilisateurRepository().findAllByCabinetId(cabinetId);
    }

    @Override
    public java.util.List<ma.project.dentalTech.entities.cabinet.CabinetMedical> getAllCabinets() {
        return ma.project.dentalTech.configuration.ApplicationContext.getInstance()
                .cabinetMedicalRepository().findAll();
    }

    @Override
    public void saveUser(ma.project.dentalTech.entities.users.Utilisateur user) {
        ma.project.dentalTech.configuration.ApplicationContext.getInstance()
                .utilisateurRepository().save(user);
    }

    @Override
    public void updateUser(ma.project.dentalTech.entities.users.Utilisateur user) {
        ma.project.dentalTech.configuration.ApplicationContext.getInstance()
                .utilisateurRepository().update(user);
    }

    @Override
    public void deleteUser(ma.project.dentalTech.entities.users.Utilisateur user) {
        if (user == null)
            return;
        var context = ma.project.dentalTech.configuration.ApplicationContext.getInstance();

        // Safe delete by type to avoid ID collision issues in Composite Repo
        if (user instanceof ma.project.dentalTech.entities.users.Admin) {
            context.adminRepository().delete(user.getId());
        } else if (user instanceof ma.project.dentalTech.entities.users.Medecin) {
            context.medecinRepository().delete(user.getId());
        } else if (user instanceof ma.project.dentalTech.entities.users.Secretaire) {
            context.secretaireRepository().delete(user.getId());
        } else if (user instanceof ma.project.dentalTech.entities.users.Staff) {
            context.staffRepository().delete(user.getId());
        } else {
            System.err.println("⚠️ Type utilisateur inconnu pour suppression : " + user.getClass().getName());
        }
    }
}
