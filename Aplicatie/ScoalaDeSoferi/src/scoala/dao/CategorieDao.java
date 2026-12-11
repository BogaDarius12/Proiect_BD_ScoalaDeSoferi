package scoala.dao;

import scoala.db.Database;
import scoala.model.Categorie;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQL pentru tabelul Categorie. */
public class CategorieDao {

    public List<Categorie> listeaza() throws SQLException {
        String sql = "SELECT cod, descriere, varsta_minima, pret FROM Categorie ORDER BY cod";
        List<Categorie> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new Categorie(rs.getString("cod"), rs.getString("descriere"),
                        rs.getInt("varsta_minima"), rs.getDouble("pret")));
            }
        }
        return rezultat;
    }
}
