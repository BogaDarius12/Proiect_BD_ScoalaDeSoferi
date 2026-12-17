package scoala.ui;

import javax.swing.*;
import java.awt.BorderLayout;

public class RapoartePanel extends JPanel implements Reincarcabil {

    private final JTabbedPane subtaburi = new JTabbedPane();

    public RapoartePanel() {
        super(new BorderLayout());
        subtaburi.addTab("Vehicule", new RaportVehiculePanel());
        subtaburi.addTab("Plăți", new RaportPlatiPanel());
        subtaburi.addTab("Rezultate examene", new RaportExamenePanel());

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
