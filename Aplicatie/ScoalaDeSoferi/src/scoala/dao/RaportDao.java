package scoala.dao;

import scoala.db.Database;
import scoala.model.RaportDosarPlataRand;
import scoala.model.RaportPlataIstoricRand;
import scoala.model.Vehicul;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RaportDao {

    public List<Vehicul> listeazaVehiculeExpirari() throws SQLException {
        String sql = """
                SELECT id_vehicul, marca, model, nr_inmatriculare, data_expirare_itp, data_expirare_asigurare
                FROM vehicul
                ORDER BY LEAST(COALESCE(data_expirare_itp, '9999-12-31'),
                               COALESCE(data_expirare_asigurare, '9999-12-31')) ASC,
                         marca, model
                """;
        List<Vehicul> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new Vehicul(
                        rs.getInt("id_vehicul"),
                        rs.getString("marca"),
                        rs.getString("model"),
                        rs.getString("nr_inmatriculare"),
                        dataText(rs.getDate("data_expirare_itp")),
                        dataText(rs.getDate("data_expirare_asigurare"))
                ));
            }
        }
        return rezultat;
    }

    public List<RaportDosarPlataRand> listeazaSituatiePlati() throws SQLException {
        String sql = """
                SELECT d.id_dosar, CONCAT(c.nume, ' ', c.prenume) AS cursant,
                       s.cod_serie, d.cod_categorie, d.status, ct.pret,
                       COALESCE(SUM(p.suma), 0) AS platit,
                       ct.pret - COALESCE(SUM(p.suma), 0) AS rest
                FROM dosar_inscriere d
                JOIN cursant c    ON c.id_cursant = d.id_cursant
                JOIN serie s      ON s.id_serie = d.id_serie
                JOIN categorie ct ON ct.cod = d.cod_categorie
                LEFT JOIN plata p ON p.id_dosar = d.id_dosar
                GROUP BY d.id_dosar, c.nume, c.prenume, s.cod_serie, d.cod_categorie, d.status, ct.pret
                ORDER BY CASE WHEN d.status = 'abandonat' THEN 1 ELSE 0 END ASC,
                         (ct.pret - COALESCE(SUM(p.suma), 0)) DESC,
                         d.id_dosar DESC
                """;
        List<RaportDosarPlataRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new RaportDosarPlataRand(
                        rs.getInt("id_dosar"),
                        rs.getString("cursant"),
                        rs.getString("cod_serie"),
                        rs.getString("cod_categorie"),
                        rs.getString("status"),
                        rs.getBigDecimal("pret"),
                        rs.getBigDecimal("platit"),
                        rs.getBigDecimal("rest")
                ));
            }
        }
        return rezultat;
    }

    public List<RaportPlataIstoricRand> listeazaToatePlatile() throws SQLException {
        String sql = """
                SELECT p.id_plata, p.id_dosar,
                       DATE_FORMAT(p.data_plata, '%Y-%m-%d') AS data_plata,
                       CONCAT(c.nume, ' ', c.prenume) AS cursant,
                       s.cod_serie, d.cod_categorie, p.metoda_plata, p.suma
                FROM plata p
                JOIN dosar_inscriere d ON d.id_dosar = p.id_dosar
                JOIN cursant c         ON c.id_cursant = d.id_cursant
                JOIN serie s           ON s.id_serie = d.id_serie
                ORDER BY p.data_plata DESC, p.id_plata DESC
                """;
        List<RaportPlataIstoricRand> rezultat = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rezultat.add(new RaportPlataIstoricRand(
                        rs.getInt("id_plata"),
                        rs.getInt("id_dosar"),
                        rs.getString("data_plata"),
                        rs.getString("cursant"),
                        rs.getString("cod_serie"),
                        rs.getString("cod_categorie"),
                        rs.getString("metoda_plata"),
                        rs.getBigDecimal("suma")
                ));
            }
        }
        return rezultat;
    }

    private static String dataText(Date data) {
        return data == null ? null : data.toLocalDate().toString();
    }
}
