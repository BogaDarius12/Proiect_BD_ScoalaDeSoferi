package scoala.ui;

import scoala.dao.DosarDao;
import scoala.model.DosarRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CursantiPanel extends JPanel {

    private static final String[] COLOANE = {"ID dosar", "Cursant", "Utilizator", "Serie", "Categorie",
            "Status", "Fișă medicală", "Data înscrierii"};

    private final DosarDao dosarDao = new DosarDao();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<DosarRand> toateRandurile = new ArrayList<>();

    public CursantiPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAdauga = new JButton("Adaugă cursant");
        btnAdauga.addActionListener(e ->
                new AdaugaCursantDialog(SwingUtilities.getWindowAncestor(this), this::incarca)
                        .setVisible(true));
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnAdauga);
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        incarca();
    }

    private void incarca() {
        try {
            toateRandurile = dosarDao.listeaza();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea dosarelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        model.setRowCount(0);
        for (DosarRand d : toateRandurile) {
            String fisa = d.fisaMedicala() ? "Da" : "Nu";
            if (baraCautare.sePotriveste(d.idDosar(), d.cursant(), d.numeUtilizator(), d.codSerie(),
                    d.codCategorie(), d.status(), fisa, d.dataInscriere())) {
                model.addRow(new Object[]{d.idDosar(), d.cursant(), d.numeUtilizator(), d.codSerie(),
                        d.codCategorie(), d.status(), fisa, d.dataInscriere()});
            }
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
    }
}
