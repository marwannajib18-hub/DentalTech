package ma.project.dentalTech.entities.enums;

public enum TitreNotification {
    EN_COURS("En cours"),
    URGENT("Urgent"),
    INFORMATION("Information"),
    RAPPEL("Rappel"),
    ALERTE("Alerte"),
    CONFIRMATION("Confirmation");

    private final String libelle;

    TitreNotification(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}