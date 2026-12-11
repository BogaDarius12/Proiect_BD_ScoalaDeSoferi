package scoala.model;

/** Un rand din tabelul Serie. */
public record Serie(int id, String codSerie, String dataStart, String dataFinalizare) {

    @Override
    public String toString() {
        return codSerie + " (start " + dataStart + ")";
    }
}
