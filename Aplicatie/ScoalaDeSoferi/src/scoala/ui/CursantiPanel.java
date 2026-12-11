package scoala.ui;

import scoala.dao.DosarDao;
import scoala.model.DosarRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Tab-ul "Cursanți": lista dosarelor de inscriere + buton pentru adaugarea unui cursant. */
public class CursantiPanel extends JPanel {

    private final DosarDao dosarDao = new DosarDao();

    // tabel needitabil (celulele nu se pot modifica de mana)
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID dosar", "Cursant", "Utilizator", "Serie", "Categorie",
                    "Status", "Fișă medicală", "Data înscrierii"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };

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

        add(butoane, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        incarca();
    }

    /** Reincarca tabelul din baza de date. */
    private void incarca() {
        try {
            model.setRowCount(0);
            for (DosarRand d : dosarDao.listeaza()) {
                model.addRow(new Object[]{d.idDosar(), d.cursant(), d.numeUtilizator(), d.codSerie(),
                        d.codCategorie(), d.status(), d.fisaMedicala() ? "Da" : "Nu", d.dataInscriere()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea dosarelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
