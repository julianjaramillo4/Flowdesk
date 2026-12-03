package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.model.User;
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
import javax.swing.Timer;

public class FrmWelcome extends JFrame {

    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private int progress = 0;

    public FrmWelcome() {
        setUndecorated(true);
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        User current = AuthController.getCurrentUser();
        String name = current != null ? current.getUsername() : "Usuario";
        String role = current != null ? AuthController.toRoleLabel(current.getRole()) : "";

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiHelper.PRIMARY);
        root.setBorder(BorderFactory.createLineBorder(UiHelper.PRIMARY_DARK, 2));

        JPanel cmykBar = new JPanel(new GridLayout(1, 4));
        cmykBar.setPreferredSize(new Dimension(520, 6));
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
        center.setBorder(BorderFactory.createEmptyBorder(44, 36, 36, 36));

        JLabel lblBrand = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblBrand.setAlignmentX(CENTER_ALIGNMENT);
        lblBrand.setForeground(new Color(180, 210, 230));
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        UiHelper.setLogo(lblBrand, 110, 44);

        JLabel lblHello = new JLabel("¡Hola " + name + "!", SwingConstants.CENTER);
        lblHello.setAlignmentX(CENTER_ALIGNMENT);
        lblHello.setForeground(Color.WHITE);
        lblHello.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel lblSub = new JLabel("Bienvenido a FlowDesk (" + role + ") · Preparando tu panel...", SwingConstants.CENTER);
        lblSub.setAlignmentX(CENTER_ALIGNMENT);
        lblSub.setForeground(UiHelper.YELLOW);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        progressBar.setMaximumSize(new Dimension(380, 12));
        progressBar.setPreferredSize(new Dimension(380, 12));
        progressBar.setForeground(UiHelper.CYAN);
        progressBar.setBackground(new Color(225, 232, 238));
        progressBar.setBorderPainted(false);

        center.add(lblBrand);
        center.add(Box.createVerticalStrut(32));
        center.add(lblHello);
        center.add(Box.createVerticalStrut(8));
        center.add(lblSub);
        center.add(Box.createVerticalStrut(28));
        center.add(progressBar);

        root.add(center, BorderLayout.CENTER);
        setContentPane(root);

        Timer timer = new Timer(20, e -> {
            progress += 4;
            progressBar.setValue(progress);
            if (progress >= 100) {
                ((Timer) e.getSource()).stop();
                dispose();
                new FrmFlowdesk().setVisible(true);
            }
        });
        timer.start();
    }
}
