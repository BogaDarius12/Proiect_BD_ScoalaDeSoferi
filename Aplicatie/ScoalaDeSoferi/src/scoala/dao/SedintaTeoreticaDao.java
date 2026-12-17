package scoala.dao;

import scoala.db.Database;
import scoala.model.SedintaTeoreticaRand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** SQL pentru tabelul Sedinta_Teoretica. */
public class SedintaTeoreticaDao {

    /**
     * Sedintele teoretice ale seriilor in care cursantul are dosare active.
     * Subinterogarea (IN) afla seriile cursantului, iar interogarea principala le ia sedintele.
     */
    public List<SedintaTeoreticaRand> listeazaPentruCursant(int idCursant) throws SQLException {
        String sql = """
                SELECT DATE_FORMAT(st.data_ora, '%Y-%m-%d %H:%i') AS data_ora_txt,
                       st.tema, st.durata_minute, sl.denumire, se.cod_serie
                FROM Sedinta_Teoretica st
                JOIN Sala sl   ON sl.id_sala = st.id_sala
                JOIN Serie se  ON se.id_serie = st.id_serie
                WHERE st.id_serie IN (SELECT d.id_serie
                                      FROM Dosar_Inscriere d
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
}
