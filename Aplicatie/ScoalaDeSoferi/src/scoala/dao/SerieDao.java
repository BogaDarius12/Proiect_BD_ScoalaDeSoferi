package scoala.dao;

import scoala.db.Database;
import scoala.model.Serie;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQL pentru tabelul Serie. */
public class SerieDao {

    public List<Serie> listeaza() throws SQLException {
        String sql = "SELECT id_serie, cod_serie, data_start, data_finalizare FROM Serie ORDER BY data_start DESC";
        List<Serie> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new Serie(rs.getInt("id_serie"), rs.getString("cod_serie"),
                        rs.getString("data_start"), rs.getString("data_finalizare")));
            }
        }
        return rezultat;
    }
}
