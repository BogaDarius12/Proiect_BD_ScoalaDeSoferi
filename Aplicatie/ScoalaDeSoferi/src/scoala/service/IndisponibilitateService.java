package scoala.service;

import scoala.dao.IndisponibilitateDao;
import scoala.dao.SedintaPracticaDao;
import scoala.db.Database;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Marcarea si stergerea intervalelor de indisponibilitate. Aceeasi logica pentru cursant si
 * pentru instructor (parametrul pentruInstructor alege tipul proprietarului).
 */
public class IndisponibilitateService {

    private static final int MOTIV_MAX = 255;

    private final IndisponibilitateDao indisponibilitateDao = new IndisponibilitateDao();
    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();

    public void adauga(boolean pentruInstructor, int idProprietar, String dataText, String deLaText,
                       String panaLaText, String motiv) throws ValidareException, SQLException {
        // ---- 1. Validari ----
        LocalDate data = parseazaData(dataText);
        if (data.isBefore(LocalDate.now())) {
            throw new ValidareException("Data nu poate fi în trecut.");
        }
        LocalTime deLa = parseazaOra(deLaText, "Ora de început");
        LocalTime panaLa = parseazaOra(panaLaText, "Ora de sfârșit");
        if (!panaLa.isAfter(deLa)) {
            throw new ValidareException("Ora de sfârșit trebuie să fie după ora de început.");
        }
        String motivCurat = (motiv == null || motiv.isBlank()) ? null : motiv.trim();
        if (motivCurat != null && motivCurat.length() > MOTIV_MAX) {
            throw new ValidareException("Motivul este prea lung (maxim " + MOTIV_MAX + " de caractere).");
        }

        // ---- 2. Verificari in baza de date + inserare, intr-o singura tranzactie ----
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean suprapusa = pentruInstructor
                        ? indisponibilitateDao.existaPentruInstructor(conn, idProprietar, data, deLa, panaLa)
                        : indisponibilitateDao.existaPentruCursant(conn, idProprietar, data, deLa, panaLa);
                if (suprapusa) {
                    throw new ValidareException("Ai deja o indisponibilitate care se suprapune cu acest interval.");
                }

                // nu se poate marca indisponibil un interval in care exista deja o sedinta programata
                LocalDateTime start = LocalDateTime.of(data, deLa);
                LocalDateTime sfarsit = LocalDateTime.of(data, panaLa);
                boolean areSedinta = pentruInstructor
                        ? sedintaDao.existaSuprapunereInstructor(conn, idProprietar, start, sfarsit)
                        : sedintaDao.existaSuprapunereCursant(conn, idProprietar, start, sfarsit);
                if (areSedinta) {
                    throw new ValidareException("Ai deja o ședință programată în acest interval. Anuleaz-o mai întâi.");
                }

                if (pentruInstructor) {
                    indisponibilitateDao.insereazaPentruInstructor(conn, idProprietar, data, deLa, panaLa, motivCurat);
                } else {
                    indisponibilitateDao.insereazaPentruCursant(conn, idProprietar, data, deLa, panaLa, motivCurat);
                }
                conn.commit();
            } catch (ValidareException | SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void sterge(boolean pentruInstructor, int idProprietar, int idIndisponibilitate)
            throws ValidareException, SQLException {
        boolean sters = pentruInstructor
                ? indisponibilitateDao.stergePentruInstructor(idIndisponibilitate, idProprietar)
                : indisponibilitateDao.stergePentruCursant(idIndisponibilitate, idProprietar);
        if (!sters) {
            throw new ValidareException("Indisponibilitatea nu a fost găsită (poate a fost deja ștearsă).");
        }
    }

    private static LocalDate parseazaData(String text) throws ValidareException {
        try {
            return LocalDate.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidareException("Data trebuie să fie în formatul AAAA-LL-ZZ (ex: 2026-12-20).");
        }
    }

    private static LocalTime parseazaOra(String text, String denumire) throws ValidareException {
        try {
            return LocalTime.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidareException(denumire + " trebuie să fie în formatul HH:MM (ex: 14:30).");
        }
    }
}
