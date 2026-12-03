package com.runtimedynamic.printflow.view;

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
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class FrmSplash extends JFrame {

    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel lblStatus = new JLabel("Cargando módulos del sistema... 0%", SwingConstants.CENTER);
    private int progress = 0;

    public FrmSplash() {
        setTitle("PrintFlow");
        setSize(580, 380);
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
        gbc.insets = new Insets(6, 40, 6, 40);

        JLabel lblCompany = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblCompany.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCompany.setForeground(Color.BLACK);
        gbc.gridy = 0;
        center.add(lblCompany, gbc);

        JLabel lblTitle = new JLabel("PrintFlow", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 38));
        lblTitle.setForeground(Color.WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(22, 40, 4, 40);
        center.add(lblTitle, gbc);

        JLabel lblSub = new JLabel("Sistema de Gestión Integral · Imprenta Autorizada por el SRI", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSub.setForeground(UiHelper.YELLOW);
        gbc.gridy = 2;
        gbc.insets = new Insets(2, 40, 20, 40);
        center.add(lblSub, gbc);

        progressBar.setForeground(UiHelper.CYAN);
        progressBar.setBackground(new Color(220, 225, 230));
        progressBar.setBorderPainted(false);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 50, 6, 50);
        center.add(progressBar, gbc);

        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(Color.WHITE);
        gbc.gridy = 4;
        gbc.insets = new Insets(2, 40, 18, 40);
        center.add(lblStatus, gbc);

        JLabel lblAddress = new JLabel("Tumbaco, Av. Oswaldo Guayasamín Km 16 y Rosa Zárate · Tel: 0984 281 659", SwingConstants.CENTER);
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAddress.setForeground(new Color(190, 215, 235));
        gbc.gridy = 5;
        center.add(lblAddress, gbc);

        root.add(center, BorderLayout.CENTER);
        add(root);

        Timer timer = new Timer(25, e -> {
            progress += 2;
            progressBar.setValue(progress);
            lblStatus.setText("Cargando módulos del sistema... " + progress + "%");
            if (progress >= 100) {
                ((Timer) e.getSource()).stop();
                dispose();
                new FrmLogin().setVisible(true);
            }
        });
        timer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmSplash().setVisible(true));
    }
}
