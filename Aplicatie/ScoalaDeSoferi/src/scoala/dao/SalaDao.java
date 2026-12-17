package scoala.dao;

import scoala.db.Database;
import scoala.model.Sala;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SalaDao {

    public List<Sala> listeaza() throws SQLException {
        String sql = "SELECT id_sala, denumire, capacitate FROM sala ORDER BY denumire";
        List<Sala> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new Sala(
                        rs.getInt("id_sala"),
                        rs.getString("denumire"),
                        rs.getInt("capacitate")));
            }
        }
        return rezultat;
    }

    public Optional<Sala> blocheaza(Connection conn, int idSala) throws SQLException {
        String sql = "SELECT id_sala, denumire, capacitate FROM sala WHERE id_sala = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Sala(
                            rs.getInt("id_sala"),
                            rs.getString("denumire"),
                            rs.getInt("capacitate")));
                }
            }
        }
        return Optional.empty();
    }
}
