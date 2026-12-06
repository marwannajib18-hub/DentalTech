package ma.project.dentalTech.entities.enums;

public enum TypeNotification {
    RDV("Rendez-vous"),
    PAIEMENT("Paiement"),
    RAPPEL("Rappel"),
    CONSULTATION("Consultation"),
    URGENCE("Urgence"),
    INFORMATION("Information"),
    SYSTEME("Système");

    private final String libelle;

    TypeNotification(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
