package com.runtimedynamic.view;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class FlowdeskApp {

    private FlowdeskApp() {}

    public static void main(String[] args) {
        configureLookAndFeel();
        SwingUtilities.invokeLater(
                () -> {
                    MainFrame frame = new MainFrame();
                    frame.setVisible(true);
                });
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
