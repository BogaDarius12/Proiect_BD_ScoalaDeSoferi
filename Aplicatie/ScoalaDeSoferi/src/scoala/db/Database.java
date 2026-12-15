package scoala.db;

import scoala.util.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singurul loc din aplicatie unde se creeaza conexiuni la baza de date (MySQL/MariaDB din XAMPP).
 * Setarile (host, port, nume baza, utilizator, parola) vin din fisierul .env.
 * Cheile externe sunt aplicate implicit de InnoDB, nu trebuie activate separat.
 */
public final class Database {

    private Database() {
        // clasa utilitara, nu se instantiaza
    }

    /** Deschide o conexiune noua. Apelantul o inchide (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        String host = Config.optional("DB_HOST", "localhost");
        String port = Config.optional("DB_PORT", "3306");
        String baza = Config.optional("DB_NAME", "scoala_soferi");
        String utilizator = Config.optional("DB_USER", "root");
        String parola = Config.optional("DB_PASSWORD", "");   // XAMPP: root fara parola

        String url = "jdbc:mariadb://" + host + ":" + port + "/" + baza;
        return DriverManager.getConnection(url, utilizator, parola);
    }

    /** Verifica la pornire ca serverul MySQL (XAMPP) ruleaza si ca baza de date exista. */
    public static void verificaConexiunea() throws SQLException {
        try (Connection conn = getConnection()) {
            // daca ajungem aici, conexiunea a reusit
        } catch (SQLException e) {
            throw new SQLException("Nu ma pot conecta la baza de date.\n"
                    + "Verifica daca MySQL este pornit in XAMPP si daca setarile din .env sunt corecte.\n"
                    + "Detalii: " + e.getMessage(), e);
        }
    }
}
