package scoala.service;

import scoala.dao.ContDao;
import scoala.dao.InstructorDao;
import scoala.db.Database;
import scoala.model.CerereInstructor;
import scoala.model.Rol;
import scoala.util.Parole;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Adaugarea unui instructor nou: valideaza datele, apoi salveaza
 * cont + instructor intr-o SINGURA TRANZACTIE.
 */
public class InstructorService {

    private final ContDao contDao = new ContDao();
    private final InstructorDao instructorDao = new InstructorDao();

    public void adaugaInstructor(CerereInstructor cerere) throws ValidareException, SQLException {
        // ---- 1. Validari ----
        String utilizator = obligatoriu(cerere.numeUtilizator(), "Numele de utilizator");
        if (cerere.parola() == null || cerere.parola().isEmpty()) {
            throw new ValidareException("Parola este obligatorie.");
        }
        String nume = obligatoriu(cerere.nume(), "Numele");
        String prenume = obligatoriu(cerere.prenume(), "Prenumele");
        String atestat = golInNull(cerere.atestat());

        if (contDao.gasesteDupaNumeUtilizator(utilizator).isPresent()) {
            throw new ValidareException("Există deja un cont cu numele de utilizator '" + utilizator + "'.");
        }

        // ---- 2. Tranzactia ----
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idCont = contDao.insereaza(conn, utilizator, Parole.hash(cerere.parola()), Rol.INSTRUCTOR);
                instructorDao.insereaza(conn, nume, prenume, atestat, idCont);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static String obligatoriu(String valoare, String denumire) throws ValidareException {
        if (valoare == null || valoare.isBlank()) {
            throw new ValidareException(denumire + " este obligatoriu.");
        }
        return valoare.trim();
    }

    private static String golInNull(String valoare) {
        return (valoare == null || valoare.isBlank()) ? null : valoare.trim();
    }
}
