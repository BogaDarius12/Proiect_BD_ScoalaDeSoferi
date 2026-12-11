package scoala.db;

import org.sqlite.SQLiteConfig;
import scoala.util.Config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singurul loc din aplicatie unde se creeaza conexiuni la SQLite.
 * Fiecare conexiune are PRAGMA foreign_keys = ON (setat prin SQLiteConfig).
 * Calea bazei de date vine din .env (cheia DB_PATH).
 */
public final class Database {

    private Database() {
        // clasa utilitara, nu se instantiaza
    }

    /** Calea fisierului bazei de date (din .env, implicit ScoalaDeSoferiDB). */
    private static String cale() {
        return Config.optional("DB_PATH", "ScoalaDeSoferiDB");
    }

    /** Deschide o conexiune noua. Apelantul o inchide (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true); // echivalent cu PRAGMA foreign_keys = ON
        return DriverManager.getConnection("jdbc:sqlite:" + cale(), config.toProperties());
    }

    /**
     * SQLite creeaza in tacere un fisier gol daca nu il gaseste,
     * asa ca verificam explicit ca baza de date exista.
     */
    public static void verificaFisier() {
        Path cale = Path.of(cale()).toAbsolutePath();
        if (!Files.exists(cale)) {
            throw new IllegalStateException("Nu am gasit baza de date la:\n" + cale
                    + "\n(calea se poate schimba prin DB_PATH in fisierul .env)");
        }
    }
}
