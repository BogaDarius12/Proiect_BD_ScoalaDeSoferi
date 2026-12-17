package scoala.ui;

import scoala.dao.SedintaTeoreticaDao;
import scoala.model.CursantProfil;
import scoala.model.SedintaTeoreticaRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CursantTeoreticaPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"Data și ora", "Tema", "Durată (min)", "Sala", "Serie"};

    private final CursantProfil cursant;
    private final SedintaTeoreticaDao sedintaDao = new SedintaTeoreticaDao();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JLabel mesajGol = new JLabel(" ");
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<SedintaTeoreticaRand> toateRandurile = new ArrayList<>();

    public CursantTeoreticaPanel(CursantProfil cursant) {
        super(new BorderLayout(8, 8));
        this.cursant = cursant;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTable tabel = new JTable(model);
        int[] latimi = {130, 300, 100, 120, 100};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(mesajGol, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = sedintaDao.listeazaPentruCursant(cursant.idCursant());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor teoretice:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        model.setRowCount(0);
        for (SedintaTeoreticaRand s : toateRandurile) {
            if (baraCautare.sePotriveste(s.dataOra(), s.tema(), s.durataMinute(), s.sala(), s.codSerie())) {
                model.addRow(new Object[]{s.dataOra(), s.tema(), s.durataMinute(), s.sala(), s.codSerie()});
            }
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
        if (toateRandurile.isEmpty()) {
            mesajGol.setText("Nu există ședințe teoretice programate pentru seria ta.");
        } else if (model.getRowCount() == 0) {
            mesajGol.setText("Nicio ședință nu corespunde căutării.");
        } else {
            mesajGol.setText(" ");
        }
    }
}
