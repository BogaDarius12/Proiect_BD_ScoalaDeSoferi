package scoala.model;

/** Un dosar impreuna cu datele cursantului, pentru afisare in tabel. */
public record DosarRand(int idDosar, String cursant, String numeUtilizator, String codSerie,
                        String codCategorie, String status, boolean fisaMedicala,
                        String dataInscriere) {
}
