package scoala.ui;

import scoala.dao.ExamenDao;
import scoala.model.CursantProfil;
import scoala.model.ExamenCursantRand;
import scoala.service.ExamenService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CursantExamenePanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"ID dosar", "Categorie", "Serie", "Tip examen", "Data", "Rezultat"};

    private final CursantProfil cursant;
    private final ExamenDao examenDao = new ExamenDao();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<ExamenCursantRand> toateRandurile = new ArrayList<>();

    public CursantExamenePanel(CursantProfil cursant) {
        super(new BorderLayout(8, 8));
        this.cursant = cursant;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTable tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {70, 80, 100, 130, 100, 100};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = examenDao.listeazaPentruCursant(cursant.idCursant());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea examenelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        model.setRowCount(0);
        for (ExamenCursantRand ex : toateRandurile) {
            String tip = ExamenService.etichetaTip(ex.tipExamen());
            String rezultat = ex.rezultat() == null ? "programat" : ex.rezultat();
            if (baraCautare.sePotriveste(ex.idDosar(), ex.codCategorie(), ex.codSerie(),
                    tip, ex.dataExamen(), rezultat)) {
                model.addRow(new Object[]{ex.idDosar(), ex.codCategorie(), ex.codSerie(),
                        tip, ex.dataExamen(), rezultat});
            }
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
    }
}
