package scoala.dao;

import scoala.db.Database;
import scoala.model.DosarInfo;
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

public class PlataDao {

    public List<DosarPlataRand> listeazaDosareCuRest() throws SQLException {
        String sql = """
                SELECT d.id_dosar, c.nume, c.prenume, d.cod_categorie, d.status, ct.pret,
                       COALESCE(SUM(p.suma), 0) AS platit,
                       ct.pret - COALESCE(SUM(p.suma), 0) AS rest
                FROM dosar_inscriere d
                JOIN cursant c    ON c.id_cursant = d.id_cursant
                JOIN categorie ct ON ct.cod = d.cod_categorie
                LEFT JOIN plata p ON p.id_dosar = d.id_dosar
                GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie, d.status, ct.pret
                ORDER BY d.id_dosar DESC
                """;
        List<DosarPlataRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(dinResultSet(rs));
            }
        }
        return rezultat;
    }

    public List<DosarPlataRand> listeazaDosareCuRestPentruCursant(int idCursant) throws SQLException {
        String sql = """
                SELECT d.id_dosar, c.nume, c.prenume, d.cod_categorie, d.status, ct.pret,
                       COALESCE(SUM(p.suma), 0) AS platit,
                       ct.pret - COALESCE(SUM(p.suma), 0) AS rest
                FROM dosar_inscriere d
                JOIN cursant c    ON c.id_cursant = d.id_cursant
                JOIN categorie ct ON ct.cod = d.cod_categorie
                LEFT JOIN plata p ON p.id_dosar = d.id_dosar
                WHERE d.id_cursant = ?
                GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie, d.status, ct.pret
                ORDER BY d.id_dosar DESC
                """;
        List<DosarPlataRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCursant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(dinResultSet(rs));
                }
            }
        }
        return rezultat;
    }

    private DosarPlataRand dinResultSet(ResultSet rs) throws SQLException {
        return new DosarPlataRand(
                rs.getInt("id_dosar"),
                rs.getString("nume") + " " + rs.getString("prenume"),
                rs.getString("cod_categorie"),
                rs.getString("status"),
                rs.getBigDecimal("pret"),
                rs.getBigDecimal("platit"),
                rs.getBigDecimal("rest"));
    }

    public List<PlataRand> listeazaPentruDosar(int idDosar) throws SQLException {
        String sql = """
                SELECT id_plata, DATE_FORMAT(data_plata, '%Y-%m-%d') AS data_plata, metoda_plata, suma
                FROM plata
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

    public Optional<String> blocheazaDosar(Connection conn, int idDosar) throws SQLException {
        return blocheazaDosarInfo(conn, idDosar).map(DosarInfo::status);
    }

    public Optional<DosarInfo> blocheazaDosarInfo(Connection conn, int idDosar) throws SQLException {
        String sql = "SELECT id_cursant, status FROM dosar_inscriere WHERE id_dosar = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new DosarInfo(rs.getInt("id_cursant"), rs.getString("status")));
                }
            }
        }
        return Optional.empty();
    }

    public BigDecimal restDePlata(Connection conn, int idDosar) throws SQLException {
        String sql = """
                SELECT ct.pret - COALESCE((SELECT SUM(p.suma) FROM plata p WHERE p.id_dosar = d.id_dosar), 0) AS rest
                FROM dosar_inscriere d
                JOIN categorie ct ON ct.cod = d.cod_categorie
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

    public void insereaza(Connection conn, int idDosar, String metoda, BigDecimal suma) throws SQLException {
        String sql = "INSERT INTO plata (metoda_plata, suma, id_dosar) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, metoda);
            ps.setBigDecimal(2, suma);
            ps.setInt(3, idDosar);
            ps.executeUpdate();
        }
    }
}
