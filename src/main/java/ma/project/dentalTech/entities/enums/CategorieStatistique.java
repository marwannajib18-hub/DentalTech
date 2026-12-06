package ma.project.dentalTech.entities.enums;

public enum CategorieStatistique {
    PATIENTS("Patients"),
    CONSULTATIONS("Consultations"),
    FINANCES("Finances"),
    RDV("Rendez-vous"),
    ACTES("Actes médicaux"),
    REVENUS("Revenus"),
    CHARGES("Charges"),
    MENSUEL("Mensuel"),
    ANNUEL("Annuel");

    private final String libelle;

    CategorieStatistique(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
