package scoala.ui;

import scoala.dao.RaportDao;
import scoala.model.Vehicul;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RaportVehiculePanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {
            "ID", "Marcă", "Model", "Nr. înmatriculare",
            "Expirare ITP", "Status ITP",
            "Expirare asigurare", "Status asigurare",
            "Stare generală"
    };

    private static final Color FUNDAL_EXPIRAT = new Color(255, 222, 222);
    private static final Color TEXT_EXPIRAT = new Color(150, 20, 20);
    private static final Color FUNDAL_CURAND = new Color(255, 243, 205);
    private static final Color TEXT_CURAND = new Color(133, 90, 0);
    private static final Color FUNDAL_VALABIL = new Color(222, 245, 227);
    private static final Color TEXT_VALABIL = new Color(25, 105, 45);
    private static final Color FUNDAL_LIPSA = new Color(235, 235, 235);
    private static final Color TEXT_LIPSA = new Color(100, 100, 100);

    private final RaportDao raportDao = new RaportDao();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JComboBox<String> comboFiltru = new JComboBox<>(new String[]{
            "Toate",
            "Necesită atenție (expirate / curând)",
            "Expirate",
            "Expiră curând",
            "Valabile",
            "Date lipsă"
    });
    private final JComboBox<Integer> comboPrag = new JComboBox<>(new Integer[]{15, 30, 60, 90});
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private final JLabel etichetaSumar = new JLabel(" ");

    private List<Vehicul> toateVehiculele = new ArrayList<>();

    public RaportVehiculePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        comboPrag.setSelectedItem(30);
        comboFiltru.addActionListener(e -> aplicaFiltru());
        comboPrag.addActionListener(e -> aplicaFiltru());

        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] latimi = {40, 100, 100, 120, 95, 145, 115, 145, 105};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        DefaultTableCellRenderer rendererStare = creeazaRendererStare();
        tabel.getColumnModel().getColumn(5).setCellRenderer(rendererStare);
        tabel.getColumnModel().getColumn(7).setCellRenderer(rendererStare);
        tabel.getColumnModel().getColumn(8).setCellRenderer(rendererStare);

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel controale = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controale.add(new JLabel("Stare:"));
        controale.add(comboFiltru);
        controale.add(new JLabel("Prag alertă (zile):"));
        controale.add(comboPrag);
        controale.add(btnReincarca);

        etichetaSumar.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));

        add(BaraCautarePanel.combinaCuButoane(controale, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(etichetaSumar, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateVehiculele = raportDao.listeazaVehiculeExpirari();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea vehiculelor: " + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        int prag = comboPrag.getSelectedItem() instanceof Integer p ? p : 30;
        String filtru = (String) comboFiltru.getSelectedItem();
        LocalDate azi = LocalDate.now();

        model.setRowCount(0);
        int expirate = 0;
        int curand = 0;
        int valabile = 0;
        int lipsa = 0;

        for (Vehicul v : toateVehiculele) {
            Long zileItp = calculeazaZile(v.dataExpirareItp(), azi);
            Long zileAsig = calculeazaZile(v.dataExpirareAsigurare(), azi);

            String dataItp = v.dataExpirareItp() == null ? "-" : v.dataExpirareItp();
            String dataAsig = v.dataExpirareAsigurare() == null ? "-" : v.dataExpirareAsigurare();
            String statusItp = descrieTermen(zileItp, prag);
            String statusAsig = descrieTermen(zileAsig, prag);
            String stareGen = stareGenerala(zileItp, zileAsig, prag);

            if (!sePotrivesteFiltru(filtru, stareGen)) {
                continue;
            }
            if (!baraCautare.sePotriveste(v.id(), v.marca(), v.model(), v.nrInmatriculare(),
                    dataItp, statusItp, dataAsig, statusAsig, stareGen)) {
                continue;
            }

            model.addRow(new Object[]{
                    v.id(), v.marca(), v.model(), v.nrInmatriculare(),
                    dataItp, statusItp, dataAsig, statusAsig, stareGen
            });

            switch (stareGen) {
                case "Expirat" -> expirate++;
                case "Expiră curând" -> curand++;
                case "Valabil" -> valabile++;
                default -> lipsa++;
            }
        }

        int afisate = model.getRowCount();
        baraCautare.actualizeazaNumarRezultate(afisate, toateVehiculele.size());
        etichetaSumar.setText("Vehicule afișate: " + afisate + " / " + toateVehiculele.size()
                + "   |   Expirate: " + expirate
                + "   |   Expiră în ≤ " + prag + " zile: " + curand
                + "   |   Valabile: " + valabile
                + "   |   Date lipsă: " + lipsa);
    }

    private static boolean sePotrivesteFiltru(String filtru, String stareGen) {
        if (filtru == null || "Toate".equals(filtru)) {
            return true;
        }
        return switch (filtru) {
            case "Necesită atenție (expirate / curând)" -> "Expirat".equals(stareGen) || "Expiră curând".equals(stareGen);
            case "Expirate" -> "Expirat".equals(stareGen);
            case "Expiră curând" -> "Expiră curând".equals(stareGen);
            case "Valabile" -> "Valabil".equals(stareGen);
            case "Date lipsă" -> "Incomplet".equals(stareGen);
            default -> true;
        };
    }

    private static Long calculeazaZile(String dataText, LocalDate azi) {
        if (dataText == null || dataText.isBlank()) {
            return null;
        }
        try {
            return ChronoUnit.DAYS.between(azi, LocalDate.parse(dataText.trim()));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String descrieTermen(Long zile, int prag) {
        if (zile == null) {
            return "Nesetat";
        }
        if (zile < -1) {
            return "Expirat (acum " + (-zile) + " zile)";
        }
        if (zile == -1) {
            return "Expirat (ieri)";
        }
        if (zile == 0) {
            return "Expiră azi";
        }
        if (zile == 1) {
            return "Expiră mâine";
        }
        if (zile <= prag) {
            return "Expiră în " + zile + " zile";
        }
        return "Valabil (" + zile + " zile)";
    }

    private static String stareGenerala(Long zileItp, Long zileAsig, int prag) {
        boolean expirat = (zileItp != null && zileItp < 0) || (zileAsig != null && zileAsig < 0);
        if (expirat) {
            return "Expirat";
        }
        boolean curand = (zileItp != null && zileItp <= prag) || (zileAsig != null && zileAsig <= prag);
        if (curand) {
            return "Expiră curând";
        }
        if (zileItp == null || zileAsig == null) {
            return "Incomplet";
        }
        return "Valabil";
    }

    private static DefaultTableCellRenderer creeazaRendererStare() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String text = value == null ? "" : value.toString();
                    if (text.startsWith("Expirat")) {
                        c.setBackground(FUNDAL_EXPIRAT);
                        c.setForeground(TEXT_EXPIRAT);
                    } else if (text.startsWith("Expiră")) {
                        c.setBackground(FUNDAL_CURAND);
                        c.setForeground(TEXT_CURAND);
                    } else if (text.startsWith("Valabil")) {
                        c.setBackground(FUNDAL_VALABIL);
                        c.setForeground(TEXT_VALABIL);
                    } else {
                        c.setBackground(FUNDAL_LIPSA);
                        c.setForeground(TEXT_LIPSA);
                    }
                }
                return c;
            }
        };
    }
}
