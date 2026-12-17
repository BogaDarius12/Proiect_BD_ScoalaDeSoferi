package scoala.model;

/** O sedinta practica cu toate datele necesare afisarii in tabel. */
public record SedintaPracticaRand(int idSedinta, String dataOra, int durataMinute, String cursant,
                                  String codCategorie, String instructor, String vehicul,
                                  String status, String calificativ) {
}
