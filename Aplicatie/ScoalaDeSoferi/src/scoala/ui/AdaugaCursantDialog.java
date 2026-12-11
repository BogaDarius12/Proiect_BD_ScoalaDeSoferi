package scoala.ui;

import scoala.dao.CategorieDao;
import scoala.dao.SerieDao;
import scoala.model.CerereInscriere;
import scoala.model.Categorie;
import scoala.model.Serie;
import scoala.service.InscriereService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Formularul de adaugare a unui cursant nou (cont + cursant + dosar). */
public class AdaugaCursantDialog extends JDialog {

    private final JTextField campUtilizator = new JTextField(20);
    private final JPasswordField campParola = new JPasswordField(20);
    private final JTextField campNume = new JTextField(20);
    private final JTextField campPrenume = new JTextField(20);
    private final JTextField campEmail = new JTextField(20);
    private final JTextField campTelefon = new JTextField(20);
    private final JTextField campDataNastere = new JTextField(20);
    private final JComboBox<Serie> comboSerie = new JComboBox<>();
    private final JComboBox<Categorie> comboCategorie = new JComboBox<>();
    private final JCheckBox bifaFisa = new JCheckBox("Fișa medicală depusă");

    private final InscriereService inscriereService = new InscriereService();
    private final Runnable laSucces; // apelat dupa salvare (reincarca tabelul)

    public AdaugaCursantDialog(Window parinte, Runnable laSucces) {
        super(parinte, "Adaugă cursant", ModalityType.APPLICATION_MODAL);
        this.laSucces = laSucces;

        incarcaListe();

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Nume *", campNume);
        rand = adaugaRand(panou, g, rand, "Prenume *", campPrenume);
        rand = adaugaRand(panou, g, rand, "Data nașterii * (AAAA-LL-ZZ)", campDataNastere);
        rand = adaugaRand(panou, g, rand, "Email", campEmail);
        rand = adaugaRand(panou, g, rand, "Telefon", campTelefon);
        rand = adaugaRand(panou, g, rand, "Nume utilizator *", campUtilizator);
        rand = adaugaRand(panou, g, rand, "Parolă inițială *", campParola);
        rand = adaugaRand(panou, g, rand, "Serie *", comboSerie);
        rand = adaugaRand(panou, g, rand, "Categorie *", comboCategorie);
        rand = adaugaRand(panou, g, rand, "", bifaFisa);

        JButton btnSalveaza = new JButton("Salvează");
        btnSalveaza.addActionListener(e -> salveaza());
        JButton btnAnuleaza = new JButton("Anulează");
        btnAnuleaza.addActionListener(e -> dispose());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butoane.add(btnAnuleaza);
        butoane.add(btnSalveaza);

        add(panou, BorderLayout.CENTER);
        add(butoane, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnSalveaza);
        pack();
        setLocationRelativeTo(parinte);
    }

    private int adaugaRand(JPanel panou, GridBagConstraints g, int rand, String eticheta, JComponent camp) {
        g.gridy = rand;
        g.gridx = 0;
        panou.add(new JLabel(eticheta), g);
        g.gridx = 1;
        panou.add(camp, g);
        return rand + 1;
    }

    /** Umple listele derulante cu seriile si categoriile din baza de date. */
    private void incarcaListe() {
        try {
            for (Serie s : new SerieDao().listeaza()) {
                comboSerie.addItem(s);
            }
            for (Categorie c : new CategorieDao().listeaza()) {
                comboCategorie.addItem(c);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea seriilor/categoriilor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salveaza() {
        CerereInscriere cerere = new CerereInscriere(
                campUtilizator.getText(), new String(campParola.getPassword()),
                campNume.getText(), campPrenume.getText(),
                campEmail.getText(), campTelefon.getText(), campDataNastere.getText(),
                (Serie) comboSerie.getSelectedItem(),
                (Categorie) comboCategorie.getSelectedItem(),
                bifaFisa.isSelected());
        try {
            inscriereService.inscrieCursantNou(cerere);
            JOptionPane.showMessageDialog(this, "Cursant adăugat cu succes.");
            laSucces.run();
            dispose();
        } catch (ValidareException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Date invalide", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + ex.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
