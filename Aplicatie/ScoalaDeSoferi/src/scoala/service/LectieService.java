package scoala.service;

import scoala.dao.SedintaPracticaDao;

import java.sql.SQLException;
import java.util.Arrays;

/** Incheierea unei lectii de catre instructor: calificativ + observatii (manevre exersate). */
public class LectieService {

    /** Calificativele permise (coloana calificativ are maxim 30 de caractere). */
    public static final String[] CALIFICATIVE = {"Foarte bine", "Bine", "Satisfăcător", "Nesatisfăcător"};
    private static final int OBSERVATII_MAX = 2000;

    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();

    public void finalizeaza(int idSedinta, int idInstructor, String calificativ, String observatii)
            throws ValidareException, SQLException {
        if (calificativ == null || !Arrays.asList(CALIFICATIVE).contains(calificativ)) {
            throw new ValidareException("Alege un calificativ.");
        }
        String obs = (observatii == null || observatii.isBlank()) ? null : observatii.trim();
        if (obs != null && obs.length() > OBSERVATII_MAX) {
            throw new ValidareException("Observațiile sunt prea lungi (maxim " + OBSERVATII_MAX + " de caractere).");
        }
        if (!sedintaDao.finalizeaza(idSedinta, idInstructor, calificativ, obs)) {
            throw new ValidareException("Ședința nu a fost găsită, a fost anulată sau nu îți aparține.");
        }
    }
}
