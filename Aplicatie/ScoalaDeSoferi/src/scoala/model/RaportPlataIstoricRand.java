package scoala.model;

import java.math.BigDecimal;

public record RaportPlataIstoricRand(int idPlata, int idDosar, String dataPlata, String cursant,
                                     String codSerie, String codCategorie, String metoda, BigDecimal suma) {
}
