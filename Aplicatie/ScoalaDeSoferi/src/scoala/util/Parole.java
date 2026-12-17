package scoala.util;

import org.mindrot.jbcrypt.BCrypt;

/** Hash-uirea si verificarea parolelor cu BCrypt (parolele nu se salveaza niciodata in clar). */
public final class Parole {

    private Parole() {
    }

    /** Intoarce hash-ul BCrypt (include sarea generata aleator). */
    public static String hash(String parolaInClar) {
        return BCrypt.hashpw(parolaInClar, BCrypt.gensalt(10));
    }

    /** Compara parola introdusa cu hash-ul din baza de date. */
    public static boolean verifica(String parolaInClar, String hash) {
        try {
            return BCrypt.checkpw(parolaInClar, hash);
        } catch (IllegalArgumentException e) {
            // valoarea din baza de date nu este un hash BCrypt valid
            return false;
        }
    }
}
