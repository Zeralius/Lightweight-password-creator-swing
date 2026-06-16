package org.zeralius.passwordcreator;

import javax.swing.*;

public final class Main {

    private Main() {
        // utility class
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Password Generator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new PasswordGeneratorUI());
        frame.pack();

        // centre on screen
        frame.setLocationRelativeTo(null);

        frame.setVisible(true);
    }
}
