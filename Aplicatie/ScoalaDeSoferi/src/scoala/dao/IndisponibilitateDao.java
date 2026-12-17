package scoala.dao;

import scoala.db.Database;
import scoala.model.IndisponibilitateRand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * SQL pentru tabelul Indisponibilitate (intervale in care cursantul/instructorul nu poate veni).
 * O indisponibilitate apartine fie unui cursant (id_cursant), fie unui instructor (id_instructor).
 * Numele coloanei vine din cod (nu de la utilizator), deci nu exista risc de SQL injection.
 */
public class IndisponibilitateDao {

    private static final DateTimeFormatter ORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String COL_CURSANT = "id_cursant";
    private static final String COL_INSTRUCTOR = "id_instructor";

    // ------------------------------------------------------------------
    // Verificare de suprapunere
    // ------------------------------------------------------------------

    public boolean existaPentruCursant(Connection conn, int idCursant, LocalDate data,
                                       LocalTime inceput, LocalTime sfarsit) throws SQLException {
        return exista(conn, COL_CURSANT, idCursant, data, inceput, sfarsit);
    }

    public boolean existaPentruInstructor(Connection conn, int idInstructor, LocalDate data,
                                          LocalTime inceput, LocalTime sfarsit) throws SQLException {
        return exista(conn, COL_INSTRUCTOR, idInstructor, data, inceput, sfarsit);
    }

    /**
     * Doua intervale se suprapun daca fiecare incepe INAINTE ca celalalt sa se termine.
     * Nu sunt suprapuse daca doar se ating (ex: 14:00-16:00 si 16:00-17:00).
     */
    private boolean exista(Connection conn, String coloana, int id, LocalDate data,
                           LocalTime inceput, LocalTime sfarsit) throws SQLException {
        String sql = "SELECT 1 FROM Indisponibilitate WHERE " + coloana + " = ? AND `data` = ? "
                + "AND ora_inceput < ? AND ora_sfarsit > ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, data.toString());
            ps.setString(3, sfarsit.format(ORA));
            ps.setString(4, inceput.format(ORA));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ------------------------------------------------------------------
    // Inserare
    // ------------------------------------------------------------------

    public void insereazaPentruCursant(Connection conn, int idCursant, LocalDate data, LocalTime inceput,
                                       LocalTime sfarsit, String motiv) throws SQLException {
        insereaza(conn, COL_CURSANT, idCursant, data, inceput, sfarsit, motiv);
    }

    public void insereazaPentruInstructor(Connection conn, int idInstructor, LocalDate data, LocalTime inceput,
                                          LocalTime sfarsit, String motiv) throws SQLException {
        insereaza(conn, COL_INSTRUCTOR, idInstructor, data, inceput, sfarsit, motiv);
    }

    private void insereaza(Connection conn, String coloana, int id, LocalDate data, LocalTime inceput,
                           LocalTime sfarsit, String motiv) throws SQLException {
        String sql = "INSERT INTO Indisponibilitate (`data`, ora_inceput, ora_sfarsit, motiv, " + coloana + ") "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.toString());
            ps.setString(2, inceput.format(ORA));
            ps.setString(3, sfarsit.format(ORA));
            ps.setString(4, motiv);   // null => NULL in baza
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    // Citire (doar de azi incolo)
    // ------------------------------------------------------------------

    public List<IndisponibilitateRand> listeazaPentruCursant(int idCursant) throws SQLException {
        return listeaza(COL_CURSANT, idCursant);
    }

    public List<IndisponibilitateRand> listeazaPentruInstructor(int idInstructor) throws SQLException {
        return listeaza(COL_INSTRUCTOR, idInstructor);
    }

    private List<IndisponibilitateRand> listeaza(String coloana, int id) throws SQLException {
        String sql = "SELECT id_indisponibilitate, `data`, TIME_FORMAT(ora_inceput, '%H:%i') AS de_la, "
                + "TIME_FORMAT(ora_sfarsit, '%H:%i') AS pana_la, motiv "
                + "FROM Indisponibilitate WHERE " + coloana + " = ? AND `data` >= CURDATE() "
                + "ORDER BY `data`, ora_inceput";
        List<IndisponibilitateRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(new IndisponibilitateRand(rs.getInt("id_indisponibilitate"),
                            rs.getString("data"), rs.getString("de_la"),
                            rs.getString("pana_la"), rs.getString("motiv")));
                }
            }
        }
        return rezultat;
    }

    // ------------------------------------------------------------------
    // Stergere (doar daca apartine proprietarului)
    // ------------------------------------------------------------------

    public boolean stergePentruCursant(int idIndisponibilitate, int idCursant) throws SQLException {
        return sterge(COL_CURSANT, idIndisponibilitate, idCursant);
    }

    public boolean stergePentruInstructor(int idIndisponibilitate, int idInstructor) throws SQLException {
        return sterge(COL_INSTRUCTOR, idIndisponibilitate, idInstructor);
    }

    private boolean sterge(String coloana, int idIndisponibilitate, int idProprietar) throws SQLException {
        String sql = "DELETE FROM Indisponibilitate WHERE id_indisponibilitate = ? AND " + coloana + " = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idIndisponibilitate);
            ps.setInt(2, idProprietar);
            return ps.executeUpdate() == 1;
        }
    }
}
