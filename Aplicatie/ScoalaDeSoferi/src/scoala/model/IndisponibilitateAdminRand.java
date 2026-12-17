package scoala.model;

/** O indisponibilitate impreuna cu persoana careia ii apartine (vedere pentru administrator). */
public record IndisponibilitateAdminRand(int id, String data, String deLa, String panaLa, String motiv,
                                         boolean instructor, int idProprietar, String persoana) {
}
