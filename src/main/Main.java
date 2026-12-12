package main;

import javax.swing.SwingUtilities;
import ui.BakeSmartFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BakeSmartFrame().setVisible(true));
    }
}