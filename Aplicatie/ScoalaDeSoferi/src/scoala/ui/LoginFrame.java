package scoala.ui;

import scoala.model.Cont;
import scoala.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;

/** Fereastra de logare. */
public class LoginFrame extends JFrame {

    private final JTextField campUtilizator = new JTextField(18);
    private final JPasswordField campParola = new JPasswordField(18);
    private final JLabel etichetaEroare = new JLabel(" ");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("Școala de șoferi - Autentificare");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel titlu = new JLabel("Autentificare", SwingConstants.CENTER);
        titlu.setFont(titlu.getFont().deriveFont(Font.BOLD, 20f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panou.add(titlu, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 1;
        panou.add(new JLabel("Utilizator:"), g);
        g.gridx = 1;
        panou.add(campUtilizator, g);

        g.gridx = 0; g.gridy = 2;
        panou.add(new JLabel("Parolă:"), g);
        g.gridx = 1;
        panou.add(campParola, g);

        etichetaEroare.setForeground(Color.RED);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        panou.add(etichetaEroare, g);

        JButton btnLogin = new JButton("Autentificare");
        btnLogin.addActionListener(e -> incearcaLogin());
        g.gridy = 4;
        panou.add(btnLogin, g);

        getRootPane().setDefaultButton(btnLogin); // Enter = click pe buton
        setContentPane(panou);
        pack();
        setResizable(false);
    }

    private void incearcaLogin() {
        char[] parola = campParola.getPassword();
        try {
            Optional<Cont> cont = authService.autentifica(campUtilizator.getText(), new String(parola));
            if (cont.isPresent()) {
                Navigator.afiseazaDashboard(cont.get());
            } else {
                etichetaEroare.setText("Utilizator sau parolă incorecte.");
                campParola.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Eroare la baza de date:\n" + ex.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(parola, '\0'); // stergem parola din memorie
        }
    }
}
