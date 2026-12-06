package ma.project.dentalTech.entities.users;

import java.time.LocalDateTime;
import ma.project.dentalTech.entities.enums.Sexe;

public class Secretaire extends Staff {

    // Removed shadowed fields: id, nom, prenom, adresse, email, telephone,
    // dateCreation, sexe
    // id, nom, prenom, adresse, email, sexe are in Utilisateur.
    // telephone -> map to tel.

    private LocalDateTime dateCreation;
    private String numCNSS;
    private Double commission;

    public Secretaire() {
        super();
    }

    // Bridge telephone to tel (Utilisateur field)
    public String getTelephone() {
        return getTel();
    }

    public void setTelephone(String telephone) {
        setTel(telephone);
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getNumCNSS() {
        return numCNSS;
    }

    public void setNumCNSS(String numCNSS) {
        this.numCNSS = numCNSS;
    }

    public Double getCommission() {
        return commission;
    }

    public void setCommission(Double commission) {
        this.commission = commission;
    }
}