package scoala.model;

public record ExamenRand(int idExamen, int idDosar, String cursant, String codCategorie,
                         String codSerie, String tipExamen, String dataExamen, String rezultat) {
}
