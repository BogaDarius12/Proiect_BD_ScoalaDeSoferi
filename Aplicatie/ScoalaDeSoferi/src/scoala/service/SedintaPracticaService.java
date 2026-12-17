package scoala.service;

import scoala.dao.DosarDao;
import scoala.dao.IndisponibilitateDao;
import scoala.dao.SedintaPracticaDao;
import scoala.db.Database;
import scoala.model.CerereSedintaPractica;
import scoala.model.DosarInfo;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Programarea sedintelor practice. Inainte de salvare se verifica, in ordine:
 * datele introduse, dosarul activ, apoi suprapunerile (instructor, vehicul, cursant)
 * si indisponibilitatile marcate de cursant si de instructor.
 */
public class SedintaPracticaService {

    private static final int DURATA_MIN = 10;
    private static final int DURATA_MAX = 240;

    private final DosarDao dosarDao = new DosarDao();
    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();
    private final IndisponibilitateDao indisponibilitateDao = new IndisponibilitateDao();

    public void programeaza(CerereSedintaPractica cerere) throws ValidareException, SQLException {
        // ---- 1. Validarea datelor din formular ----
        if (cerere.dosar() == null) {
            throw new ValidareException("Alege un cursant (dosar activ). Dacă lista e goală, nu există dosare active.");
        }
        if (cerere.instructor() == null) {
            throw new ValidareException("Alege un instructor.");
        }
        if (cerere.vehicul() == null) {
            throw new ValidareException("Alege un vehicul.");
        }
        LocalDate data = parseazaData(cerere.dataText());
        LocalTime ora = parseazaOra(cerere.oraText());
        int durata = parseazaDurata(cerere.durataText());

        LocalDateTime start = LocalDateTime.of(data, ora);
        LocalDateTime sfarsit = start.plusMinutes(durata);
        if (start.isBefore(LocalDateTime.now())) {
            throw new ValidareException("Ședința nu poate fi programată în trecut.");
        }
        if (!sfarsit.toLocalDate().equals(data)) {
            throw new ValidareException("Ședința trebuie să se încheie în aceeași zi (se termină la "
                    + sfarsit.toLocalTime() + " în ziua următoare).");
        }

        // ---- 2. Verificarile din baza de date si inserarea, intr-o singura tranzactie ----
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                DosarInfo dosar = dosarDao.gaseste(conn, cerere.dosar().idDosar())
                        .orElseThrow(() -> new ValidareException("Dosarul ales nu mai există."));
                if (!"activ".equals(dosar.status())) {
                    throw new ValidareException("Dosarul nu este activ (status: " + dosar.status() + ").");
                }

                int idInstructor = cerere.instructor().idInstructor();
                int idVehicul = cerere.vehicul().id();
                LocalTime oraStart = start.toLocalTime();
                LocalTime oraSfarsit = sfarsit.toLocalTime();

                if (sedintaDao.existaSuprapunereInstructor(conn, idInstructor, start, sfarsit)) {
                    throw new ValidareException("Instructorul " + cerere.instructor()
                            + " are deja o ședință în acest interval.");
                }
                if (sedintaDao.existaSuprapunereVehicul(conn, idVehicul, start, sfarsit)) {
                    throw new ValidareException("Vehiculul " + cerere.vehicul()
                            + " este deja folosit în acest interval.");
                }
                if (sedintaDao.existaSuprapunereCursant(conn, dosar.idCursant(), start, sfarsit)) {
                    throw new ValidareException("Cursantul " + cerere.dosar().cursant()
                            + " are deja o ședință în acest interval.");
                }
                if (indisponibilitateDao.existaPentruCursant(conn, dosar.idCursant(), data, oraStart, oraSfarsit)) {
                    throw new ValidareException("Cursantul " + cerere.dosar().cursant()
                            + " a marcat acest interval ca indisponibil.");
                }
                if (indisponibilitateDao.existaPentruInstructor(conn, idInstructor, data, oraStart, oraSfarsit)) {
                    throw new ValidareException("Instructorul " + cerere.instructor()
                            + " a marcat acest interval ca indisponibil.");
                }

                sedintaDao.insereaza(conn, cerere.dosar().idDosar(), idInstructor, idVehicul, start, durata);
                conn.commit();
            } catch (ValidareException | SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Anuleaza o sedinta programata (sedintele efectuate sau deja anulate nu se mai pot anula). */
    public void anuleaza(int idSedinta) throws ValidareException, SQLException {
        if (!sedintaDao.schimbaStatusDinProgramata(idSedinta, "anulata")) {
            throw new ValidareException("Doar ședințele cu statusul 'programata' pot fi anulate.");
        }
    }

    /** Marcheaza o sedinta programata ca efectuata. */
    public void marcheazaEfectuata(int idSedinta) throws ValidareException, SQLException {
        if (!sedintaDao.schimbaStatusDinProgramata(idSedinta, "efectuata")) {
            throw new ValidareException("Doar ședințele cu statusul 'programata' pot fi marcate ca efectuate.");
        }
    }

    private static LocalDate parseazaData(String text) throws ValidareException {
        try {
            return LocalDate.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidareException("Data trebuie să fie în formatul AAAA-LL-ZZ (ex: 2026-12-20).");
        }
    }

    private static LocalTime parseazaOra(String text) throws ValidareException {
        try {
            return LocalTime.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidareException("Ora trebuie să fie în formatul HH:MM (ex: 14:30).");
        }
    }

    private static int parseazaDurata(String text) throws ValidareException {
        try {
            int durata = Integer.parseInt(text == null ? "" : text.trim());
            if (durata < DURATA_MIN || durata > DURATA_MAX) {
                throw new ValidareException("Durata trebuie să fie între " + DURATA_MIN + " și "
                        + DURATA_MAX + " de minute.");
            }
            return durata;
        } catch (NumberFormatException e) {
            throw new ValidareException("Durata trebuie să fie un număr de minute (ex: 60).");
        }
    }
}
