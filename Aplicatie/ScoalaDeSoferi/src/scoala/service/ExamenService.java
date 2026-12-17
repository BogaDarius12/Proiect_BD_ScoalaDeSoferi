package scoala.service;

import scoala.dao.ExamenDao;
import scoala.db.Database;
import scoala.model.DosarInfo;
import scoala.model.DosarOptiune;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ExamenService {

    public static final String TIP_TEORETIC = "teoretic";
    public static final String TIP_PRACTIC = "practic";
    public static final List<String> TIPURI_EXAMEN = List.of(TIP_TEORETIC, TIP_PRACTIC);

    public static final String REZULTAT_ADMIS = "admis";
    public static final List<String> REZULTATE = List.of(REZULTAT_ADMIS, "respins", "absent");

    public static final int MIN_SEDINTE_PRACTICE = 10;

    private final ExamenDao examenDao = new ExamenDao();

    public static String etichetaTip(String tip) {
        if (TIP_TEORETIC.equals(tip)) {
            return "Teoretic (sală)";
        }
        if (TIP_PRACTIC.equals(tip)) {
            return "Practic (oraș)";
        }
        return tip == null ? "" : tip;
    }

    public void programeaza(DosarOptiune dosar, String tipExamen, String dataText)
            throws ValidareException, SQLException {
        if (dosar == null) {
            throw new ValidareException("Selectează un dosar.");
        }
        if (tipExamen == null || !TIPURI_EXAMEN.contains(tipExamen)) {
            throw new ValidareException("Selectează tipul examenului.");
        }
        LocalDate dataExamen;
        try {
            dataExamen = LocalDate.parse(dataText == null ? "" : dataText.trim());
        } catch (DateTimeParseException e) {
            throw new ValidareException("Data trebuie să fie în formatul AAAA-LL-ZZ.");
        }
        if (dataExamen.isBefore(LocalDate.now())) {
            throw new ValidareException("Data examenului nu poate fi în trecut.");
        }

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                DosarInfo info = examenDao.blocheazaDosar(conn, dosar.idDosar())
                        .orElseThrow(() -> new ValidareException("Dosarul selectat nu mai există."));
                if (!"activ".equals(info.status())) {
                    throw new ValidareException("Examenul se poate programa doar pentru un dosar activ.");
                }

                int efectuate = examenDao.numaraSedinteEfectuate(conn, dosar.idDosar());
                if (efectuate < MIN_SEDINTE_PRACTICE) {
                    throw new ValidareException("Dosarul are doar " + efectuate + " ședințe practice efectuate. "
                            + "Sunt necesare minimum " + MIN_SEDINTE_PRACTICE + ".");
                }

                if (TIP_PRACTIC.equals(tipExamen)
                        && !examenDao.areExamenCuRezultat(conn, dosar.idDosar(), TIP_TEORETIC, REZULTAT_ADMIS)) {
                    throw new ValidareException("Nu poți programa examenul practic (oraș) înainte ca "
                            + "examenul teoretic (sală) să fie promovat (" + REZULTAT_ADMIS + ") pe acest dosar.");
                }

                if (examenDao.areExamenCuRezultat(conn, dosar.idDosar(), tipExamen, REZULTAT_ADMIS)) {
                    throw new ValidareException("Acest dosar are deja examenul "
                            + etichetaTip(tipExamen).toLowerCase() + " promovat (" + REZULTAT_ADMIS + ").");
                }

                if (examenDao.areExamenFaraRezultat(conn, dosar.idDosar(), tipExamen)) {
                    throw new ValidareException("Există deja un examen "
                            + etichetaTip(tipExamen).toLowerCase() + " programat fără rezultat pentru acest dosar.");
                }

                examenDao.insereaza(conn, dosar.idDosar(), tipExamen, dataExamen);
                conn.commit();
            } catch (ValidareException | SQLException e) {
                rollbackQuiet(conn);
                throw e;
            }
        }
    }

    public void noteazaRezultat(int idExamen, String rezultat) throws ValidareException, SQLException {
        if (rezultat == null || !REZULTATE.contains(rezultat)) {
            throw new ValidareException("Selectează un rezultat valid.");
        }

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ExamenDao.ExamenStare stare = examenDao.blocheazaExamen(conn, idExamen)
                        .orElseThrow(() -> new ValidareException("Examenul selectat nu mai există."));
                if (stare.rezultat() != null) {
                    throw new ValidareException("Acest examen are deja un rezultat înregistrat.");
                }
                examenDao.actualizeazaRezultat(conn, idExamen, rezultat);
                conn.commit();
            } catch (ValidareException | SQLException e) {
                rollbackQuiet(conn);
                throw e;
            }
        }
    }

    public void anuleazaProgramare(int idExamen) throws ValidareException, SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int sterse = examenDao.stergeProgramare(conn, idExamen);
                if (sterse == 0) {
                    throw new ValidareException("Examenul nu există sau are deja un rezultat înregistrat.");
                }
                conn.commit();
            } catch (ValidareException | SQLException e) {
                rollbackQuiet(conn);
                throw e;
            }
        }
    }

    private void rollbackQuiet(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignorata) {
        }
    }
}
