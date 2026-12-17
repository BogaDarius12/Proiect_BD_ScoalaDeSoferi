package scoala.model;

/** O sedinta practica vazuta din perspectiva instructorului (program si istoric). */
public record SedintaInstructorRand(int idSedinta, String dataOra, int durataMinute, String cursant,
                                    String codCategorie, String vehicul, String status,
                                    String calificativ, String observatii) {
}
