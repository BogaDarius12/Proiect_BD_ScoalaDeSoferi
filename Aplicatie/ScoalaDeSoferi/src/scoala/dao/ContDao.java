package scoala.dao;

import scoala.db.Database;
import scoala.model.Cont;
import scoala.model.Rol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * DAO (Data Access Object) pentru tabelul Cont: aici se afla tot SQL-ul
 * legat de conturi. Restul aplicatiei nu scrie SQL direct.
 */
public class ContDao {

    /** Cauta un cont dupa numele de utilizator (gol daca nu exista). */
    public Optional<Cont> gasesteDupaNumeUtilizator(String numeUtilizator) throws SQLException {
        String sql = "SELECT id_cont, nume_utilizator, parola, rol FROM Cont WHERE nume_utilizator = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numeUtilizator);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cont(
                            rs.getInt("id_cont"),
                            rs.getString("nume_utilizator"),
                            rs.getString("parola"),
                            Rol.dinDb(rs.getString("rol"))));
                }
            }
        }
        return Optional.empty();
    }

    /** Verifica daca exista cel putin un cont cu rolul dat. */
    public boolean existaCuRol(Rol rol) throws SQLException {
        String sql = "SELECT 1 FROM Cont WHERE rol = ? LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rol.valoareDb());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Insereaza un cont nou (conexiune proprie). Parola trebuie sa fie deja hash-uita. */
    public void insereaza(String numeUtilizator, String parolaHash, Rol rol) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            insereaza(conn, numeUtilizator, parolaHash, rol);
        }
    }

    /**
     * Insereaza un cont folosind o conexiune data (pentru tranzactii: cont + cursant + dosar
     * se salveaza impreuna). Intoarce id-ul generat.
     */
    public int insereaza(Connection conn, String numeUtilizator, String parolaHash, Rol rol)
            throws SQLException {
        String sql = "INSERT INTO Cont (nume_utilizator, parola, rol) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, numeUtilizator);
            ps.setString(2, parolaHash);
            ps.setString(3, rol.valoareDb());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
