package scoala.model;

/**
 * Datele din formularul "Programeaza sedinta", exact asa cum vin din interfata
 * (text brut pentru data, ora si durata). Validarea se face in SedintaPracticaService.
 */
public record CerereSedintaPractica(DosarOptiune dosar, InstructorRand instructor, Vehicul vehicul,
                                    String dataText, String oraText, String durataText) {
}
