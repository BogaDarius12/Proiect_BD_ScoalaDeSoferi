package scoala.service;

import scoala.dao.ContDao;
import scoala.dao.CursantDao;
import scoala.dao.DosarDao;
import scoala.db.Database;
import scoala.model.CerereInscriere;
import scoala.model.Rol;
import scoala.util.Parole;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;

/**
 * Inscrierea unui cursant nou: valideaza datele, apoi salveaza
 * cont + cursant + dosar intr-o SINGURA TRANZACTIE
 * (daca un pas esueaza, nu ramane nimic salvat pe jumatate).
 */
public class InscriereService {

    private final ContDao contDao = new ContDao();
    private final CursantDao cursantDao = new CursantDao();
    private final DosarDao dosarDao = new DosarDao();

    public void inscrieCursantNou(CerereInscriere cerere) throws ValidareException, SQLException {
        // ---- 1. Validari ----
        String utilizator = obligatoriu(cerere.numeUtilizator(), "Numele de utilizator");
        if (cerere.parola() == null || cerere.parola().isEmpty()) {
            throw new ValidareException("Parola este obligatorie.");
        }
        String nume = obligatoriu(cerere.nume(), "Numele");
        String prenume = obligatoriu(cerere.prenume(), "Prenumele");
        LocalDate dataNastere = parseazaData(cerere.dataNastereText());
        if (cerere.serie() == null) {
            throw new ValidareException("Nu există nicio serie în baza de date.");
        }
        if (cerere.categorie() == null) {
            throw new ValidareException("Nu există nicio categorie în baza de date.");
        }

        // varsta minima a categoriei (regula este verificata aici, nu in baza de date)
        int varsta = Period.between(dataNastere, LocalDate.now()).getYears();
        if (varsta < cerere.categorie().varstaMinima()) {
            throw new ValidareException("Categoria " + cerere.categorie().cod()
                    + " cere minim " + cerere.categorie().varstaMinima()
                    + " ani (cursantul are " + varsta + ").");
        }
        if (contDao.gasesteDupaNumeUtilizator(utilizator).isPresent()) {
            throw new ValidareException("Există deja un cont cu numele de utilizator '" + utilizator + "'.");
        }

        // email/telefon goale => NULL (un UNIQUE pe email nu accepta doua texte goale)
        String email = golInNull(cerere.email());
        String telefon = golInNull(cerere.telefon());

        // ---- 2. Tranzactia ----
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idCont = contDao.insereaza(conn, utilizator, Parole.hash(cerere.parola()), Rol.CURSANT);
                int idCursant = cursantDao.insereaza(conn, nume, prenume, email, dataNastere, telefon, idCont);
                dosarDao.insereaza(conn, idCursant, cerere.serie().id(),
                        cerere.categorie().cod(), cerere.fisaMedicala());
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                if (e.getErrorCode() == 1062 && e.getMessage() != null && e.getMessage().contains("'email'")) {
                    throw new ValidareException("Există deja un cursant cu acest email.");
                }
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

    private static LocalDate parseazaData(String text) throws ValidareException {
        try {
            LocalDate data = LocalDate.parse(text == null ? "" : text.trim()); // format ISO
            if (data.isAfter(LocalDate.now())) {
                throw new ValidareException("Data nașterii nu poate fi în viitor.");
            }
            return data;
        } catch (DateTimeParseException e) {
            throw new ValidareException("Data nașterii trebuie să fie în formatul AAAA-LL-ZZ (ex: 2005-03-21).");
        }
    }
}
