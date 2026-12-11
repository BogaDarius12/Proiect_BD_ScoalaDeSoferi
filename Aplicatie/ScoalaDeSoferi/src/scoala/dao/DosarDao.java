package scoala.dao;

import scoala.db.Database;
import scoala.model.DosarRand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** SQL pentru tabelul Dosar_Inscriere. */
public class DosarDao {

    /** Insereaza un dosar nou (status 'activ'), in cadrul unei tranzactii. */
    public void insereaza(Connection conn, int idCursant, int idSerie, String codCategorie,
                          boolean fisaMedicala) throws SQLException {
        String sql = "INSERT INTO Dosar_Inscriere "
                + "(data_inscriere, status, fisa_medicala, id_cursant, id_serie, cod_categorie) "
                + "VALUES (?, 'activ', ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString());
            ps.setInt(2, fisaMedicala ? 1 : 0);
            ps.setInt(3, idCursant);
            ps.setInt(4, idSerie);
            ps.setString(5, codCategorie);
            ps.executeUpdate();
        }
    }

    /** Toate dosarele, cu datele cursantului (JOIN pe 4 tabele), cele mai noi primele. */
    public List<DosarRand> listeaza() throws SQLException {
        String sql = """
                SELECT d.id_dosar, c.nume, c.prenume, ct.nume_utilizator, s.cod_serie,
                       d.cod_categorie, d.status, d.fisa_medicala, d.data_inscriere
                FROM Dosar_Inscriere d
                JOIN Cursant c ON c.id_cursant = d.id_cursant
                JOIN Cont ct   ON ct.id_cont = c.id_cont
                JOIN Serie s   ON s.id_serie = d.id_serie
                ORDER BY d.id_dosar DESC
                """;
        List<DosarRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new DosarRand(
                        rs.getInt("id_dosar"),
                        rs.getString("nume") + " " + rs.getString("prenume"),
                        rs.getString("nume_utilizator"),
                        rs.getString("cod_serie"),
                        rs.getString("cod_categorie"),
                        rs.getString("status"),
                        rs.getInt("fisa_medicala") == 1,
                        rs.getString("data_inscriere")));
            }
        }
        return rezultat;
    }
}
