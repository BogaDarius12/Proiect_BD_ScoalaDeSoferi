package scoala.model;

import java.math.BigDecimal;

/**
 * Situatia platilor pentru un dosar: pretul categoriei, cat s-a platit pana acum si restul.
 * Sumele sunt BigDecimal (bani), nu double, ca sa nu apara erori de rotunjire.
 */
public record DosarPlataRand(int idDosar, String cursant, String codCategorie, String status,
                             BigDecimal pret, BigDecimal platit, BigDecimal rest) {
}
