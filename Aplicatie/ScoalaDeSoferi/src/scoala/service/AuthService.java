package scoala.service;

import scoala.dao.ContDao;
import scoala.model.Cont;
import scoala.model.Rol;
import scoala.util.Config;
import scoala.util.Parole;

import java.sql.SQLException;
import java.util.Optional;

/** Logica de autentificare. Interfata (ui) vorbeste cu acest serviciu, nu direct cu baza de date. */
public class AuthService {

    private final ContDao contDao = new ContDao();

    /**
     * Intoarce contul daca datele sunt corecte, altfel gol.
     * Nu spunem daca gresita e parola sau utilizatorul (nu dam indicii).
     */
    public Optional<Cont> autentifica(String numeUtilizator, String parola) throws SQLException {
        if (numeUtilizator == null || numeUtilizator.isBlank() || parola == null || parola.isEmpty()) {
            return Optional.empty();
        }
        Optional<Cont> cont = contDao.gasesteDupaNumeUtilizator(numeUtilizator.trim());
        if (cont.isPresent() && Parole.verifica(parola, cont.get().parolaHash())) {
            return cont;
        }
        return Optional.empty();
    }

    /**
     * La prima rulare baza de date nu are niciun cont, deci nimeni nu s-ar putea loga.
     * Cream administratorul cu datele din .env (ADMIN_USER / ADMIN_PASSWORD).
     * Dupa ce exista un administrator, aceste setari nu mai sunt necesare.
     */
    public void asiguraAdminImplicit() throws SQLException {
        if (!contDao.existaCuRol(Rol.ADMINISTRATOR)) {
            String utilizator = Config.obligatoriu("ADMIN_USER");
            String parola = Config.obligatoriu("ADMIN_PASSWORD");
            contDao.insereaza(utilizator, Parole.hash(parola), Rol.ADMINISTRATOR);
            System.out.println("Cont administrator creat: " + utilizator);
        }
    }
}
