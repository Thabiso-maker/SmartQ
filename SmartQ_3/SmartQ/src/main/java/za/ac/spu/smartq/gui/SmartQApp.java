package za.ac.spu.smartq.gui;

import javax.swing.*;

/** Application entry point. */
public class SmartQApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}
