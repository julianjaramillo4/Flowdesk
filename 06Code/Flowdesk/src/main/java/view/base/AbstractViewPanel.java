package view.base;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import view.theme.BrandTheme;

public abstract class AbstractViewPanel extends JPanel implements IViewPanel {

    private final JPanel statusBanner;
    private final JLabel statusLabel;

    protected AbstractViewPanel() {
        setLayout(new BorderLayout(0, BrandTheme.SPACE_SM));
        setBackground(BrandTheme.BACKGROUND);

        statusBanner = new JPanel(new BorderLayout());
        statusBanner.setVisible(false);
        statusBanner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        statusLabel = new JLabel();
        statusLabel.setFont(BrandTheme.FONT_LABEL);
        statusBanner.add(statusLabel, BorderLayout.CENTER);
    }

    protected JPanel getStatusBanner() {
        return statusBanner;
    }

    protected void showSuccess(String message) {
        displayStatus("[OK] " + message, BrandTheme.SUCCESS_BG, BrandTheme.SUCCESS);
    }

    protected void showError(String message) {
        displayStatus("[ERROR] " + message, BrandTheme.DANGER_BG, BrandTheme.DANGER);
    }

    protected void showInfo(String message) {
        displayStatus("[INFO] " + message, BrandTheme.INFO_BG, BrandTheme.INFO);
    }

    protected void showWarning(String message) {
        displayStatus("[AVISO] " + message, BrandTheme.WARNING_BG, BrandTheme.WARNING);
    }

    private void displayStatus(String text, Color background, Color foreground) {
        statusBanner.setBackground(background);
        statusBanner.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(foreground, 1),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        statusLabel.setForeground(foreground);
        statusLabel.setText(text);
        statusBanner.setVisible(true);
        revalidate();
        repaint();
    }

    @Override
    public void clearStatus() {
        statusBanner.setVisible(false);
        statusLabel.setText("");
    }

    @Override
    public void refreshData() {}
}
