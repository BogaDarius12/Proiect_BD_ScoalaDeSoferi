package scoala.model;

/** Datele din formularul de inregistrare a unei plati (suma ramane text, se valideaza in service). */
public record CerereInregistrarePlata(DosarPlataRand dosar, String metoda, String sumaText) {
}
