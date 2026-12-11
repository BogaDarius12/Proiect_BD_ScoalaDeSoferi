package scoala.util;

/**
 * VARIANTA TEMPORARA: parolele sunt salvate in clar.
 * TODO: inlocuieste cu BCrypt (jbcrypt) inainte de predare.
 */
public final class Parole {

    private Parole() {
    }

    /** Momentan nu hash-uieste nimic, intoarce parola neschimbata. */
    public static String hash(String parolaInClar) {
        return parolaInClar;
    }

    /** Compara direct parola introdusa cu cea din baza de date. */
    public static boolean verifica(String parolaInClar, String hash) {
        return parolaInClar.equals(hash);
    }
}