package scoala.model;

import java.math.BigDecimal;

/** O plata inregistrata pentru un dosar, pentru afisare in tabel. */
public record PlataRand(int idPlata, String dataPlata, String metoda, BigDecimal suma) {
}
