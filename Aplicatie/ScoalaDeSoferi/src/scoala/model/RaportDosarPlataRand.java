package scoala.model;

import java.math.BigDecimal;

public record RaportDosarPlataRand(int idDosar, String cursant, String codSerie, String codCategorie,
                                   String status, BigDecimal pret, BigDecimal platit, BigDecimal rest) {
}
