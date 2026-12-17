package scoala.dao;

import scoala.db.Database;
import scoala.model.SedintaCursantRand;
import scoala.model.SedintaInstructorRand;
import scoala.model.SedintaPracticaRand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** SQL pentru tabelul Sedinta_Practica. */
public class SedintaPracticaDao {

    private static final DateTimeFormatter DATA_ORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ------------------------------------------------------------------
    // Verificari de suprapunere (sedintele anulate nu blocheaza nimic)
    // ------------------------------------------------------------------

    public boolean existaSuprapunereInstructor(Connection conn, int idInstructor,
                                               LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        return existaSuprapunere(conn, "sp.id_instructor = ?", idInstructor, start, sfarsit);
    }

    public boolean existaSuprapunereVehicul(Connection conn, int idVehicul,
                                            LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        return existaSuprapunere(conn, "sp.id_vehicul = ?", idVehicul, start, sfarsit);
    }

    /** Se verifica pe CURSANT (nu pe dosar): are ore pe oricare dintre dosarele lui. */
    public boolean existaSuprapunereCursant(Connection conn, int idCursant,
                                            LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        return existaSuprapunere(conn, "d.id_cursant = ?", idCursant, start, sfarsit);
    }

    /**
     * O sedinta existenta se suprapune cu cea noua daca incepe INAINTE ca cea noua sa se termine
     * si se termina DUPA ce cea noua incepe. Sfarsitul unei sedinte = data_ora + durata_minute.
     */
    private boolean existaSuprapunere(Connection conn, String conditie, int id,
                                      LocalDateTime start, LocalDateTime sfarsit) throws SQLException {
        String sql = "SELECT 1 FROM Sedinta_Practica sp "
                + "JOIN Dosar_Inscriere d ON d.id_dosar = sp.id_dosar "
                + "WHERE " + conditie + " AND sp.status <> 'anulata' "
                + "AND sp.data_ora < ? "
                + "AND DATE_ADD(sp.data_ora, INTERVAL sp.durata_minute MINUTE) > ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, sfarsit.format(DATA_ORA));
            ps.setString(3, start.format(DATA_ORA));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ------------------------------------------------------------------
    // Scriere
    // ------------------------------------------------------------------

    /** Insereaza o sedinta noua, cu statusul 'programata'. */
    public void insereaza(Connection conn, int idDosar, int idInstructor, int idVehicul,
                          LocalDateTime start, int durataMinute) throws SQLException {
        String sql = "INSERT INTO Sedinta_Practica "
                + "(data_ora, durata_minute, status, id_dosar, id_instructor, id_vehicul) "
                + "VALUES (?, ?, 'programata', ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, start.format(DATA_ORA));
            ps.setInt(2, durataMinute);
            ps.setInt(3, idDosar);
            ps.setInt(4, idInstructor);
            ps.setInt(5, idVehicul);
            ps.executeUpdate();
        }
    }

    /** Schimba statusul doar daca sedinta este inca 'programata'. Intoarce true daca s-a schimbat. */
    public boolean schimbaStatusDinProgramata(int idSedinta, String statusNou) throws SQLException {
        String sql = "UPDATE Sedinta_Practica SET status = ? WHERE id_sedinta = ? AND status = 'programata'";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusNou);
            ps.setInt(2, idSedinta);
            return ps.executeUpdate() == 1;
        }
    }

    // ------------------------------------------------------------------
    // Citire
    // ------------------------------------------------------------------

    /** Toate sedintele practice, in ordine cronologica. */
    public List<SedintaPracticaRand> listeaza() throws SQLException {
        String sql = """
                SELECT sp.id_sedinta,
                       DATE_FORMAT(sp.data_ora, '%Y-%m-%d %H:%i') AS data_ora_txt,
                       sp.durata_minute, c.nume, c.prenume, d.cod_categorie,
                       i.nume AS i_nume, i.prenume AS i_prenume,
                       v.marca, v.model, v.nr_inmatriculare,
                       sp.status, sp.calificativ
                FROM Sedinta_Practica sp
                JOIN Dosar_Inscriere d ON d.id_dosar = sp.id_dosar
                JOIN Cursant c         ON c.id_cursant = d.id_cursant
                JOIN Instructor i      ON i.id_instructor = sp.id_instructor
                JOIN Vehicul v         ON v.id_vehicul = sp.id_vehicul
                ORDER BY sp.data_ora
                """;
        List<SedintaPracticaRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new SedintaPracticaRand(
                        rs.getInt("id_sedinta"),
                        rs.getString("data_ora_txt"),
                        rs.getInt("durata_minute"),
                        rs.getString("nume") + " " + rs.getString("prenume"),
                        rs.getString("cod_categorie"),
                        rs.getString("i_nume") + " " + rs.getString("i_prenume"),
                        rs.getString("marca") + " " + rs.getString("model")
                                + " (" + rs.getString("nr_inmatriculare") + ")",
                        rs.getString("status"),
                        rs.getString("calificativ")));
            }
        }
        return rezultat;
    }

    /**
     * Sedintele unui instructor cu un anumit status (ex: 'programata' sau 'efectuata').
     * Programul se afiseaza crescator dupa data, istoricul descrescator (cele mai recente primele).
     */
    public List<SedintaInstructorRand> listeazaPentruInstructor(int idInstructor, String status,
                                                                boolean crescator) throws SQLException {
        String sql = """
                SELECT sp.id_sedinta,
                       DATE_FORMAT(sp.data_ora, '%Y-%m-%d %H:%i') AS data_ora_txt,
                       sp.durata_minute, c.nume, c.prenume, d.cod_categorie,
                       v.marca, v.model, v.nr_inmatriculare,
                       sp.status, sp.calificativ, sp.observatii
                FROM Sedinta_Practica sp
                JOIN Dosar_Inscriere d ON d.id_dosar = sp.id_dosar
                JOIN Cursant c         ON c.id_cursant = d.id_cursant
                JOIN Vehicul v         ON v.id_vehicul = sp.id_vehicul
                WHERE sp.id_instructor = ? AND sp.status = ?
                ORDER BY sp.data_ora\s""" + (crescator ? "ASC" : "DESC");
        List<SedintaInstructorRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idInstructor);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(new SedintaInstructorRand(
                            rs.getInt("id_sedinta"),
                            rs.getString("data_ora_txt"),
                            rs.getInt("durata_minute"),
                            rs.getString("nume") + " " + rs.getString("prenume"),
                            rs.getString("cod_categorie"),
                            rs.getString("marca") + " " + rs.getString("model")
                                    + " (" + rs.getString("nr_inmatriculare") + ")",
                            rs.getString("status"),
                            rs.getString("calificativ"),
                            rs.getString("observatii")));
                }
            }
        }
        return rezultat;
    }

    /**
     * Instructorul incheie lectia: salveaza calificativul si observatiile (manevrele exersate)
     * si marcheaza sedinta ca efectuata. Functioneaza doar pe sedintele LUI, neanulate.
     * Intoarce true daca s-a modificat exact un rand.
     */
    public boolean finalizeaza(int idSedinta, int idInstructor, String calificativ,
                               String observatii) throws SQLException {
        String sql = "UPDATE Sedinta_Practica SET calificativ = ?, observatii = ?, status = 'efectuata' "
                + "WHERE id_sedinta = ? AND id_instructor = ? AND status IN ('programata', 'efectuata')";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, calificativ);
            ps.setString(2, observatii);
            ps.setInt(3, idSedinta);
            ps.setInt(4, idInstructor);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Toate sedintele unui cursant (pe oricare dintre dosarele lui). Cele programate apar primele,
     * in ordine cronologica, urmate de restul (efectuate, anulate), cele mai recente primele.
     */
    public List<SedintaCursantRand> listeazaPentruCursant(int idCursant) throws SQLException {
        String sql = """
                SELECT sp.id_sedinta,
                       DATE_FORMAT(sp.data_ora, '%Y-%m-%d %H:%i') AS data_ora_txt,
                       sp.durata_minute, i.nume AS i_nume, i.prenume AS i_prenume,
                       v.marca, v.model, v.nr_inmatriculare,
                       sp.status, sp.calificativ, sp.observatii
                FROM Sedinta_Practica sp
                JOIN Dosar_Inscriere d ON d.id_dosar = sp.id_dosar
                JOIN Instructor i      ON i.id_instructor = sp.id_instructor
                JOIN Vehicul v         ON v.id_vehicul = sp.id_vehicul
                WHERE d.id_cursant = ?
                ORDER BY CASE WHEN sp.status = 'programata' THEN 0 ELSE 1 END,
                         CASE WHEN sp.status = 'programata' THEN sp.data_ora END ASC,
                         sp.data_ora DESC
                """;
        List<SedintaCursantRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCursant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(new SedintaCursantRand(
                            rs.getInt("id_sedinta"),
                            rs.getString("data_ora_txt"),
                            rs.getInt("durata_minute"),
                            rs.getString("i_nume") + " " + rs.getString("i_prenume"),
                            rs.getString("marca") + " " + rs.getString("model")
                                    + " (" + rs.getString("nr_inmatriculare") + ")",
                            rs.getString("status"),
                            rs.getString("calificativ"),
                            rs.getString("observatii")));
                }
            }
        }
        return rezultat;
    }
}
