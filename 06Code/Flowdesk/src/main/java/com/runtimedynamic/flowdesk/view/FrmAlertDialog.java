package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.Icon;
import javax.swing.SwingUtilities;

public class FrmAlertDialog extends javax.swing.JDialog {

    public static final String TYPE_INFO = "INFO";
    public static final String TYPE_SUCCESS = "SUCCESS";
    public static final String TYPE_WARNING = "WARNING";
    public static final String TYPE_ERROR = "ERROR";

    private boolean confirmed = false;

    public FrmAlertDialog(Window owner, String title, String message, String type, boolean confirmMode, String primaryText, String secondaryText) {
        super(owner, title == null || title.isBlank() ? "Aviso - FlowDesk" : title, ModalityType.APPLICATION_MODAL);
        initComponents();
        lblTitle.setText(title == null || title.isBlank() ? "Aviso del Sistema" : title);
        String escaped = (message == null ? "" : message)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
        lblMessage.setText("<html><body style='width:310px'>" + escaped + "</body></html>");

        Color badgeColor = switch (type == null ? TYPE_INFO : type) {
            case TYPE_ERROR -> UiHelper.DANGER;
            case TYPE_WARNING -> UiHelper.WARNING_BORDER;
            case TYPE_SUCCESS -> UiHelper.SUCCESS;
            default -> UiHelper.CYAN;
        };
        lblIcon.setIcon(createBadgeIcon(type, badgeColor));
        if (TYPE_ERROR.equals(type)) {
            btnPrimary.setBackground(UiHelper.DANGER);
        } else if (TYPE_WARNING.equals(type)) {
            btnPrimary.setBackground(new Color(180, 110, 0));
        } else if (TYPE_SUCCESS.equals(type)) {
            btnPrimary.setBackground(UiHelper.SUCCESS);
        }

        btnPrimary.setText(primaryText == null || primaryText.isBlank() ? "Aceptar" : primaryText);
        btnSecondary.setText(secondaryText == null || secondaryText.isBlank() ? "Cancelar" : secondaryText);
        btnSecondary.setVisible(confirmMode);

        UiHelper.styleActionButtons(btnPrimary, btnSecondary);
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        getRootPane().setDefaultButton(btnPrimary);
        pack();
        setLocationRelativeTo(owner);
    }

    public static void showAlert(Component parent, String title, String message, String type) {
        Window owner = parent instanceof Window w ? w : (parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        new FrmAlertDialog(owner, title, message, type, false, "Aceptar", "Cancelar").setVisible(true);
    }

    public static boolean showConfirm(Component parent, String title, String message, String type, String confirmLabel) {
        Window owner = parent instanceof Window w ? w : (parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        FrmAlertDialog dialog = new FrmAlertDialog(owner, title, message, type, true, confirmLabel, "Cancelar");
        dialog.setVisible(true);
        return dialog.confirmed;
    }

    private static Icon createBadgeIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x + 2, y + 2, 38, 38);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (TYPE_ERROR.equals(type)) {
                    g2.drawLine(x + 14, y + 14, x + 28, y + 28);
                    g2.drawLine(x + 28, y + 14, x + 14, y + 28);
                } else if (TYPE_WARNING.equals(type)) {
                    g2.drawLine(x + 21, y + 12, x + 21, y + 23);
                    g2.fillOval(x + 19, y + 27, 4, 4);
                } else if (TYPE_SUCCESS.equals(type)) {
                    g2.drawLine(x + 13, y + 22, x + 19, y + 28);
                    g2.drawLine(x + 19, y + 28, x + 29, y + 15);
                } else {
                    g2.fillOval(x + 19, y + 12, 4, 4);
                    g2.drawLine(x + 21, y + 19, x + 21, y + 29);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 42;
            }

            @Override
            public int getIconHeight() {
                return 42;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblBrand = new javax.swing.JLabel();
        pnlCmyk = new javax.swing.JPanel();
        pnlCyan = new javax.swing.JPanel();
        pnlMagenta = new javax.swing.JPanel();
        pnlYellow = new javax.swing.JPanel();
        pnlBlack = new javax.swing.JPanel();
        pnlBody = new javax.swing.JPanel();
        lblIcon = new javax.swing.JLabel();
        lblMessage = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        btnSecondary = new javax.swing.JButton();
        btnPrimary = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Aviso - FlowDesk");
        setModal(true);
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Aviso del Sistema");

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblBrand.setForeground(new java.awt.Color(242, 214, 61));
        lblBrand.setText("FlowDesk");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblBrand)
                .addGap(18, 18, 18))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(lblBrand))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlCmyk.setLayout(new java.awt.GridLayout(1, 4));

        pnlCyan.setBackground(new java.awt.Color(27, 163, 220));
        javax.swing.GroupLayout pnlCyanLayout = new javax.swing.GroupLayout(pnlCyan);
        pnlCyan.setLayout(pnlCyanLayout);
        pnlCyanLayout.setHorizontalGroup(
            pnlCyanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlCyanLayout.setVerticalGroup(
            pnlCyanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlCyan);

        pnlMagenta.setBackground(new java.awt.Color(200, 30, 120));
        javax.swing.GroupLayout pnlMagentaLayout = new javax.swing.GroupLayout(pnlMagenta);
        pnlMagenta.setLayout(pnlMagentaLayout);
        pnlMagentaLayout.setHorizontalGroup(
            pnlMagentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlMagentaLayout.setVerticalGroup(
            pnlMagentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlMagenta);

        pnlYellow.setBackground(new java.awt.Color(242, 214, 61));
        javax.swing.GroupLayout pnlYellowLayout = new javax.swing.GroupLayout(pnlYellow);
        pnlYellow.setLayout(pnlYellowLayout);
        pnlYellowLayout.setHorizontalGroup(
            pnlYellowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlYellowLayout.setVerticalGroup(
            pnlYellowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlYellow);

        pnlBlack.setBackground(new java.awt.Color(35, 31, 32));
        javax.swing.GroupLayout pnlBlackLayout = new javax.swing.GroupLayout(pnlBlack);
        pnlBlack.setLayout(pnlBlackLayout);
        pnlBlackLayout.setHorizontalGroup(
            pnlBlackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlBlackLayout.setVerticalGroup(
            pnlBlackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlBlack);

        pnlBody.setBackground(new java.awt.Color(255, 255, 255));

        lblIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblMessage.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMessage.setForeground(new java.awt.Color(26, 37, 48));
        lblMessage.setText("Mensaje del sistema");

        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(lblMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMessage))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        pnlActions.setBackground(new java.awt.Color(244, 246, 249));

        btnSecondary.setText("Cancelar");
        btnSecondary.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSecondaryActionPerformed(evt);
            }
        });

        btnPrimary.setBackground(new java.awt.Color(11, 74, 111));
        btnPrimary.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPrimary.setForeground(new java.awt.Color(255, 255, 255));
        btnPrimary.setText("Aceptar");
        btnPrimary.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrimaryActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlActionsLayout = new javax.swing.GroupLayout(pnlActions);
        pnlActions.setLayout(pnlActionsLayout);
        pnlActionsLayout.setHorizontalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlActionsLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnSecondary, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnPrimary, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        pnlActionsLayout.setVerticalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrimary, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSecondary, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlCmyk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlActions, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 5, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void btnPrimaryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrimaryActionPerformed
        confirmed = true;
        dispose();
    }//GEN-LAST:event_btnPrimaryActionPerformed

    private void btnSecondaryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSecondaryActionPerformed
        confirmed = false;
        dispose();
    }//GEN-LAST:event_btnSecondaryActionPerformed

    //GEN-BEGIN:variables
    private javax.swing.JButton btnPrimary;
    private javax.swing.JButton btnSecondary;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlYellow;
    //GEN-END:variables
}
