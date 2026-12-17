package scoala.dao;

import scoala.db.Database;
import scoala.model.Serie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SerieDao {

    public List<Serie> listeaza() throws SQLException {
        String sql = "SELECT id_serie, cod_serie, data_start, data_finalizare FROM serie ORDER BY data_start DESC";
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

    public Optional<Serie> blocheaza(Connection conn, int idSerie) throws SQLException {
        String sql = "SELECT id_serie, cod_serie, data_start, data_finalizare FROM serie WHERE id_serie = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSerie);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Serie(rs.getInt("id_serie"), rs.getString("cod_serie"),
                            rs.getString("data_start"), rs.getString("data_finalizare")));
                }
            }
        }
        return Optional.empty();
    }
}
