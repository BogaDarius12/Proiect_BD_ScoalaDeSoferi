package scoala.dao;

import scoala.db.Database;
import scoala.model.SedintaTeoreticaAdminRand;
import scoala.model.SedintaTeoreticaRand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SedintaTeoreticaDao {

    private static final DateTimeFormatter DATA_ORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<SedintaTeoreticaRand> listeazaPentruCursant(int idCursant) throws SQLException {
        String sql = """
                SELECT DATE_FORMAT(st.data_ora, '%Y-%m-%d %H:%i') AS data_ora_txt,
                       st.tema, st.durata_minute, sl.denumire, se.cod_serie
                FROM sedinta_teoretica st
                JOIN sala sl  ON sl.id_sala = st.id_sala
                JOIN serie se ON se.id_serie = st.id_serie
                WHERE st.id_serie IN (SELECT d.id_serie
                                      FROM dosar_inscriere d
                                      WHERE d.id_cursant = ? AND d.status = 'activ')
                ORDER BY st.data_ora
                """;
        List<SedintaTeoreticaRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCursant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(new SedintaTeoreticaRand(rs.getString("data_ora_txt"),
                            rs.getString("tema"), rs.getInt("durata_minute"),
                            rs.getString("denumire"), rs.getString("cod_serie")));
                }
            }
        }
        return rezultat;
    }

    public List<SedintaTeoreticaAdminRand> listeaza() throws SQLException {
        String sql = """
                SELECT st.id_sedinta,
                       DATE_FORMAT(st.data_ora, '%Y-%m-%d %H:%i') AS data_ora_txt,
                       st.tema, st.durata_minute, sl.denumire, se.cod_serie
                FROM sedinta_teoretica st
                JOIN sala sl  ON sl.id_sala = st.id_sala
                JOIN serie se ON se.id_serie = st.id_serie
                ORDER BY st.data_ora
                """;
        List<SedintaTeoreticaAdminRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new SedintaTeoreticaAdminRand(
                        rs.getInt("id_sedinta"),
                        rs.getString("data_ora_txt"),
                        rs.getString("tema"),
                        rs.getInt("durata_minute"),
                        rs.getString("denumire"),
                        rs.getString("cod_serie")));
            }
        }
        return rezultat;
    }

    public boolean existaSuprapunereSala(Connection conn, int idSala,
                                         LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        return existaSuprapunere(conn, "id_sala", idSala, start, sfarsit);
    }

    public boolean existaSuprapunereSerie(Connection conn, int idSerie,
                                          LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        return existaSuprapunere(conn, "id_serie", idSerie, start, sfarsit);
    }

    private boolean existaSuprapunere(Connection conn, String coloana, int id,
                                      LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        String sql = "SELECT 1 FROM sedinta_teoretica WHERE " + coloana + " = ? "
                + "AND data_ora < ? "
                + "AND DATE_ADD(data_ora, INTERVAL durata_minute MINUTE) > ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, sfarsit.format(DATA_ORA));
            ps.setString(3, start.format(DATA_ORA));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int numaraCursantiActiviInSerie(Connection conn, int idSerie) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT id_cursant) FROM dosar_inscriere WHERE id_serie = ? AND status = 'activ'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSerie);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insereaza(Connection conn, int idSerie, int idSala, String tema,
                          LocalDateTime start, int durataMinute) throws SQLException {
        String sql = "INSERT INTO sedinta_teoretica (tema, data_ora, durata_minute, id_serie, id_sala) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tema);
            ps.setString(2, start.format(DATA_ORA));
            ps.setInt(3, durataMinute);
            ps.setInt(4, idSerie);
            ps.setInt(5, idSala);
            ps.executeUpdate();
        }
    }

    public boolean sterge(int idSedinta) throws SQLException {
        String sql = "DELETE FROM sedinta_teoretica WHERE id_sedinta = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSedinta);
            return ps.executeUpdate() == 1;
        }
    }
}
