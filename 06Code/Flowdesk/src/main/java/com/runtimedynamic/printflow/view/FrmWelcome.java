package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.AuthController;
import com.runtimedynamic.printflow.model.User;
import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class FrmWelcome extends JFrame {

    private final JProgressBar bar = new JProgressBar(0, 100);
    private int value = 0;

    public FrmWelcome() {
        setTitle("Bienvenido - PrintFlow");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiHelper.PRIMARY);
        root.setBorder(BorderFactory.createLineBorder(UiHelper.PRIMARY_DARK, 2));
        root.add(UiHelper.createCmykBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(UiHelper.PRIMARY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 45, 8, 45);

        JLabel lblComp = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblComp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblComp.setForeground(Color.BLACK);
        gbc.gridy = 0;
        center.add(lblComp, gbc);

        User current = AuthController.getCurrentUser();
        String name = current != null ? current.getUsername() : "Usuario";
        JLabel lblHello = new JLabel("¡Hola " + name + "!", SwingConstants.CENTER);
        lblHello.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblHello.setForeground(Color.WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(30, 45, 4, 45);
        center.add(lblHello, gbc);

        JLabel lblPrep = new JLabel("Bienvenido a PrintFlow · Preparando tu panel...", SwingConstants.CENTER);
        lblPrep.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPrep.setForeground(UiHelper.YELLOW);
        gbc.gridy = 2;
        gbc.insets = new Insets(2, 45, 22, 45);
        center.add(lblPrep, gbc);

        bar.setForeground(UiHelper.CYAN);
        gbc.gridy = 3;
        center.add(bar, gbc);

        root.add(center, BorderLayout.CENTER);
        add(root);

        Timer timer = new Timer(20, e -> {
            value += 4;
            bar.setValue(value);
            if (value >= 100) {
                ((Timer) e.getSource()).stop();
                dispose();
                new FrmPrintFlow().setVisible(true);
            }
        });
        timer.start();
    }
}
