package scoala.dao;

import scoala.db.Database;
import scoala.model.DosarInfo;
import scoala.model.DosarOptiune;
import scoala.model.ExamenCursantRand;
import scoala.model.ExamenRand;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExamenDao {

    public record ExamenStare(int idDosar, String tipExamen, String rezultat) {
    }

    public List<ExamenRand> listeazaAdmin() throws SQLException {
        String sql = """
                SELECT e.id_examen, e.id_dosar,
                       CONCAT(c.nume, ' ', c.prenume) AS cursant,
                       d.cod_categorie, s.cod_serie,
                       e.tip_examen, e.data_examen, e.rezultat
                FROM examen e
                JOIN dosar_inscriere d ON d.id_dosar = e.id_dosar
                JOIN cursant c ON c.id_cursant = d.id_cursant
                JOIN serie s ON s.id_serie = d.id_serie
                ORDER BY e.data_examen DESC, e.id_examen DESC
                """;
        List<ExamenRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new ExamenRand(
                        rs.getInt("id_examen"),
                        rs.getInt("id_dosar"),
                        rs.getString("cursant"),
                        rs.getString("cod_categorie"),
                        rs.getString("cod_serie"),
                        rs.getString("tip_examen"),
                        rs.getDate("data_examen").toLocalDate().toString(),
                        rs.getString("rezultat")
                ));
            }
        }
        return rezultat;
    }

    public List<ExamenCursantRand> listeazaPentruCursant(int idCursant) throws SQLException {
        String sql = """
                SELECT e.id_examen, e.id_dosar, d.cod_categorie, s.cod_serie,
                       e.tip_examen, e.data_examen, e.rezultat
                FROM examen e
                JOIN dosar_inscriere d ON d.id_dosar = e.id_dosar
                JOIN serie s ON s.id_serie = d.id_serie
                WHERE d.id_cursant = ?
                ORDER BY e.data_examen DESC, e.id_examen DESC
                """;
        List<ExamenCursantRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCursant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(new ExamenCursantRand(
                            rs.getInt("id_examen"),
                            rs.getInt("id_dosar"),
                            rs.getString("cod_categorie"),
                            rs.getString("cod_serie"),
                            rs.getString("tip_examen"),
                            rs.getDate("data_examen").toLocalDate().toString(),
                            rs.getString("rezultat")
                    ));
                }
            }
        }
        return rezultat;
    }

    public List<DosarOptiune> listeazaDosareActive() throws SQLException {
        String sql = """
                SELECT d.id_dosar, CONCAT(c.nume, ' ', c.prenume) AS cursant,
                       d.cod_categorie, s.cod_serie
                FROM dosar_inscriere d
                JOIN cursant c ON c.id_cursant = d.id_cursant
                JOIN serie s ON s.id_serie = d.id_serie
                WHERE d.status = 'activ'
                ORDER BY c.nume, c.prenume, d.cod_categorie
                """;
        List<DosarOptiune> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new DosarOptiune(
                        rs.getInt("id_dosar"),
                        rs.getString("cursant"),
                        rs.getString("cod_categorie"),
                        rs.getString("cod_serie")
                ));
            }
        }
        return rezultat;
    }

    public Optional<DosarInfo> blocheazaDosar(Connection conn, int idDosar) throws SQLException {
        String sql = "SELECT id_cursant, status FROM dosar_inscriere WHERE id_dosar = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new DosarInfo(rs.getInt("id_cursant"), rs.getString("status")));
            }
        }
    }

    public int numaraSedinteEfectuate(Connection conn, int idDosar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sedinta_practica WHERE id_dosar = ? AND status = 'efectuata'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean areExamenFaraRezultat(Connection conn, int idDosar, String tipExamen) throws SQLException {
        String sql = "SELECT 1 FROM examen WHERE id_dosar = ? AND tip_examen = ? AND rezultat IS NULL LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            ps.setString(2, tipExamen);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean areExamenCuRezultat(Connection conn, int idDosar, String tipExamen, String rezultat)
            throws SQLException {
        String sql = "SELECT 1 FROM examen WHERE id_dosar = ? AND tip_examen = ? AND rezultat = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosar);
            ps.setString(2, tipExamen);
            ps.setString(3, rezultat);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insereaza(Connection conn, int idDosar, String tipExamen, LocalDate dataExamen) throws SQLException {
        String sql = "INSERT INTO examen (tip_examen, data_examen, rezultat, id_dosar) VALUES (?, ?, NULL, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipExamen);
            ps.setDate(2, Date.valueOf(dataExamen));
            ps.setInt(3, idDosar);
            ps.executeUpdate();
        }
    }

    public Optional<ExamenStare> blocheazaExamen(Connection conn, int idExamen) throws SQLException {
        String sql = "SELECT id_dosar, tip_examen, rezultat FROM examen WHERE id_examen = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idExamen);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new ExamenStare(
                        rs.getInt("id_dosar"),
                        rs.getString("tip_examen"),
                        rs.getString("rezultat")
                ));
            }
        }
    }

    public void actualizeazaRezultat(Connection conn, int idExamen, String rezultat) throws SQLException {
        String sql = "UPDATE examen SET rezultat = ? WHERE id_examen = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rezultat);
            ps.setInt(2, idExamen);
            ps.executeUpdate();
        }
    }

    public int stergeProgramare(Connection conn, int idExamen) throws SQLException {
        String sql = "DELETE FROM examen WHERE id_examen = ? AND rezultat IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idExamen);
            return ps.executeUpdate();
        }
    }
}
