package scoala.ui;

import javax.swing.*;
import java.awt.BorderLayout;

/** Tab-ul "Plăți și examene" al administratorului: subtab-uri pentru plăți si examene. */
public class PlatiExamenePanel extends JPanel implements Reincarcabil {

    private final JTabbedPane subtaburi = new JTabbedPane();

    public PlatiExamenePanel() {
        super(new BorderLayout());
        subtaburi.addTab("Plăți", new PlatiPanel());
        subtaburi.addTab("Examene", new JLabel("Aici se programează examenele și se notează rezultatele.",
                SwingConstants.CENTER));

        // la schimbarea subtab-ului, panoul care stie sa se reincarce isi actualizeaza datele
        subtaburi.addChangeListener(e -> incarca());
        add(subtaburi, BorderLayout.CENTER);
    }

    @Override
    public void incarca() {
        if (subtaburi.getSelectedComponent() instanceof Reincarcabil panou) {
            panou.incarca();
        }
    }
}
