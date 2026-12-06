package ma.project.dentalTech.entities.enums;

public enum PrioriteNotification {
    BASSE("Basse"),
    NORMALE("Normale"),
    HAUTE("Haute"),
    CRITIQUE("Critique");

    private final String libelle;

    PrioriteNotification(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
