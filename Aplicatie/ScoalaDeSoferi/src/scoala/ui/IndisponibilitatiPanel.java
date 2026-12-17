package scoala.ui;

import scoala.dao.IndisponibilitateDao;
import scoala.model.IndisponibilitateRand;
import scoala.service.IndisponibilitateService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IndisponibilitatiPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"ID", "Data", "De la", "Până la", "Motiv"};

    private final boolean pentruInstructor;
    private final int idProprietar;
    private final IndisponibilitateDao dao = new IndisponibilitateDao();
    private final IndisponibilitateService service = new IndisponibilitateService();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<IndisponibilitateRand> toateRandurile = new ArrayList<>();

    public IndisponibilitatiPanel(boolean pentruInstructor, int idProprietar) {
        super(new BorderLayout(8, 8));
        this.pentruInstructor = pentruInstructor;
        this.idProprietar = idProprietar;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnAdauga = new JButton("Adaugă indisponibilitate");
        btnAdauga.addActionListener(e ->
                new AdaugaIndisponibilitateDialog(SwingUtilities.getWindowAncestor(this),
                        pentruInstructor, idProprietar, this::incarca).setVisible(true));
        JButton btnSterge = new JButton("Șterge");
        btnSterge.addActionListener(e -> sterge());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnAdauga);
        butoane.add(btnSterge);
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = pentruInstructor ? dao.listeazaPentruInstructor(idProprietar)
                                              : dao.listeazaPentruCursant(idProprietar);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea indisponibilităților:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        model.setRowCount(0);
        for (IndisponibilitateRand i : toateRandurile) {
            String motiv = i.motiv() == null ? "" : i.motiv();
            if (baraCautare.sePotriveste(i.id(), i.data(), i.deLa(), i.panaLa(), motiv)) {
                model.addRow(new Object[]{i.id(), i.data(), i.deLa(), i.panaLa(), motiv});
            }
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
    }

    private void sterge() {
        int rand = tabel.getSelectedRow();
        if (rand < 0) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi un interval din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (Integer) model.getValueAt(rand, 0);
        try {
            service.sterge(pentruInstructor, idProprietar, id);
            incarca();
        } catch (ValidareException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operație imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
