package scoala.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Citeste setarile din fisierul ".env" (linii de forma CHEIE=valoare) din folderul proiectului.
 * Daca o cheie lipseste din .env, se foloseste variabila de mediu a sistemului cu acelasi nume.
 * Java nu citeste .env singur, de aceea avem aceasta clasa mica.
 */
public final class Config {

    private static final Path FISIER_ENV = Path.of(".env");
    private static final Map<String, String> VALORI = new HashMap<>();

    static {
        incarcaFisier();
    }

    private Config() {
    }

    /** Valoarea unei chei sau valoarea implicita daca nu exista. */
    public static String optional(String cheie, String implicit) {
        String valoare = cauta(cheie);
        return valoare != null ? valoare : implicit;
    }

    /** Valoarea unei chei; daca lipseste, arunca o eroare cu instructiuni clare. */
    public static String obligatoriu(String cheie) {
        String valoare = cauta(cheie);
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalStateException("Lipseste setarea '" + cheie + "'.\n"
                    + "Copiaza fisierul .env.example ca .env (in folderul proiectului) si completeaza valorile.");
        }
        return valoare;
    }

    private static String cauta(String cheie) {
        String dinFisier = VALORI.get(cheie);
        return dinFisier != null ? dinFisier : System.getenv(cheie);
    }

    private static void incarcaFisier() {
        if (!Files.exists(FISIER_ENV)) {
            return; // fara .env raman variabilele de mediu
        }
        try {
            List<String> linii = Files.readAllLines(FISIER_ENV, StandardCharsets.UTF_8);
            for (String linie : linii) {
                String l = linie.trim();
                if (l.isEmpty() || l.startsWith("#") || !l.contains("=")) {
                    continue; // ignoram comentariile si liniile goale
                }
                int egal = l.indexOf('=');
                String cheie = l.substring(0, egal).trim();
                String valoare = l.substring(egal + 1).trim();
                // eliminam ghilimelele de la capete, daca exista
                if (valoare.length() >= 2 && (valoare.startsWith("\"") && valoare.endsWith("\"")
                        || valoare.startsWith("'") && valoare.endsWith("'"))) {
                    valoare = valoare.substring(1, valoare.length() - 1);
                }
                VALORI.put(cheie, valoare);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Nu am putut citi fisierul .env: " + e.getMessage(), e);
        }
    }
}
