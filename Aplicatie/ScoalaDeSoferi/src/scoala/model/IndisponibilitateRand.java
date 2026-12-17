package scoala.model;

/** Un interval de indisponibilitate (data, de la ora, pana la ora, motiv). */
public record IndisponibilitateRand(int id, String data, String deLa, String panaLa, String motiv) {
}
