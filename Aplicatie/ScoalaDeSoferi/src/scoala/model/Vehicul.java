package scoala.model;

/** Un rand din tabelul Vehicul (masinile apartin scolii). */
public record Vehicul(int id, String marca, String model, String nrInmatriculare,
                      String dataExpirareItp, String dataExpirareAsigurare) {

    /** Textul afisat in liste derulante. */
    @Override
    public String toString() {
        return marca + " " + model + " (" + nrInmatriculare + ")";
    }
}
