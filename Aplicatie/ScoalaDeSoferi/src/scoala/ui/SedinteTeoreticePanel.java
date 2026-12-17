package scoala.ui;

import scoala.dao.SedintaTeoreticaDao;
import scoala.model.SedintaTeoreticaAdminRand;
import scoala.service.SedintaTeoreticaService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SedinteTeoreticePanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"ID", "Data și ora", "Tema", "Durată (min)", "Sala", "Serie"};

    private final SedintaTeoreticaDao sedintaDao = new SedintaTeoreticaDao();
    private final SedintaTeoreticaService service = new SedintaTeoreticaService();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<SedintaTeoreticaAdminRand> toateRandurile = new ArrayList<>();

    public SedinteTeoreticePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {40, 130, 260, 100, 120, 100};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnProgrameaza = new JButton("Programează ședință");
        btnProgrameaza.addActionListener(e ->
                new ProgrameazaSedintaTeoreticaDialog(SwingUtilities.getWindowAncestor(this), this::incarca)
                        .setVisible(true));
        JButton btnSterge = new JButton("Șterge ședința");
        btnSterge.addActionListener(e -> sterge());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnProgrameaza);
        butoane.add(btnSterge);
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = sedintaDao.listeaza();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor teoretice:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        int randSelectat = tabel.getSelectedRow();
        Integer idSelectat = (randSelectat >= 0 && randSelectat < model.getRowCount())
                ? (Integer) model.getValueAt(randSelectat, 0) : null;

        model.setRowCount(0);
        int reselectat = -1;
        for (SedintaTeoreticaAdminRand s : toateRandurile) {
            if (baraCautare.sePotriveste(s.idSedinta(), s.dataOra(), s.tema(),
                    s.durataMinute(), s.sala(), s.codSerie())) {
                model.addRow(new Object[]{s.idSedinta(), s.dataOra(), s.tema(),
                        s.durataMinute(), s.sala(), s.codSerie()});
                if (idSelectat != null && s.idSedinta() == idSelectat) {
                    reselectat = model.getRowCount() - 1;
                }
            }
        }
        if (reselectat >= 0) {
            tabel.setRowSelectionInterval(reselectat, reselectat);
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
    }

    private Integer idSelectat() {
        int rand = tabel.getSelectedRow();
        if (rand < 0) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi o ședință din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(rand, 0);
    }

    private void sterge() {
        Integer id = idSelectat();
        if (id == null) {
            return;
        }
        int raspuns = JOptionPane.showConfirmDialog(this, "Sigur vrei să ștergi ședința teoretică selectată?",
                "Confirmare", JOptionPane.YES_NO_OPTION);
        if (raspuns != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.sterge(id);
            incarca();
        } catch (ValidareException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operație imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
