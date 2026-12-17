package scoala.ui;

import javax.swing.*;
import java.awt.BorderLayout;

public class PlatiExamenePanel extends JPanel implements Reincarcabil {

    private final JTabbedPane subtaburi = new JTabbedPane();

    public PlatiExamenePanel() {
        super(new BorderLayout());
        subtaburi.addTab("Plăți", new PlatiPanel());
        subtaburi.addTab("Examene", new ExamenePanel());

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
