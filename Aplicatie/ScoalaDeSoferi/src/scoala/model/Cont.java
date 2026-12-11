package scoala.model;

/** Un rand din tabelul Cont. Record = clasa imutabila cu getteri generati automat. */
public record Cont(int id, String numeUtilizator, String parolaHash, Rol rol) {
}
