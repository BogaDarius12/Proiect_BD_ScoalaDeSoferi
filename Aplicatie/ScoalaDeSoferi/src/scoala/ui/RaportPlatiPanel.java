package scoala.ui;

import scoala.dao.RaportDao;
import scoala.model.RaportDosarPlataRand;
import scoala.model.RaportPlataIstoricRand;
import scoala.service.PlataService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RaportPlatiPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE_DOSARE = {
            "ID dosar", "Cursant", "Serie", "Categorie", "Status",
            "Preț", "Plătit", "Rest de plată", "Stare plată"
    };
    private static final String[] COLOANE_PLATI = {
            "ID plată", "ID dosar", "Data", "Cursant", "Serie", "Categorie", "Metodă", "Sumă"
    };

    private static final Color FUNDAL_ACHITAT = new Color(222, 245, 227);
    private static final Color TEXT_ACHITAT = new Color(25, 105, 45);
    private static final Color FUNDAL_PARTIAL = new Color(255, 243, 205);
    private static final Color TEXT_PARTIAL = new Color(133, 90, 0);
    private static final Color FUNDAL_NEACHITAT = new Color(255, 222, 222);
    private static final Color TEXT_NEACHITAT = new Color(150, 20, 20);
    private static final Color FUNDAL_ABANDONAT = new Color(235, 235, 235);
    private static final Color TEXT_ABANDONAT = new Color(100, 100, 100);

    private final RaportDao raportDao = new RaportDao();

    private final DefaultTableModel modelDosare = new DefaultTableModel(COLOANE_DOSARE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelDosare = new JTable(modelDosare);

    private final DefaultTableModel modelPlati = new DefaultTableModel(COLOANE_PLATI, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelPlati = new JTable(modelPlati);

    private final JComboBox<String> comboStare = new JComboBox<>(new String[]{
            "Toate", "Cu rest de plată", "Parțial", "Neachitat", "Achitat", "Abandonat"
    });
    private final JComboBox<String> comboMetoda = new JComboBox<>();
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE_DOSARE, this::aplicaFiltru);
    private final JLabel etichetaSumarDosare = new JLabel(" ");
    private final JLabel etichetaSumarPlati = new JLabel(" ");

    private List<RaportDosarPlataRand> toateDosarele = new ArrayList<>();
    private List<RaportPlataIstoricRand> toatePlatile = new ArrayList<>();

    public RaportPlatiPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        comboMetoda.addItem("Toate");
        for (String metoda : PlataService.METODE) {
            comboMetoda.addItem(metoda);
        }
        comboStare.addActionListener(e -> aplicaFiltru());
        comboMetoda.addActionListener(e -> aplicaFiltru());

        tabelDosare.setAutoCreateRowSorter(true);
        tabelDosare.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] latimiDosare = {65, 160, 90, 75, 85, 95, 95, 100, 90};
        for (int i = 0; i < latimiDosare.length; i++) {
            tabelDosare.getColumnModel().getColumn(i).setPreferredWidth(latimiDosare[i]);
        }

        DefaultTableCellRenderer dreapta = new DefaultTableCellRenderer();
        dreapta.setHorizontalAlignment(SwingConstants.RIGHT);
        tabelDosare.getColumnModel().getColumn(5).setCellRenderer(dreapta);
        tabelDosare.getColumnModel().getColumn(6).setCellRenderer(dreapta);
        tabelDosare.getColumnModel().getColumn(7).setCellRenderer(dreapta);
        tabelDosare.getColumnModel().getColumn(8).setCellRenderer(creeazaRendererStarePlata());

        tabelPlati.setAutoCreateRowSorter(true);
        tabelPlati.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] latimiPlati = {60, 65, 95, 160, 90, 75, 115, 100};
        for (int i = 0; i < latimiPlati.length; i++) {
            tabelPlati.getColumnModel().getColumn(i).setPreferredWidth(latimiPlati[i]);
        }
        tabelPlati.getColumnModel().getColumn(7).setCellRenderer(dreapta);

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel controale = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controale.add(new JLabel("Stare plată:"));
        controale.add(comboStare);
        controale.add(new JLabel("Metodă (încasări):"));
        controale.add(comboMetoda);
        controale.add(btnReincarca);

        JPanel jos = new JPanel(new BorderLayout(0, 4));
        jos.add(new JLabel("Încasări înregistrate (pentru dosarele afișate și metoda selectată):"), BorderLayout.NORTH);
        jos.add(new JScrollPane(tabelPlati), BorderLayout.CENTER);

        JSplitPane impartire = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelDosare), jos);
        impartire.setResizeWeight(0.58);

        JPanel sumar = new JPanel(new GridLayout(2, 1, 0, 2));
        sumar.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        sumar.add(etichetaSumarDosare);
        sumar.add(etichetaSumarPlati);

        add(BaraCautarePanel.combinaCuButoane(controale, baraCautare), BorderLayout.NORTH);
        add(impartire, BorderLayout.CENTER);
        add(sumar, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateDosarele = raportDao.listeazaSituatiePlati();
            toatePlatile = raportDao.listeazaToatePlatile();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea raportului de plăți: " + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        String filtruStare = (String) comboStare.getSelectedItem();
        String filtruMetoda = (String) comboMetoda.getSelectedItem();

        modelDosare.setRowCount(0);
        Set<Integer> dosareAfisate = new HashSet<>();

        int nrAchitate = 0;
        int nrPartiale = 0;
        int nrNeachitate = 0;
        int nrAbandonate = 0;
        BigDecimal totalPretActiv = BigDecimal.ZERO;
        BigDecimal totalIncasatDosare = BigDecimal.ZERO;
        BigDecimal totalRestActiv = BigDecimal.ZERO;

        for (RaportDosarPlataRand d : toateDosarele) {
            String starePlata = determinaStarePlata(d);
            if (!sePotrivesteStare(filtruStare, starePlata)) {
                continue;
            }
            String pretTxt = PlataService.lei(d.pret());
            String platitTxt = PlataService.lei(d.platit());
            String restTxt = PlataService.lei(d.rest());

            if (!baraCautare.sePotriveste(d.idDosar(), d.cursant(), d.codSerie(), d.codCategorie(),
                    d.status(), pretTxt, platitTxt, restTxt, starePlata)) {
                continue;
            }

            dosareAfisate.add(d.idDosar());
            modelDosare.addRow(new Object[]{
                    d.idDosar(), d.cursant(), d.codSerie(), d.codCategorie(),
                    d.status(), pretTxt, platitTxt, restTxt, starePlata
            });

            totalIncasatDosare = totalIncasatDosare.add(d.platit());
            if ("Abandonat".equals(starePlata)) {
                nrAbandonate++;
            } else {
                totalPretActiv = totalPretActiv.add(d.pret());
                if (d.rest().signum() > 0) {
                    totalRestActiv = totalRestActiv.add(d.rest());
                }
                if ("Achitat".equals(starePlata)) {
                    nrAchitate++;
                } else if ("Parțial".equals(starePlata)) {
                    nrPartiale++;
                } else {
                    nrNeachitate++;
                }
            }
        }

        modelPlati.setRowCount(0);
        BigDecimal totalPlati = BigDecimal.ZERO;
        BigDecimal totalNumerar = BigDecimal.ZERO;
        BigDecimal totalCard = BigDecimal.ZERO;
        BigDecimal totalTransfer = BigDecimal.ZERO;

        for (RaportPlataIstoricRand p : toatePlatile) {
            if (!dosareAfisate.contains(p.idDosar())) {
                continue;
            }
            if (filtruMetoda != null && !"Toate".equals(filtruMetoda)
                    && !filtruMetoda.equalsIgnoreCase(p.metoda())) {
                continue;
            }
            modelPlati.addRow(new Object[]{
                    p.idPlata(), p.idDosar(), p.dataPlata(), p.cursant(),
                    p.codSerie(), p.codCategorie(), p.metoda(), PlataService.lei(p.suma())
            });
            totalPlati = totalPlati.add(p.suma());
            String m = p.metoda() == null ? "" : p.metoda().toLowerCase();
            if ("numerar".equals(m)) {
                totalNumerar = totalNumerar.add(p.suma());
            } else if ("card".equals(m)) {
                totalCard = totalCard.add(p.suma());
            } else if ("transfer bancar".equals(m)) {
                totalTransfer = totalTransfer.add(p.suma());
            }
        }

        int nrDosare = modelDosare.getRowCount();
        baraCautare.actualizeazaNumarRezultate(nrDosare, toateDosarele.size());

        etichetaSumarDosare.setText("Dosare: " + nrDosare
                + " (achitate: " + nrAchitate + ", parțiale: " + nrPartiale
                + ", neachitate: " + nrNeachitate + ", abandonate: " + nrAbandonate + ")"
                + "   |   Preț (active): " + PlataService.lei(totalPretActiv)
                + "   |   Încasat: " + PlataService.lei(totalIncasatDosare)
                + "   |   Rest de plată (active): " + PlataService.lei(totalRestActiv));

        etichetaSumarPlati.setText("Încasări afișate: " + modelPlati.getRowCount()
                + " — Total: " + PlataService.lei(totalPlati)
                + "   (numerar: " + PlataService.lei(totalNumerar)
                + " | card: " + PlataService.lei(totalCard)
                + " | transfer bancar: " + PlataService.lei(totalTransfer) + ")");
    }

    private static String determinaStarePlata(RaportDosarPlataRand d) {
        if ("abandonat".equals(d.status())) {
            return "Abandonat";
        }
        if (d.rest().signum() <= 0) {
            return "Achitat";
        }
        if (d.platit().signum() == 0) {
            return "Neachitat";
        }
        return "Parțial";
    }

    private static boolean sePotrivesteStare(String filtru, String starePlata) {
        if (filtru == null || "Toate".equals(filtru)) {
            return true;
        }
        if ("Cu rest de plată".equals(filtru)) {
            return "Parțial".equals(starePlata) || "Neachitat".equals(starePlata);
        }
        return filtru.equals(starePlata);
    }

    private static DefaultTableCellRenderer creeazaRendererStarePlata() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String text = value == null ? "" : value.toString();
                    switch (text) {
                        case "Achitat" -> {
                            c.setBackground(FUNDAL_ACHITAT);
                            c.setForeground(TEXT_ACHITAT);
                        }
                        case "Parțial" -> {
                            c.setBackground(FUNDAL_PARTIAL);
                            c.setForeground(TEXT_PARTIAL);
                        }
                        case "Neachitat" -> {
                            c.setBackground(FUNDAL_NEACHITAT);
                            c.setForeground(TEXT_NEACHITAT);
                        }
                        default -> {
                            c.setBackground(FUNDAL_ABANDONAT);
                            c.setForeground(TEXT_ABANDONAT);
                        }
                    }
                }
                return c;
            }
        };
    }
}
