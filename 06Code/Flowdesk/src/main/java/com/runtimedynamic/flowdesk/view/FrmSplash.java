package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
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
        setUndecorated(true);
        setSize(580, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiHelper.PRIMARY);
        root.setBorder(BorderFactory.createLineBorder(UiHelper.PRIMARY_DARK, 2));

        JPanel cmykBar = new JPanel(new GridLayout(1, 4));
        cmykBar.setPreferredSize(new Dimension(580, 6));
        JPanel pCyan = new JPanel();
        pCyan.setBackground(UiHelper.CYAN);
        JPanel pMagenta = new JPanel();
        pMagenta.setBackground(UiHelper.MAGENTA);
        JPanel pYellow = new JPanel();
        pYellow.setBackground(UiHelper.YELLOW);
        JPanel pKey = new JPanel();
        pKey.setBackground(UiHelper.PRIMARY_DARK);
        cmykBar.add(pCyan);
        cmykBar.add(pMagenta);
        cmykBar.add(pYellow);
        cmykBar.add(pKey);
        root.add(cmykBar, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(38, 40, 28, 40));

        JLabel lblBrand = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblBrand.setAlignmentX(CENTER_ALIGNMENT);
        lblBrand.setForeground(new Color(180, 210, 230));
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        UiHelper.setLogo(lblBrand, 120, 48);

        JLabel lblTitle = new JLabel("FlowDesk", SwingConstants.CENTER);
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));

        JLabel lblSubtitle = new JLabel("Sistema de Gestión Integral · Imprenta Autorizada por el SRI", SwingConstants.CENTER);
        lblSubtitle.setAlignmentX(CENTER_ALIGNMENT);
        lblSubtitle.setForeground(UiHelper.YELLOW);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        progressBar.setMaximumSize(new Dimension(440, 14));
        progressBar.setPreferredSize(new Dimension(440, 14));
        progressBar.setForeground(UiHelper.CYAN);
        progressBar.setBackground(new Color(225, 232, 238));
        progressBar.setBorderPainted(false);

        lblStatus.setAlignmentX(CENTER_ALIGNMENT);
        lblStatus.setForeground(new Color(210, 228, 240));
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel lblFooter = new JLabel("Tumbaco, Av. Oswaldo Guayasamín Km 16 y Rosa Zárate · Tel: 0984 281 659", SwingConstants.CENTER);
        lblFooter.setAlignmentX(CENTER_ALIGNMENT);
        lblFooter.setForeground(new Color(170, 200, 220));
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        center.add(lblBrand);
        center.add(Box.createVerticalStrut(24));
        center.add(lblTitle);
        center.add(Box.createVerticalStrut(6));
        center.add(lblSubtitle);
        center.add(Box.createVerticalStrut(28));
        center.add(progressBar);
        center.add(Box.createVerticalStrut(10));
        center.add(lblStatus);
        center.add(Box.createVerticalStrut(22));
        center.add(lblFooter);

        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
        startLoading();
    }

    private void startLoading() {
        Timer timer = new Timer(25, e -> {
            progress += 2;
            progressBar.setValue(progress);
            lblStatus.setText("Cargando módulos del sistema... " + Math.min(progress, 100) + "%");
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
