package scoala.service;

import scoala.dao.SalaDao;
import scoala.dao.SedintaTeoreticaDao;
import scoala.dao.SerieDao;
import scoala.db.Database;
import scoala.model.CerereSedintaTeoretica;
import scoala.model.Sala;
import scoala.model.Serie;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class SedintaTeoreticaService {

    private static final int TEMA_MAX = 150;
    private static final int DURATA_MIN = 10;
    private static final int DURATA_MAX = 240;

    private final SerieDao serieDao = new SerieDao();
    private final SalaDao salaDao = new SalaDao();
    private final SedintaTeoreticaDao sedintaDao = new SedintaTeoreticaDao();

    public void programeaza(CerereSedintaTeoretica cerere) throws ValidareException, SQLException {
        if (cerere.serie() == null) {
            throw new ValidareException("Alege o serie.");
        }
        if (cerere.sala() == null) {
            throw new ValidareException("Alege o sală.");
        }
        String tema = cerere.tema() == null ? "" : cerere.tema().trim();
        if (tema.isEmpty()) {
            throw new ValidareException("Tema este obligatorie.");
        }
        if (tema.length() > TEMA_MAX) {
            throw new ValidareException("Tema este prea lungă (maxim " + TEMA_MAX + " de caractere).");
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

        int idSerie = cerere.serie().id();
        int idSala = cerere.sala().id();

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Serie serie = serieDao.blocheaza(conn, idSerie)
                        .orElseThrow(() -> new ValidareException("Seria aleasă nu mai există."));
                LocalDate dataStart = LocalDate.parse(serie.dataStart());
                if (data.isBefore(dataStart)) {
                    throw new ValidareException("Data ședinței nu poate fi înainte de începerea seriei ("
                            + serie.dataStart() + ").");
                }
                if (serie.dataFinalizare() != null && !serie.dataFinalizare().isBlank()) {
                    LocalDate dataFinalizare = LocalDate.parse(serie.dataFinalizare());
                    if (data.isAfter(dataFinalizare)) {
                        throw new ValidareException("Data ședinței nu poate fi după finalizarea seriei ("
                                + serie.dataFinalizare() + ").");
                    }
                }

                Sala sala = salaDao.blocheaza(conn, idSala)
                        .orElseThrow(() -> new ValidareException("Sala aleasă nu mai există."));

                int cursantiActivi = sedintaDao.numaraCursantiActiviInSerie(conn, idSerie);
                if (cursantiActivi > sala.capacitate()) {
                    throw new ValidareException("Sala " + sala.denumire() + " are capacitatea de "
                            + sala.capacitate() + " locuri, dar seria are "
                            + cursantiActivi + " cursanți activi.");
                }

                if (sedintaDao.existaSuprapunereSala(conn, idSala, start, sfarsit)) {
                    throw new ValidareException("Sala " + sala.denumire()
                            + " este deja ocupată în acest interval.");
                }
                if (sedintaDao.existaSuprapunereSerie(conn, idSerie, start, sfarsit)) {
                    throw new ValidareException("Seria " + serie.codSerie()
                            + " are deja o ședință teoretică în acest interval.");
                }

                sedintaDao.insereaza(conn, idSerie, idSala, tema, start, durata);
                conn.commit();
            } catch (ValidareException | SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void sterge(int idSedinta) throws ValidareException, SQLException {
        if (!sedintaDao.sterge(idSedinta)) {
            throw new ValidareException("Ședința teoretică nu a fost găsită (poate a fost deja ștearsă).");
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
            throw new ValidareException("Ora trebuie să fie în formatul HH:MM (ex: 18:00).");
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
            throw new ValidareException("Durata trebuie să fie un număr de minute (ex: 90).");
        }
    }
}
