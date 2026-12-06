package ma.project.dentalTech.repository.modules.users.api;

import ma.project.dentalTech.entities.users.Medecin;

import java.util.List;

public interface MedecinRepository extends UtilisateurRepository<Medecin> {

    List<Medecin> findBySpecialite(String specialite);

}
