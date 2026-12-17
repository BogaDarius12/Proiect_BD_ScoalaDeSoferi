package scoala.ui;

import scoala.dao.ExamenDao;
import scoala.model.ExamenRand;
import scoala.service.ExamenService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class RaportExamenePanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE_EXAMENE = {
            "ID", "ID dosar", "Cursant", "Categorie", "Serie", "Tip examen", "Data", "Rezultat"
    };
    private static final String[] COLOANE_STATS = {
            "Categorie", "Tip examen", "Total", "Admiși", "Respinși", "Absenți", "Programați", "Rată promovare"
    };

    private static final Color FUNDAL_ADMIS = new Color(222, 245, 227);
    private static final Color TEXT_ADMIS = new Color(25, 105, 45);
    private static final Color FUNDAL_RESPINS = new Color(255, 222, 222);
    private static final Color TEXT_RESPINS = new Color(150, 20, 20);
    private static final Color FUNDAL_ABSENT = new Color(255, 243, 205);
    private static final Color TEXT_ABSENT = new Color(133, 90, 0);
    private static final Color FUNDAL_PROGRAMAT = new Color(225, 236, 250);
    private static final Color TEXT_PROGRAMAT = new Color(35, 70, 130);

    private record CheieStats(String categorie, String tip) implements Comparable<CheieStats> {
        @Override
        public int compareTo(CheieStats alta) {
            int cmp = categorie.compareTo(alta.categorie);
            return cmp != 0 ? cmp : tip.compareTo(alta.tip);
        }
    }

    private final ExamenDao examenDao = new ExamenDao();

    private final DefaultTableModel modelExamene = new DefaultTableModel(COLOANE_EXAMENE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelExamene = new JTable(modelExamene);

    private final DefaultTableModel modelStats = new DefaultTableModel(COLOANE_STATS, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelStats = new JTable(modelStats);

    private final JComboBox<String> comboTip = new JComboBox<>(new String[]{
            "Toate", ExamenService.etichetaTip(ExamenService.TIP_TEORETIC),
            ExamenService.etichetaTip(ExamenService.TIP_PRACTIC)
    });
    private final JComboBox<String> comboRezultat = new JComboBox<>();
    private final JComboBox<String> comboCategorie = new JComboBox<>(new String[]{"Toate"});
    private final JComboBox<String> comboSerie = new JComboBox<>(new String[]{"Toate"});
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE_EXAMENE, this::aplicaFiltru);
    private final JLabel etichetaSumar = new JLabel(" ");

    private List<ExamenRand> toateExamenele = new ArrayList<>();
    private boolean actualizezFiltre;

    public RaportExamenePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        comboRezultat.addItem("Toate");
        for (String r : ExamenService.REZULTATE) {
            comboRezultat.addItem(r);
        }
        comboRezultat.addItem("programat");

        comboTip.addActionListener(e -> {
            if (!actualizezFiltre) {
                aplicaFiltru();
            }
        });
        comboRezultat.addActionListener(e -> {
            if (!actualizezFiltre) {
                aplicaFiltru();
            }
        });
        comboCategorie.addActionListener(e -> {
            if (!actualizezFiltre) {
                aplicaFiltru();
            }
        });
        comboSerie.addActionListener(e -> {
            if (!actualizezFiltre) {
                aplicaFiltru();
            }
        });

        tabelExamene.setAutoCreateRowSorter(true);
        tabelExamene.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] latimi = {45, 65, 165, 75, 95, 120, 95, 95};
        for (int i = 0; i < latimi.length; i++) {
            tabelExamene.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }
        tabelExamene.getColumnModel().getColumn(7).setCellRenderer(creeazaRendererRezultat());

        tabelStats.setAutoCreateRowSorter(true);
        tabelStats.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableCellRenderer dreapta = new DefaultTableCellRenderer();
        dreapta.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 2; i < COLOANE_STATS.length; i++) {
            tabelStats.getColumnModel().getColumn(i).setCellRenderer(dreapta);
        }

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel controale = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controale.add(new JLabel("Tip:"));
        controale.add(comboTip);
        controale.add(new JLabel("Rezultat:"));
        controale.add(comboRezultat);
        controale.add(new JLabel("Categorie:"));
        controale.add(comboCategorie);
        controale.add(new JLabel("Serie:"));
        controale.add(comboSerie);
        controale.add(btnReincarca);

        JPanel jos = new JPanel(new BorderLayout(0, 4));
        jos.add(new JLabel("Statistici pe categorie și tip examen (din rezultatele afișate):"), BorderLayout.NORTH);
        jos.add(new JScrollPane(tabelStats), BorderLayout.CENTER);

        JSplitPane impartire = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelExamene), jos);
        impartire.setResizeWeight(0.65);

        etichetaSumar.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));

        add(BaraCautarePanel.combinaCuButoane(controale, baraCautare), BorderLayout.NORTH);
        add(impartire, BorderLayout.CENTER);
        add(etichetaSumar, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateExamenele = examenDao.listeazaAdmin();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea rezultatelor la examene: " + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        actualizeazaOptiuniFiltre();
        aplicaFiltru();
    }

    private void actualizeazaOptiuniFiltre() {
        Set<String> categorii = new TreeSet<>();
        Set<String> serii = new TreeSet<>();
        for (ExamenRand ex : toateExamenele) {
            if (ex.codCategorie() != null) {
                categorii.add(ex.codCategorie());
            }
            if (ex.codSerie() != null) {
                serii.add(ex.codSerie());
            }
        }

        actualizezFiltre = true;
        try {
            repopuleazaCombo(comboCategorie, categorii);
            repopuleazaCombo(comboSerie, serii);
        } finally {
            actualizezFiltre = false;
        }
    }

    private static void repopuleazaCombo(JComboBox<String> combo, Set<String> valori) {
        String selectat = (String) combo.getSelectedItem();
        combo.removeAllItems();
        combo.addItem("Toate");
        for (String v : valori) {
            combo.addItem(v);
        }
        if (selectat != null && valori.contains(selectat)) {
            combo.setSelectedItem(selectat);
        } else {
            combo.setSelectedIndex(0);
        }
    }

    private void aplicaFiltru() {
        String filtruTip = (String) comboTip.getSelectedItem();
        String filtruRez = (String) comboRezultat.getSelectedItem();
        String filtruCat = (String) comboCategorie.getSelectedItem();
        String filtruSerie = (String) comboSerie.getSelectedItem();

        modelExamene.setRowCount(0);
        Map<CheieStats, int[]> stats = new TreeMap<>();

        int totalAdmisi = 0;
        int totalRespinsi = 0;
        int totalAbsenti = 0;
        int totalProgramati = 0;

        for (ExamenRand ex : toateExamenele) {
            String tip = ExamenService.etichetaTip(ex.tipExamen());
            String rez = ex.rezultat() == null ? "programat" : ex.rezultat();

            if (filtruTip != null && !"Toate".equals(filtruTip) && !filtruTip.equals(tip)) {
                continue;
            }
            if (filtruRez != null && !"Toate".equals(filtruRez) && !filtruRez.equalsIgnoreCase(rez)) {
                continue;
            }
            if (filtruCat != null && !"Toate".equals(filtruCat) && !filtruCat.equals(ex.codCategorie())) {
                continue;
            }
            if (filtruSerie != null && !"Toate".equals(filtruSerie) && !filtruSerie.equals(ex.codSerie())) {
                continue;
            }
            if (!baraCautare.sePotriveste(ex.idExamen(), ex.idDosar(), ex.cursant(), ex.codCategorie(),
                    ex.codSerie(), tip, ex.dataExamen(), rez)) {
                continue;
            }

            modelExamene.addRow(new Object[]{
                    ex.idExamen(), ex.idDosar(), ex.cursant(), ex.codCategorie(),
                    ex.codSerie(), tip, ex.dataExamen(), rez
            });

            CheieStats cheie = new CheieStats(ex.codCategorie(), ex.tipExamen());
            int[] contoare = stats.computeIfAbsent(cheie, k -> new int[4]);
            switch (rez) {
                case "admis" -> {
                    totalAdmisi++;
                    contoare[0]++;
                }
                case "respins" -> {
                    totalRespinsi++;
                    contoare[1]++;
                }
                case "absent" -> {
                    totalAbsenti++;
                    contoare[2]++;
                }
                default -> {
                    totalProgramati++;
                    contoare[3]++;
                }
            }
        }

        modelStats.setRowCount(0);
        for (Map.Entry<CheieStats, int[]> entry : stats.entrySet()) {
            CheieStats cheie = entry.getKey();
            int[] c = entry.getValue();
            int total = c[0] + c[1] + c[2] + c[3];
            modelStats.addRow(new Object[]{
                    cheie.categorie(),
                    ExamenService.etichetaTip(cheie.tip()),
                    total, c[0], c[1], c[2], c[3],
                    formateazaRata(c[0], c[1])
            });
        }

        int afisate = modelExamene.getRowCount();
        baraCautare.actualizeazaNumarRezultate(afisate, toateExamenele.size());
        etichetaSumar.setText("Examene afișate: " + afisate + " / " + toateExamenele.size()
                + "   |   Admiși: " + totalAdmisi
                + "   |   Respinși: " + totalRespinsi
                + "   |   Absenți: " + totalAbsenti
                + "   |   Programați: " + totalProgramati
                + "   |   Rată promovare (din evaluați): " + formateazaRata(totalAdmisi, totalRespinsi));
    }

    private static String formateazaRata(int admisi, int respinsi) {
        int evaluati = admisi + respinsi;
        if (evaluati == 0) {
            return "-";
        }
        double procent = (admisi * 100.0) / evaluati;
        return String.format(Locale.ROOT, "%.1f%% (%d/%d)", procent, admisi, evaluati);
    }

    private static DefaultTableCellRenderer creeazaRendererRezultat() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String text = value == null ? "" : value.toString();
                    switch (text) {
                        case "admis" -> {
                            c.setBackground(FUNDAL_ADMIS);
                            c.setForeground(TEXT_ADMIS);
                        }
                        case "respins" -> {
                            c.setBackground(FUNDAL_RESPINS);
                            c.setForeground(TEXT_RESPINS);
                        }
                        case "absent" -> {
                            c.setBackground(FUNDAL_ABSENT);
                            c.setForeground(TEXT_ABSENT);
                        }
                        default -> {
                            c.setBackground(FUNDAL_PROGRAMAT);
                            c.setForeground(TEXT_PROGRAMAT);
                        }
                    }
                }
                return c;
            }
        };
    }
}
