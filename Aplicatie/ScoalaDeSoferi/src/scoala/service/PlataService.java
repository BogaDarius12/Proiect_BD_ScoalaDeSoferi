package scoala.service;

import scoala.dao.PlataDao;
import scoala.db.Database;
import scoala.model.CerereInregistrarePlata;
import scoala.model.DosarInfo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class PlataService {

    public static final List<String> METODE = List.of("numerar", "card", "transfer bancar");
    public static final List<String> METODE_ONLINE = List.of("card", "transfer bancar");

    private final PlataDao plataDao = new PlataDao();

    public void inregistreaza(CerereInregistrarePlata cerere) throws ValidareException, SQLException {
        salveazaPlata(cerere, null, METODE);
    }

    public void inregistreazaPentruCursant(CerereInregistrarePlata cerere, int idCursant)
            throws ValidareException, SQLException {
        salveazaPlata(cerere, idCursant, METODE_ONLINE);
    }

    private void salveazaPlata(CerereInregistrarePlata cerere, Integer idCursant, List<String> metodePermise)
            throws ValidareException, SQLException {
        if (cerere.dosar() == null) {
            throw new ValidareException("Alege un dosar din tabel.");
        }
        if (cerere.metoda() == null || !metodePermise.contains(cerere.metoda())) {
            throw new ValidareException("Alege metoda de plată.");
        }
        BigDecimal suma = parseazaSuma(cerere.sumaText());
        int idDosar = cerere.dosar().idDosar();

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                DosarInfo dosar = plataDao.blocheazaDosarInfo(conn, idDosar)
                        .orElseThrow(() -> new ValidareException("Dosarul ales nu mai există."));
                if (idCursant != null && dosar.idCursant() != idCursant) {
                    throw new ValidareException("Nu poți înregistra plăți pe un dosar care nu îți aparține.");
                }
                if ("abandonat".equals(dosar.status())) {
                    throw new ValidareException("Dosarul este abandonat, nu se mai pot înregistra plăți.");
                }

                BigDecimal rest = plataDao.restDePlata(conn, idDosar);
                if (rest.signum() <= 0) {
                    throw new ValidareException("Dosarul este deja achitat integral.");
                }
                if (suma.compareTo(rest) > 0) {
                    throw new ValidareException("Suma introdusă (" + lei(suma) + ") depășește restul de plată ("
                            + lei(rest) + ").");
                }

                plataDao.insereaza(conn, idDosar, cerere.metoda(), suma);
                conn.commit();
            } catch (ValidareException | SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public static String lei(BigDecimal valoare) {
        return valoare.setScale(2, RoundingMode.HALF_UP).toPlainString() + " RON";
    }

    private static BigDecimal parseazaSuma(String text) throws ValidareException {
        String curat = text == null ? "" : text.trim().replace(',', '.');
        BigDecimal suma;
        try {
            suma = new BigDecimal(curat);
        } catch (NumberFormatException e) {
            throw new ValidareException("Suma trebuie să fie un număr (ex: 500 sau 250.50).");
        }
        if (suma.signum() <= 0) {
            throw new ValidareException("Suma trebuie să fie mai mare decât 0.");
        }
        if (suma.scale() > 2) {
            throw new ValidareException("Suma poate avea cel mult 2 zecimale.");
        }
        return suma;
    }
}
