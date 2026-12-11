package scoala.model;

/**
 * Datele introduse in formularul "Adauga cursant", exact asa cum vin din interfata
 * (text brut). Validarea si conversia se fac in InscriereService.
 */
public record CerereInscriere(String numeUtilizator, String parola, String nume, String prenume,
                              String email, String telefon, String dataNastereText,
                              Serie serie, Categorie categorie, boolean fisaMedicala) {
}
