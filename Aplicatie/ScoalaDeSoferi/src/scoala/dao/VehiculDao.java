package scoala.dao;

import scoala.db.Database;
import scoala.model.Vehicul;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQL pentru tabelul Vehicul. */
public class VehiculDao {

    public List<Vehicul> listeaza() throws SQLException {
        String sql = "SELECT id_vehicul, marca, model, nr_inmatriculare, data_expirare_itp, "
                + "data_expirare_asigurare FROM Vehicul ORDER BY marca, model";
        List<Vehicul> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new Vehicul(rs.getInt("id_vehicul"), rs.getString("marca"),
                        rs.getString("model"), rs.getString("nr_inmatriculare"),
                        rs.getString("data_expirare_itp"), rs.getString("data_expirare_asigurare")));
            }
        }
        return rezultat;
    }
}
