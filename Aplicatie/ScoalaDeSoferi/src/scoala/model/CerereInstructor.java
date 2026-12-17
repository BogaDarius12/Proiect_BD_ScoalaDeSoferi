package scoala.model;

/**
 * Datele introduse in formularul "Adauga instructor", exact asa cum vin din interfata
 * (text brut). Validarea se face in InstructorService.
 */
public record CerereInstructor(String numeUtilizator, String parola, String nume,
                               String prenume, String atestat) {
}
