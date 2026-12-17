package scoala.model;

/** Un dosar activ, afisat intr-o lista derulanta: cursant + categorie + serie. */
public record DosarOptiune(int idDosar, String cursant, String codCategorie, String codSerie) {

    @Override
    public String toString() {
        return cursant + " - " + codCategorie + " (serie " + codSerie + ")";
    }
}
