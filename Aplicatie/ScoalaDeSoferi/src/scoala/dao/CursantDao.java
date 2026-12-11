package scoala.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** SQL pentru tabelul Cursant. Primeste conexiunea din exterior (face parte dintr-o tranzactie). */
public class CursantDao {

    /** Insereaza un cursant legat de un cont. Email/telefon pot fi null. Intoarce id-ul generat. */
    public int insereaza(Connection conn, String nume, String prenume, String email,
                         LocalDate dataNastere, String telefon, int idCont) throws SQLException {
        String sql = "INSERT INTO Cursant (nume, prenume, email, data_nastere, telefon, id_cont) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nume);
            ps.setString(2, prenume);
            ps.setString(3, email);                       // null => NULL in baza
            ps.setString(4, dataNastere.toString());      // format ISO: YYYY-MM-DD
            ps.setString(5, telefon);
            ps.setInt(6, idCont);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
