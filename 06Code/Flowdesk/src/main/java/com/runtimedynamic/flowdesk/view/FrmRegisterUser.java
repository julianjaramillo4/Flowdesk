package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.utils.UiHelper;

public class FrmRegisterUser extends javax.swing.JFrame {

    private final AuthController authController = new AuthController();

    public FrmRegisterUser() {
        initComponents();
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.setPlaceholder(txtNewUser, "Ej: cajero2 (sin espacios)", "Nombre de usuario para iniciar sesión");
        UiHelper.configurePasswordDots(pwdNewPassword, pwdConfirmPassword, pwdAdminPassword);
        cmbRole.setToolTipText("Rol que se asignará automáticamente al iniciar sesión");
        pwdNewPassword.setToolTipText("Ingrese una contraseña de al menos 4 caracteres");
        pwdConfirmPassword.setToolTipText("Escriba nuevamente la misma contraseña para confirmar");
        pwdAdminPassword.setToolTipText("Contraseña de una cuenta Administrador para autorizar el registro");
        UiHelper.styleActionButtons(btnRegister, btnCancel);
        btnRegister.setToolTipText("Crear el nuevo perfil con los datos ingresados");
        btnCancel.setText("Volver");
        btnCancel.setToolTipText("Volver a la pantalla anterior (Esc)");
        getRootPane().setDefaultButton(btnRegister);
        UiHelper.attachChangeListener(this::updateRegisterButtonState, txtNewUser);
        UiHelper.attachPasswordListener(this::updateRegisterButtonState, pwdNewPassword, pwdConfirmPassword, pwdAdminPassword);
        updateRegisterButtonState();
    }

    private void updateRegisterButtonState() {
        String user = UiHelper.getFieldValue(txtNewUser);
        String pass = new String(pwdNewPassword.getPassword());
        String confirm = new String(pwdConfirmPassword.getPassword());
        String adminPass = new String(pwdAdminPassword.getPassword());

        boolean ready = !user.isEmpty() && pass.length() >= 4 && pass.equals(confirm) && !adminPass.isEmpty();
        btnRegister.setEnabled(ready);

        if (user.isEmpty() && pass.isEmpty() && confirm.isEmpty() && adminPass.isEmpty()) {
            UiHelper.showInfoStatus(lblMessage, "Complete todos los campos y valide con contraseña de Administrador.");
        } else if (!pass.isEmpty() && pass.length() < 4) {
            UiHelper.showWarning(lblMessage, "La contraseña debe tener mínimo 4 caracteres.");
        } else if (!confirm.isEmpty() && !pass.equals(confirm)) {
            UiHelper.showWarning(lblMessage, "Las contraseñas no coinciden.");
        } else if (!user.isEmpty() && pass.length() >= 4 && pass.equals(confirm) && adminPass.isEmpty()) {
            UiHelper.showWarning(lblMessage, "Ingrese la contraseña del Administrador para autorizar.");
        } else if (ready) {
            UiHelper.showInfoStatus(lblMessage, "Datos completos. Presione 'Crear usuario' para finalizar.");
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblRole = new javax.swing.JLabel();
        lblNewUser = new javax.swing.JLabel();
        lblNewPassword = new javax.swing.JLabel();
        lblConfirmPassword = new javax.swing.JLabel();
        lblAdminPassword = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();
        txtNewUser = new javax.swing.JTextField();
        pwdNewPassword = new javax.swing.JPasswordField();
        pwdConfirmPassword = new javax.swing.JPasswordField();
        pwdAdminPassword = new javax.swing.JPasswordField();
        lblMessage = new javax.swing.JLabel();
        pnlButtons = new javax.swing.JPanel();
        btnRegister = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Crear Nuevo Usuario - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Crear Nuevo Usuario");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSubtitle.setForeground(new java.awt.Color(214, 232, 243));
        lblSubtitle.setText("Seleccione el perfil, cree sus credenciales y valide con el Administrador");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTitle)
                .addGap(2, 2, 2)
                .addComponent(lblSubtitle)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));

        lblRole.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblRole.setText("Perfil / Rol:");

        lblNewUser.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblNewUser.setText("Nuevo usuario:");

        lblNewPassword.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblNewPassword.setText("Contraseña:");

        lblConfirmPassword.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblConfirmPassword.setText("Repetir contraseña:");

        lblAdminPassword.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblAdminPassword.setForeground(new java.awt.Color(11, 74, 111));
        lblAdminPassword.setText("Contraseña Admin:");

        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Empleado", "Cajero", "Gerente", "Administrador" }));

        pwdAdminPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwdAdminPasswordActionPerformed(evt);
            }
        });

        lblMessage.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMessage.setForeground(new java.awt.Color(11, 74, 111));
        lblMessage.setText(" ");

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblRole)
                            .addComponent(lblNewUser)
                            .addComponent(lblNewPassword)
                            .addComponent(lblConfirmPassword)
                            .addComponent(lblAdminPassword))
                        .addGap(18, 18, 18)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbRole, 0, 235, Short.MAX_VALUE)
                            .addComponent(txtNewUser)
                            .addComponent(pwdNewPassword)
                            .addComponent(pwdConfirmPassword)
                            .addComponent(pwdAdminPassword))))
                .addContainerGap(32, Short.MAX_VALUE))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRole)
                    .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNewUser)
                    .addComponent(txtNewUser, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNewPassword)
                    .addComponent(pwdNewPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblConfirmPassword)
                    .addComponent(pwdConfirmPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAdminPassword)
                    .addComponent(pwdAdminPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlButtons.setBackground(new java.awt.Color(244, 246, 249));

        btnRegister.setBackground(new java.awt.Color(11, 74, 111));
        btnRegister.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRegister.setForeground(new java.awt.Color(255, 255, 255));
        btnRegister.setText("Crear usuario");
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        btnCancel.setText("Cancelar");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlButtonsLayout = new javax.swing.GroupLayout(pnlButtons);
        pnlButtons.setLayout(pnlButtonsLayout);
        pnlButtonsLayout.setHorizontalGroup(
            pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlButtonsLayout.createSequentialGroup()
                .addGap(96, 96, 96)
                .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlButtonsLayout.setVerticalGroup(
            pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlButtonsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlButtons, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlButtons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void pwdAdminPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwdAdminPasswordActionPerformed
        if (btnRegister.isEnabled()) {
            doRegister();
        }
    }//GEN-LAST:event_pwdAdminPasswordActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        doRegister();
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void doRegister() {
        try {
            String role = String.valueOf(cmbRole.getSelectedItem());
            String username = UiHelper.getFieldValue(txtNewUser);
            authController.registerUserWithAdminPassword(
                    username,
                    new String(pwdNewPassword.getPassword()),
                    new String(pwdConfirmPassword.getPassword()),
                    role,
                    new String(pwdAdminPassword.getPassword()));
            UiHelper.showSuccess(lblMessage, "Usuario '" + username + "' creado con perfil " + role + ".");
            UiHelper.clearField(txtNewUser);
            pwdNewPassword.setText("");
            pwdConfirmPassword.setText("");
            pwdAdminPassword.setText("");
            btnRegister.setEnabled(false);
        } catch (IllegalArgumentException ex) {
            UiHelper.showError(this, lblMessage, ex.getMessage());
            pwdAdminPassword.setText("");
            updateRegisterButtonState();
        }
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnRegister;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JLabel lblAdminPassword;
    private javax.swing.JLabel lblConfirmPassword;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblNewPassword;
    private javax.swing.JLabel lblNewUser;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPasswordField pwdAdminPassword;
    private javax.swing.JPasswordField pwdConfirmPassword;
    private javax.swing.JPasswordField pwdNewPassword;
    private javax.swing.JTextField txtNewUser;
    //GEN-END:variables
}
