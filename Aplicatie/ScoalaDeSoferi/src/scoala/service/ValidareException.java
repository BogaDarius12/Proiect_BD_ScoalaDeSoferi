package scoala.service;

/** Eroare de validare a datelor introduse (mesajul este afisat direct utilizatorului). */
public class ValidareException extends Exception {
    public ValidareException(String mesaj) {
        super(mesaj);
    }
}
