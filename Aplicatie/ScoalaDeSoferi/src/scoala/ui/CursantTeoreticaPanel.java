package scoala.ui;

import scoala.dao.SedintaTeoreticaDao;
import scoala.model.CursantProfil;
import scoala.model.SedintaTeoreticaRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Tab-ul cursantului "Sedinte teoretice": cursurile din seriile in care este inscris. */
public class CursantTeoreticaPanel extends JPanel implements Reincarcabil {

    private final CursantProfil cursant;
    private final SedintaTeoreticaDao sedintaDao = new SedintaTeoreticaDao();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Data și ora", "Tema", "Durată (min)", "Sala", "Serie"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JLabel mesajGol = new JLabel(" ");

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

        add(butoane, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(mesajGol, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            model.setRowCount(0);
            for (SedintaTeoreticaRand s : sedintaDao.listeazaPentruCursant(cursant.idCursant())) {
                model.addRow(new Object[]{s.dataOra(), s.tema(), s.durataMinute(), s.sala(), s.codSerie()});
            }
            mesajGol.setText(model.getRowCount() == 0
                    ? "Nu există ședințe teoretice programate pentru seria ta." : " ");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor teoretice:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
