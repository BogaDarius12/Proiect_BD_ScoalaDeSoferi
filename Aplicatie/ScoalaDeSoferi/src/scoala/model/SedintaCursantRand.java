package scoala.model;

/** O sedinta practica vazuta din perspectiva cursantului. */
public record SedintaCursantRand(int idSedinta, String dataOra, int durataMinute, String instructor,
                                 String vehicul, String status, String calificativ, String observatii) {
}
