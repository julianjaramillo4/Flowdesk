package view;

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
import view.base.AbstractViewPanel;
import view.components.BrandButton;
import view.components.ImprentaLogoPanel;
import view.theme.BrandTheme;

public class SplashPanel extends AbstractViewPanel {

    public static final String VIEW_KEY = "SPLASH";

    private final JProgressBar progressBar;
    private final JLabel connectionBadge;
    private final BrandButton continueButton;

    public SplashPanel(Runnable onContinue) {
        setLayout(new BorderLayout());
        setBackground(BrandTheme.BACKGROUND);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BrandTheme.BACKGROUND);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BrandTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER, 1));
        card.setPreferredSize(new Dimension(640, 500));

        card.add(BrandTheme.createCmykRibbon(6), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BrandTheme.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(28, 40, 24, 40));

        JPanel logoHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoHolder.setOpaque(false);
        logoHolder.add(new ImprentaLogoPanel(false, false));
        logoHolder.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(logoHolder);

        JLabel sloganLabel = new JLabel("Servicio de Calidad — Sistema de Gestion FlowDesk");
        sloganLabel.setFont(BrandTheme.FONT_SUBTITLE);
        sloganLabel.setForeground(BrandTheme.DANGER);
        sloganLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(Box.createVerticalStrut(4));
        body.add(sloganLabel);

        JLabel descLabel =
                new JLabel(
                        "Plataforma empresarial de clientes, pedidos y gestion administrativa");
        descLabel.setFont(BrandTheme.FONT_BODY);
        descLabel.setForeground(BrandTheme.TEXT_MUTED);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(Box.createVerticalStrut(8));
        body.add(descLabel);

        body.add(Box.createVerticalStrut(20));

        connectionBadge = new JLabel("Conectando con MongoDB Atlas...", SwingConstants.CENTER);
        connectionBadge.setFont(BrandTheme.FONT_LABEL);
        connectionBadge.setForeground(BrandTheme.INFO);
        connectionBadge.setOpaque(true);
        connectionBadge.setBackground(BrandTheme.INFO_BG);
        connectionBadge.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BrandTheme.ACCENT_CYAN, 1),
                        BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        connectionBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(connectionBadge);

        body.add(Box.createVerticalStrut(14));

        progressBar = new JProgressBar(0, 100);
        progressBar.setIndeterminate(true);
        progressBar.setForeground(BrandTheme.PRIMARY);
        progressBar.setBackground(BrandTheme.PRIMARY_SOFT);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(420, 8));
        progressBar.setMaximumSize(new Dimension(420, 8));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(progressBar);

        body.add(Box.createVerticalStrut(22));

        continueButton = new BrandButton("Ingresar al Sistema", BrandButton.Variant.PRIMARY);
        continueButton.setPreferredSize(new Dimension(240, 44));
        continueButton.setMaximumSize(new Dimension(240, 44));
        continueButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        continueButton.setEnabled(false);
        continueButton.addActionListener(event -> onContinue.run());
        body.add(continueButton);

        body.add(Box.createVerticalStrut(22));

        JSeparator separator = new JSeparator();
        separator.setForeground(BrandTheme.BORDER);
        separator.setMaximumSize(new Dimension(520, 1));
        body.add(separator);

        body.add(Box.createVerticalStrut(12));

        JLabel teamLabel =
                new JLabel(
                        "Equipo ESPE POO: Cristopher Guanuna · Cristopher Lanchimba · Julian Jaramillo");
        teamLabel.setFont(BrandTheme.FONT_SMALL);
        teamLabel.setForeground(BrandTheme.TEXT_PRIMARY);
        teamLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(teamLabel);

        JLabel addressLabel =
                new JLabel(
                        "Tumbaco, Av. Oswaldo Guayasamin Km 16 y Rosa Zarate · Tel: 0984 281 659 · Quito - Ecuador");
        addressLabel.setFont(BrandTheme.FONT_SMALL);
        addressLabel.setForeground(BrandTheme.TEXT_MUTED);
        addressLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(Box.createVerticalStrut(6));
        body.add(addressLabel);

        card.add(body, BorderLayout.CENTER);
        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    public void markReady(boolean mongoConnected, String statusMessage) {
        progressBar.setIndeterminate(false);
        progressBar.setValue(100);
        if (mongoConnected) {
            connectionBadge.setText("BD Activa: " + statusMessage);
            connectionBadge.setForeground(BrandTheme.SUCCESS);
            connectionBadge.setBackground(BrandTheme.SUCCESS_BG);
            connectionBadge.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BrandTheme.SUCCESS, 1),
                            BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        } else {
            connectionBadge.setText(statusMessage);
            connectionBadge.setForeground(BrandTheme.WARNING);
            connectionBadge.setBackground(BrandTheme.WARNING_BG);
            connectionBadge.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BrandTheme.WARNING, 1),
                            BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        }
        continueButton.setEnabled(true);
        continueButton.requestFocusInWindow();
    }

    @Override
    public String getViewKey() {
        return VIEW_KEY;
    }

    @Override
    public String getViewTitle() {
        return "Bienvenida - Imprenta Tumbaco";
    }
}
