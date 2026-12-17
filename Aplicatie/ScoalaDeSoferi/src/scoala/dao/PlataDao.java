package scoala.dao;

import scoala.db.Database;
import scoala.model.DosarPlataRand;
import scoala.model.PlataRand;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL pentru tabelul Plata (si calculul restului de plata pe dosar). */
public class PlataDao {

    /**
     * Toate dosarele, cu pretul categoriei, suma platita (SUM) si restul de plata.
     * LEFT JOIN: dosarele fara nicio plata apar cu suma platita 0.
     */
    public List<DosarPlataRand> listeazaDosareCuRest() throws SQLException {
        String sql = """
                SELECT d.id_dosar, c.nume, c.prenume, d.cod_categorie, d.status, ct.pret,
                       COALESCE(SUM(p.suma), 0) AS platit,
                       ct.pret - COALESCE(SUM(p.suma), 0) AS rest
                FROM Dosar_Inscriere d
                JOIN Cursant c    ON c.id_cursant = d.id_cursant
                JOIN Categorie ct ON ct.cod = d.cod_categorie
                LEFT JOIN Plata p ON p.id_dosar = d.id_dosar
                GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie, d.status, ct.pret
                ORDER BY d.id_dosar DESC
                """;
        List<DosarPlataRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new DosarPlataRand(
                        rs.getInt("id_dosar"),
                        rs.getString("nume") + " " + rs.getString("prenume"),
                        rs.getString("cod_categorie"),
                        rs.getString("status"),
                        rs.getBigDecimal("pret"),
                        rs.getBigDecimal("platit"),
                        rs.getBigDecimal("rest")));
            }
        }
        return rezultat;
    }

    /** Platile unui dosar, cele mai noi primele. */
    public List<PlataRand> listeazaPentruDosar(int idDosar) throws SQLException {
        String sql = """
                SELECT id_plata, DATE_FORMAT(data_plata, '%Y-%m-%d') AS data_plata, metoda_plata, suma
                FROM Plata
                WHERE id_dosar = ?
                ORDER BY data_plata DESC, id_plata DESC
                """;
        List<PlataRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(new PlataRand(
                            rs.getInt("id_plata"),
                            rs.getString("data_plata"),
                            rs.getString("metoda_plata"),
                            rs.getBigDecimal("suma")));
                }
            }
        }
        return rezultat;
    }

    /**
     * Blocheaza randul dosarului (SELECT ... FOR UPDATE) pana la sfarsitul tranzactiei si intoarce
     * statusul lui (gol daca dosarul nu exista). Doi administratori care platesc pe acelasi dosar
     * se asteapta unul pe altul, deci restul de plata nu poate fi depasit prin doua plati simultane.
     */
    public Optional<String> blocheazaDosar(Connection conn, int idDosar) throws SQLException {
        String sql = "SELECT status FROM Dosar_Inscriere WHERE id_dosar = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getString("status"));
                }
            }
        }
        return Optional.empty();
    }

    /** Restul de plata al dosarului = pretul categoriei - suma platilor (subinterogare cu SUM). */
    public BigDecimal restDePlata(Connection conn, int idDosar) throws SQLException {
        String sql = """
                SELECT ct.pret - COALESCE((SELECT SUM(p.suma) FROM Plata p WHERE p.id_dosar = d.id_dosar), 0) AS rest
                FROM Dosar_Inscriere d
                JOIN Categorie ct ON ct.cod = d.cod_categorie
                WHERE d.id_dosar = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("rest");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /** Insereaza o plata (data_plata ia valoarea implicita din baza: ziua curenta). */
    public void insereaza(Connection conn, int idDosar, String metoda, BigDecimal suma) throws SQLException {
        String sql = "INSERT INTO Plata (metoda_plata, suma, id_dosar) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, metoda);
            ps.setBigDecimal(2, suma);
            ps.setInt(3, idDosar);
            ps.executeUpdate();
        }
    }
}
