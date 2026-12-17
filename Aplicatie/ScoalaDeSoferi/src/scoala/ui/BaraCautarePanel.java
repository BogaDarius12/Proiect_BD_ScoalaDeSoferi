package scoala.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public class BaraCautarePanel extends JPanel {

    private static final String TOATE_COLOANELE = "Toate coloanele";
    private static final Pattern DIACRITICE = Pattern.compile("\\p{M}");

    private final JTextField campCautare = new JTextField(20);
    private final JComboBox<String> comboColoana = new JComboBox<>();
    private final JButton btnSterge = new JButton("Șterge");
    private final JLabel etichetaRezultate = new JLabel("");
    private final Runnable laSchimbare;

    public BaraCautarePanel(String[] coloane, Runnable laSchimbare) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 2));
        this.laSchimbare = laSchimbare;

        campCautare.putClientProperty("JTextField.placeholderText", "Caută în tabel...");
        campCautare.setToolTipText("Filtrare în timp real (funcționează cu sau fără diacritice; Esc golește căutarea)");

        comboColoana.addItem(TOATE_COLOANELE);
        if (coloane != null) {
            for (String col : coloane) {
                comboColoana.addItem(col);
            }
        }

        btnSterge.setEnabled(false);
        btnSterge.setToolTipText("Golește textul de căutare");
        btnSterge.addActionListener(e -> goleste());

        etichetaRezultate.setForeground(new Color(90, 90, 90));

        campCautare.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                notifica();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                notifica();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                notifica();
            }
        });
        campCautare.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE && !campCautare.getText().isEmpty()) {
                    goleste();
                }
            }
        });
        comboColoana.addActionListener(e -> notifica());

        add(new JLabel("Caută:"));
        add(campCautare);
        add(new JLabel("în:"));
        add(comboColoana);
        add(btnSterge);
        add(etichetaRezultate);
    }

    public String text() {
        return campCautare.getText().trim();
    }

    public int indexColoana() {
        return comboColoana.getSelectedIndex() - 1;
    }

    public void goleste() {
        campCautare.setText("");
        campCautare.requestFocusInWindow();
    }

    public boolean sePotriveste(Object... valori) {
        String cautat = normalizeaza(text());
        if (cautat.isEmpty()) {
            return true;
        }
        String[] cuvinte = cautat.split("\\s+");
        int idx = indexColoana();
        if (idx >= 0) {
            if (idx >= valori.length) {
                return false;
            }
            String continut = normalizeaza(valori[idx]);
            for (String cuvant : cuvinte) {
                if (!continut.contains(cuvant)) {
                    return false;
                }
            }
            return true;
        }
        StringBuilder toate = new StringBuilder();
        for (Object val : valori) {
            if (val != null) {
                toate.append(normalizeaza(val)).append(' ');
            }
        }
        String continutComplet = toate.toString();
        for (String cuvant : cuvinte) {
            if (!continutComplet.contains(cuvant)) {
                return false;
            }
        }
        return true;
    }

    public void actualizeazaNumarRezultate(int afisate, int total) {
        if (text().isEmpty()) {
            etichetaRezultate.setText("");
        } else {
            String cuvant = afisate == 1 ? "rând" : "rânduri";
            etichetaRezultate.setText(afisate + " / " + total + " " + cuvant);
        }
    }

    public static JPanel combinaCuButoane(JPanel butoane, BaraCautarePanel bara) {
        JPanel sus = new JPanel(new BorderLayout(0, 2));
        sus.add(butoane, BorderLayout.NORTH);
        sus.add(bara, BorderLayout.SOUTH);
        return sus;
    }

    private void notifica() {
        btnSterge.setEnabled(!campCautare.getText().isEmpty());
        if (laSchimbare != null) {
            laSchimbare.run();
        }
    }

    private static String normalizeaza(Object valoare) {
        if (valoare == null) {
            return "";
        }
        String normalizat = Normalizer.normalize(valoare.toString(), Normalizer.Form.NFD);
        return DIACRITICE.matcher(normalizat).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
