package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.UiHelper;

public class FrmLogin extends javax.swing.JFrame {

    private final AuthController authController = new AuthController();

    public FrmLogin() {
        initComponents();
        UiHelper.setWindowIcon(this);
        UiHelper.installExitConfirmation(this);
        UiHelper.setLogo(lblLogo, 200, 150);
        UiHelper.setPlaceholder(txtUser, "Ej: admin, cajero1, empleado1", "Ingrese su nombre de usuario");
        UiHelper.installPasswordToggle(pwdPassword);
        pwdPassword.setToolTipText("Ingrese su contraseña de acceso");
        UiHelper.styleActionButtons(btnLogin, btnCreateUser, btnCancel);
        btnLogin.setToolTipText("Iniciar sesión y continuar al sistema (Enter)");
        btnCreateUser.setToolTipText("Crear un nuevo usuario con autorización de Administrador");
        btnCancel.setToolTipText("Salir del sistema (con confirmación)");
        getRootPane().setDefaultButton(btnLogin);
        UiHelper.attachChangeListener(this::updateLoginButtonState, txtUser);
        UiHelper.attachPasswordListener(this::updateLoginButtonState, pwdPassword);
        updateLoginButtonState();
    }

    private void updateLoginButtonState() {
        boolean hasUser = !UiHelper.getFieldValue(txtUser).isEmpty();
        boolean hasPassword = pwdPassword.getPassword().length > 0;
        btnLogin.setEnabled(hasUser && hasPassword);
        if (!hasUser && !hasPassword) {
            UiHelper.showInfoStatus(lblMessage, "Ingrese su usuario y contraseña para entrar.");
        } else if (hasUser && !hasPassword) {
            UiHelper.showWarning(lblMessage, "Falta ingresar su contraseña.");
        } else if (!hasUser) {
            UiHelper.showWarning(lblMessage, "Falta ingresar su nombre de usuario.");
        } else {
            UiHelper.showInfoStatus(lblMessage, "Listo. Presione Enter o 'Ingresar' (su perfil es automático).");
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlCmyk = new javax.swing.JPanel();
        pnlCyan = new javax.swing.JPanel();
        pnlMagenta = new javax.swing.JPanel();
        pnlYellow = new javax.swing.JPanel();
        pnlBlack = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        pnlLogoBox = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblBrandTitle = new javax.swing.JLabel();
        lblSri = new javax.swing.JLabel();
        lblAddress = new javax.swing.JLabel();
        lblPhones = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        pwdPassword = new javax.swing.JPasswordField();
        lblMessage = new javax.swing.JLabel();
        btnLogin = new javax.swing.JButton();
        btnCreateUser = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Inicio de Sesión - FlowDesk Imprenta Tumbaco");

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
            .addGap(0, 6, Short.MAX_VALUE)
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
            .addGap(0, 6, Short.MAX_VALUE)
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
            .addGap(0, 6, Short.MAX_VALUE)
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
            .addGap(0, 6, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlBlack);

        pnlBrand.setBackground(new java.awt.Color(15, 74, 108));

        pnlLogoBox.setBackground(new java.awt.Color(15, 74, 108));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setText("IMPRENTA TUMBACO");

        javax.swing.GroupLayout pnlLogoBoxLayout = new javax.swing.GroupLayout(pnlLogoBox);
        pnlLogoBox.setLayout(pnlLogoBoxLayout);
        pnlLogoBoxLayout.setHorizontalGroup(
            pnlLogoBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLogoBoxLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );
        pnlLogoBoxLayout.setVerticalGroup(
            pnlLogoBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLogoBoxLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblBrandTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        lblBrandTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandTitle.setText("FlowDesk");

        lblSri.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSri.setForeground(new java.awt.Color(242, 214, 61));
        lblSri.setText("Imprenta Autorizada por el SRI");

        lblAddress.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblAddress.setForeground(new java.awt.Color(214, 232, 243));
        lblAddress.setText("Tumbaco · Av. Oswaldo Guayasamín Km 16");

        lblPhones.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblPhones.setForeground(new java.awt.Color(214, 232, 243));
        lblPhones.setText("Tel: 0984 281 659 / 0984 717 076");

        javax.swing.GroupLayout pnlBrandLayout = new javax.swing.GroupLayout(pnlBrand);
        pnlBrand.setLayout(pnlBrandLayout);
        pnlBrandLayout.setHorizontalGroup(
            pnlBrandLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBrandLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnlBrandLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(pnlLogoBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBrandTitle)
                    .addComponent(lblSri)
                    .addComponent(lblAddress)
                    .addComponent(lblPhones))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        pnlBrandLayout.setVerticalGroup(
            pnlBrandLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBrandLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(pnlLogoBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblBrandTitle)
                .addGap(6, 6, 6)
                .addComponent(lblSri)
                .addGap(28, 28, 28)
                .addComponent(lblAddress)
                .addGap(4, 4, 4)
                .addComponent(lblPhones)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblTitle.setForeground(new java.awt.Color(11, 74, 111));
        lblTitle.setText("Iniciar Sesión");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSubtitle.setForeground(new java.awt.Color(91, 107, 122));
        lblSubtitle.setText("Ingrese su usuario y contraseña (perfil automático)");

        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUser.setText("Usuario:");

        txtUser.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblPassword.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPassword.setText("Contraseña:");

        pwdPassword.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pwdPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwdPasswordActionPerformed(evt);
            }
        });

        lblMessage.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMessage.setForeground(new java.awt.Color(198, 40, 40));
        lblMessage.setText(" ");

        btnLogin.setBackground(new java.awt.Color(11, 74, 111));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setText("Ingresar");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });

        btnCreateUser.setBackground(new java.awt.Color(200, 30, 120));
        btnCreateUser.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnCreateUser.setForeground(new java.awt.Color(255, 255, 255));
        btnCreateUser.setText("Crear usuario");
        btnCreateUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateUserActionPerformed(evt);
            }
        });

        btnCancel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnCancel.setText("Salir");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle)
                    .addComponent(lblUser)
                    .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPassword)
                    .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnCreateUser, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(lblTitle)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(28, 28, 28)
                .addComponent(lblUser)
                .addGap(6, 6, 6)
                .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblPassword)
                .addGap(6, 6, 6)
                .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCreateUser, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(44, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCmyk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlBrand, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlBrand, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void pwdPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwdPasswordActionPerformed
        if (btnLogin.isEnabled()) {
            doLogin();
        }
    }//GEN-LAST:event_pwdPasswordActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        doLogin();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnCreateUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateUserActionPerformed
        new FrmRegisterUser().setVisible(true);
    }//GEN-LAST:event_btnCreateUserActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        UiHelper.confirmAndExit(this);
    }//GEN-LAST:event_btnCancelActionPerformed

    private void doLogin() {
        String username = UiHelper.getFieldValue(txtUser);
        String password = new String(pwdPassword.getPassword());
        String errorMessage = authController.loginWithMessage(username, password);
        if (errorMessage == null) {
            User current = AuthController.getCurrentUser();
            String detectedRole = current != null ? AuthController.toRoleLabel(current.getRole()) : "Empleado";
            new FrmWelcome(detectedRole, username).setVisible(true);
            dispose();
        } else {
            UiHelper.showError(this, lblMessage, errorMessage);
            pwdPassword.setText("");
            pwdPassword.requestFocus();
            updateLoginButtonState();
        }
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnCreateUser;
    private javax.swing.JButton btnLogin;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblBrandTitle;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPhones;
    private javax.swing.JLabel lblSri;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlLogoBox;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JTextField txtUser;
    //GEN-END:variables
}
