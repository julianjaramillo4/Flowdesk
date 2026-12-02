package com.runtimedynamic.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

public class SplashPanel extends AbstractViewPanel {

    public static final String VIEW_KEY = "SPLASH";

    private final JProgressBar progressBar;
    private final JLabel statusText;
    private final BrandTheme.StyledButton startButton;

    public SplashPanel(Runnable onStart) {
        setLayout(new BorderLayout());
        setBackground(BrandTheme.BACKGROUND);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BrandTheme.BACKGROUND);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BrandTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER, 1));
        card.setPreferredSize(new Dimension(680, 500));

        JPanel heroHeader = new JPanel(new BorderLayout());
        heroHeader.setBackground(BrandTheme.PRIMARY);

        JPanel logoBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 26));
        logoBox.setOpaque(false);
        logoBox.add(BrandTheme.createLogoPanel(true, false));
        heroHeader.add(logoBox, BorderLayout.CENTER);
        heroHeader.add(BrandTheme.createCmykRibbon(6), BorderLayout.SOUTH);

        card.add(heroHeader, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BrandTheme.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(30, 44, 24, 44));

        JLabel sloganLabel = new JLabel("Servicio de Calidad");
        sloganLabel.setFont(BrandTheme.FONT_TITLE);
        sloganLabel.setForeground(BrandTheme.DANGER);
        sloganLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(sloganLabel);

        JLabel subtitleLabel = new JLabel("FlowDesk · Atencion y Gestion de Clientes");
        subtitleLabel.setFont(BrandTheme.FONT_SUBTITLE);
        subtitleLabel.setForeground(BrandTheme.TEXT_PRIMARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(Box.createVerticalStrut(6));
        body.add(subtitleLabel);

        body.add(Box.createVerticalStrut(24));

        statusText = new JLabel("Preparando sistema...", SwingConstants.CENTER);
        statusText.setFont(BrandTheme.FONT_SMALL);
        statusText.setForeground(BrandTheme.TEXT_MUTED);
        statusText.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(statusText);

        body.add(Box.createVerticalStrut(10));

        progressBar = new JProgressBar(0, 100);
        progressBar.setIndeterminate(true);
        progressBar.setForeground(BrandTheme.ACCENT_CYAN);
        progressBar.setBackground(BrandTheme.PRIMARY_SOFT);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(380, 8));
        progressBar.setMaximumSize(new Dimension(380, 8));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(progressBar);

        body.add(Box.createVerticalStrut(24));

        startButton = BrandTheme.createButton("Comenzar", BrandTheme.ButtonVariant.PRIMARY);
        startButton.setPreferredSize(new Dimension(220, 44));
        startButton.setMaximumSize(new Dimension(220, 44));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setEnabled(false);
        startButton.addActionListener(event -> onStart.run());
        body.add(startButton);

        body.add(Box.createVerticalGlue());
        body.add(Box.createVerticalStrut(18));

        JSeparator separator = new JSeparator();
        separator.setForeground(BrandTheme.BORDER);
        separator.setMaximumSize(new Dimension(540, 1));
        body.add(separator);

        body.add(Box.createVerticalStrut(12));

        JLabel addressLabel =
                new JLabel(
                        "Tumbaco, Av. Oswaldo Guayasamin Km 16 y Rosa Zarate · Quito - Ecuador");
        addressLabel.setFont(BrandTheme.FONT_SMALL);
        addressLabel.setForeground(BrandTheme.TEXT_MUTED);
        addressLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(addressLabel);

        JLabel phoneLabel = new JLabel("Telefonos: 0984 281 659 / 0984 717 076");
        phoneLabel.setFont(BrandTheme.FONT_SMALL);
        phoneLabel.setForeground(BrandTheme.TEXT_MUTED);
        phoneLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(Box.createVerticalStrut(4));
        body.add(phoneLabel);

        card.add(body, BorderLayout.CENTER);
        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    public void markReady() {
        progressBar.setIndeterminate(false);
        progressBar.setValue(100);
        statusText.setText("Sistema listo");
        statusText.setForeground(BrandTheme.SUCCESS);
        startButton.setEnabled(true);
        startButton.requestFocusInWindow();
    }

    @Override
    public String getViewKey() {
        return VIEW_KEY;
    }

    @Override
    public String getViewTitle() {
        return "Imprenta Tumbaco - FlowDesk";
    }
}
