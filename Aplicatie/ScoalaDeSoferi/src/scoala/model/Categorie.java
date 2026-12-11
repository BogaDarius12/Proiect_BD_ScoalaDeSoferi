package scoala.model;

/** Un rand din tabelul Categorie (A1, B, C...). */
public record Categorie(String cod, String descriere, int varstaMinima, double pret) {

    /** Textul afisat in liste derulante (JComboBox). */
    @Override
    public String toString() {
        String desc = (descriere == null || descriere.isBlank()) ? "" : " - " + descriere;
        return cod + desc + " (" + String.format("%.2f", pret) + " RON)";
    }
}
