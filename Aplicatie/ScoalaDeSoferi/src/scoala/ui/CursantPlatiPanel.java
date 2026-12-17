package scoala.ui;

import scoala.dao.PlataDao;
import scoala.model.CursantProfil;
import scoala.model.DosarPlataRand;
import scoala.model.PlataRand;
import scoala.service.PlataService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CursantPlatiPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE_DOSARE = {"ID dosar", "Categorie", "Status",
            "Preț", "Plătit", "Rest de plată"};

    private final CursantProfil cursant;
    private final PlataDao plataDao = new PlataDao();

    private final DefaultTableModel modelDosare = new DefaultTableModel(COLOANE_DOSARE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelDosare = new JTable(modelDosare);

    private final DefaultTableModel modelPlati = new DefaultTableModel(
            new String[]{"Data", "Metodă", "Sumă"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelPlati = new JTable(modelPlati);
    private final JLabel mesajGol = new JLabel(" ");
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE_DOSARE, this::aplicaFiltru);

    private List<DosarPlataRand> toateDosarele = new ArrayList<>();
    private final List<DosarPlataRand> dosare = new ArrayList<>();
    private boolean actualizezTabel;

    public CursantPlatiPanel(CursantProfil cursant) {
        super(new BorderLayout(8, 8));
        this.cursant = cursant;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabelDosare.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDosare.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !actualizezTabel) {
                incarcaPlatile();
            }
        });

        JButton btnPlateste = new JButton("Efectuează plată");
        btnPlateste.addActionListener(e -> plateste());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnPlateste);
        butoane.add(btnReincarca);

        JPanel jos = new JPanel(new BorderLayout(0, 4));
        jos.add(new JLabel("Plățile dosarului selectat:"), BorderLayout.NORTH);
        jos.add(new JScrollPane(tabelPlati), BorderLayout.CENTER);
        jos.add(mesajGol, BorderLayout.SOUTH);

        JSplitPane impartire = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelDosare), jos);
        impartire.setResizeWeight(0.45);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(impartire, BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateDosarele = plataDao.listeazaDosareCuRestPentruCursant(cursant.idCursant());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea dosarelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        DosarPlataRand selectat = dosarSelectat();
        Integer idSelectat = selectat == null ? null : selectat.idDosar();

        actualizezTabel = true;
        try {
            dosare.clear();
            modelDosare.setRowCount(0);
            int reselectat = -1;
            for (DosarPlataRand d : toateDosarele) {
                String pret = PlataService.lei(d.pret());
                String platit = PlataService.lei(d.platit());
                String rest = PlataService.lei(d.rest());
                if (baraCautare.sePotriveste(d.idDosar(), d.codCategorie(), d.status(), pret, platit, rest)) {
                    dosare.add(d);
                    modelDosare.addRow(new Object[]{d.idDosar(), d.codCategorie(), d.status(), pret, platit, rest});
                    if (idSelectat != null && d.idDosar() == idSelectat) {
                        reselectat = dosare.size() - 1;
                    }
                }
            }
            if (reselectat < 0 && dosare.size() == 1) {
                reselectat = 0;
            }
            if (reselectat >= 0) {
                tabelDosare.setRowSelectionInterval(reselectat, reselectat);
            }
        } finally {
            actualizezTabel = false;
        }
        baraCautare.actualizeazaNumarRezultate(dosare.size(), toateDosarele.size());
        incarcaPlatile();
    }

    private void incarcaPlatile() {
        modelPlati.setRowCount(0);
        DosarPlataRand dosar = dosarSelectat();
        if (dosar == null) {
            if (toateDosarele.isEmpty()) {
                mesajGol.setText("Nu ai niciun dosar înregistrat.");
            } else if (dosare.isEmpty()) {
                mesajGol.setText("Niciun dosar nu corespunde căutării.");
            } else {
                mesajGol.setText("Selectează un dosar pentru a vedea plățile.");
            }
            return;
        }
        try {
            for (PlataRand p : plataDao.listeazaPentruDosar(dosar.idDosar())) {
                modelPlati.addRow(new Object[]{p.dataPlata(), p.metoda(), PlataService.lei(p.suma())});
            }
            mesajGol.setText(modelPlati.getRowCount() == 0
                    ? "Nu există plăți înregistrate pentru acest dosar." : " ");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea plăților:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private DosarPlataRand dosarSelectat() {
        int rand = tabelDosare.getSelectedRow();
        return (rand >= 0 && rand < dosare.size()) ? dosare.get(rand) : null;
    }

    private void plateste() {
        DosarPlataRand dosar = dosarSelectat();
        if (dosar == null) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi un dosar din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if ("abandonat".equals(dosar.status())) {
            JOptionPane.showMessageDialog(this, "Dosarul este abandonat, nu se mai pot efectua plăți.",
                    "Plată imposibilă", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dosar.rest().signum() <= 0) {
            JOptionPane.showMessageDialog(this, "Dosarul este deja achitat integral.",
                    "Informație", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new InregistreazaPlataDialog(SwingUtilities.getWindowAncestor(this), dosar, cursant.idCursant(), this::incarca)
                .setVisible(true);
    }
}
