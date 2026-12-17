package scoala.service;

import scoala.dao.PlataDao;
import scoala.db.Database;
import scoala.model.CerereInregistrarePlata;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Inregistrarea platilor. Regula principala: suma unei plati nu poate depasi restul de plata
 * al dosarului (pretul categoriei minus platile anterioare). Verificarea si inserarea se fac
 * intr-o singura tranzactie, cu randul dosarului blocat.
 */
public class PlataService {

    /** Metodele de plata acceptate (se afiseaza in lista derulanta si se salveaza ca text). */
    public static final List<String> METODE = List.of("numerar", "card", "transfer bancar");

    private final PlataDao plataDao = new PlataDao();

    public void inregistreaza(CerereInregistrarePlata cerere) throws ValidareException, SQLException {
        // ---- 1. Validarea datelor din formular ----
        if (cerere.dosar() == null) {
            throw new ValidareException("Alege un dosar din tabel.");
        }
        if (cerere.metoda() == null || !METODE.contains(cerere.metoda())) {
            throw new ValidareException("Alege metoda de plată.");
        }
        BigDecimal suma = parseazaSuma(cerere.sumaText());
        int idDosar = cerere.dosar().idDosar();

        // ---- 2. Verificarile din baza de date si inserarea, intr-o singura tranzactie ----
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String status = plataDao.blocheazaDosar(conn, idDosar)
                        .orElseThrow(() -> new ValidareException("Dosarul ales nu mai există."));
                if ("abandonat".equals(status)) {
                    throw new ValidareException("Dosarul este abandonat, nu se mai pot înregistra plăți.");
                }

                // restul se citeste dupa blocarea dosarului, deci include si platile abia comise de altcineva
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

    /** Formateaza o suma pentru mesaje si tabele: doua zecimale, punct zecimal, fara notatie stiintifica. */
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
