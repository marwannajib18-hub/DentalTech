package ma.project.dentalTech.entities.users;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import ma.project.dentalTech.entities.agenda.AgendaMedecin;

public class Medecin extends Staff {

    // Removed shadowed: id, nom, prenom, adresse, email, telephone

    private LocalDateTime dateCreation;
    private String specialite;
    private String agendaMensuel;
    private List<AgendaMedecin> agendas;

    public Medecin() {
        super();
        this.agendas = new ArrayList<>();
    }

    // Bridge telephone to tel (Utilisateur)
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

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getAgendaMensuel() {
        return agendaMensuel;
    }

    public void setAgendaMensuel(String agendaMensuel) {
        this.agendaMensuel = agendaMensuel;
    }

    public List<AgendaMedecin> getAgendas() {
        return agendas;
    }

    public void setAgendas(List<AgendaMedecin> agendas) {
        this.agendas = agendas;
    }

    public void addAgenda(AgendaMedecin agenda) {
        this.agendas.add(agenda);
    }
}