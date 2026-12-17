package scoala.dao;

import scoala.db.Database;
import scoala.model.InstructorRand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL pentru tabelul Instructor. */
public class InstructorDao {

    /** Insereaza un instructor legat de un cont (in cadrul unei tranzactii). Atestatul poate fi null. */
    public int insereaza(Connection conn, String nume, String prenume, String atestat, int idCont)
            throws SQLException {
        String sql = "INSERT INTO Instructor (nume, prenume, atestat, id_cont) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nume);
            ps.setString(2, prenume);
            ps.setString(3, atestat);
            ps.setInt(4, idCont);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Toti instructorii, cu numele contului, ordonati alfabetic. */
    public List<InstructorRand> listeaza() throws SQLException {
        String sql = """
                SELECT i.id_instructor, i.nume, i.prenume, c.nume_utilizator, i.atestat
                FROM Instructor i
                JOIN Cont c ON c.id_cont = i.id_cont
                ORDER BY i.nume, i.prenume
                """;
        List<InstructorRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new InstructorRand(
                        rs.getInt("id_instructor"),
                        rs.getString("nume"),
                        rs.getString("prenume"),
                        rs.getString("nume_utilizator"),
                        rs.getString("atestat")));
            }
        }
        return rezultat;
    }

    /** Instructorul asociat unui cont (gol daca contul nu are profil de instructor). */
    public Optional<InstructorRand> gasesteDupaCont(int idCont) throws SQLException {
        String sql = """
                SELECT i.id_instructor, i.nume, i.prenume, c.nume_utilizator, i.atestat
                FROM Instructor i
                JOIN Cont c ON c.id_cont = i.id_cont
                WHERE i.id_cont = ?
                """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCont);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new InstructorRand(rs.getInt("id_instructor"), rs.getString("nume"),
                            rs.getString("prenume"), rs.getString("nume_utilizator"), rs.getString("atestat")));
                }
            }
        }
        return Optional.empty();
    }
}
