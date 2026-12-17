package scoala.dao;

import scoala.db.Database;
import scoala.model.CursantProfil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    /** Cursantul asociat unui cont (gol daca contul nu are profil de cursant). */
    public Optional<CursantProfil> gasesteDupaCont(int idCont) throws SQLException {
        String sql = "SELECT id_cursant, nume, prenume FROM Cursant WHERE id_cont = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCont);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new CursantProfil(rs.getInt("id_cursant"),
                            rs.getString("nume"), rs.getString("prenume")));
                }
            }
        }
        return Optional.empty();
    }

    /** Toti cursantii, alfabetic (pentru liste derulante). */
    public List<CursantProfil> listeaza() throws SQLException {
        String sql = "SELECT id_cursant, nume, prenume FROM Cursant ORDER BY nume, prenume";
        List<CursantProfil> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new CursantProfil(rs.getInt("id_cursant"),
                        rs.getString("nume"), rs.getString("prenume")));
            }
        }
        return rezultat;
    }
}
