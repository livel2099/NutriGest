package com.nutrigest.ui;

import com.nutrigest.dao.UsuarioDAO;
import com.nutrigest.dao.jdbc.JDBCUsuarioDAO;
import com.nutrigest.model.Usuario;
import com.nutrigest.util.PasswordUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Optional;

public class LoginFrame extends JFrame {

    private final UsuarioDAO usuarioDAO = new JDBCUsuarioDAO();
    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);

    public LoginFrame() {
        super("NutriGest - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
        setupAdminShortcut(); // habilita Ctrl+Z
        pack();
        setLocationRelativeTo(null);
    }

   private void initUI() {
    JPanel background = new JPanel(new GridBagLayout());
    background.setBackground(new Color(244, 246, 248));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8,8,8,8);

    JPanel card = new JPanel(new GridBagLayout());
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230,230,230), 1, true),
            BorderFactory.createEmptyBorder(20,20,20,20)
    ));

    // Título
    JLabel title = new JLabel("NutriGest");
    title.setFont(new Font("SansSerif", Font.BOLD, 24));
    title.setForeground(new Color(76, 175, 80));
    gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; gbc.anchor=GridBagConstraints.CENTER;
    card.add(title, gbc);

    // Usuario
    gbc.gridwidth=1; gbc.anchor=GridBagConstraints.EAST; gbc.gridy++;
    gbc.gridx=0; card.add(new JLabel("Usuario:"), gbc);
    gbc.gridx=1; gbc.anchor=GridBagConstraints.WEST;
    txtUser.setPreferredSize(new Dimension(180,25));
    card.add(txtUser, gbc);

    // Contraseña
    gbc.anchor=GridBagConstraints.EAST; gbc.gridy++;
    gbc.gridx=0; card.add(new JLabel("Contraseña:"), gbc);
    gbc.gridx=1; gbc.anchor=GridBagConstraints.WEST;
    txtPass.setPreferredSize(new Dimension(180,25));
    card.add(txtPass, gbc);

    // Botones
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    buttons.setBackground(Color.WHITE);
    JButton btnLogin = new JButton("Ingresar");
    btnLogin.setBackground(new Color(76, 175, 80));
    btnLogin.setForeground(Color.WHITE);
    btnLogin.setFocusPainted(false);
    btnLogin.addActionListener(e -> doLogin());
    JButton btnRegister = new JButton("Registrarse");
    btnRegister.setBackground(new Color(33, 150, 243));
    btnRegister.setForeground(Color.WHITE);
    btnRegister.setFocusPainted(false);
    btnRegister.addActionListener(e -> openRegister());
    buttons.add(btnLogin);
    buttons.add(btnRegister);

    gbc.gridx=0; gbc.gridy++; gbc.gridwidth=2; gbc.anchor=GridBagConstraints.CENTER;
    card.add(buttons, gbc);

    // Agregar tarjeta al background
    gbc = new GridBagConstraints();
    background.add(card, gbc);

    add(background);
}

    private void doLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contraseña");
            return;
        }

        try {
            Optional<Usuario> op = usuarioDAO.findByUsername(username);
            if (op.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Usuario no encontrado");
                return;
            }

            Usuario u = op.get();
            if (!PasswordUtil.verify(password, u.getPasswordHash())) {
                JOptionPane.showMessageDialog(this, "Contraseña incorrecta");
                return;
            }

            MainFrame mf = new MainFrame(u);
            mf.setVisible(true);
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al autenticar: " + ex.getMessage());
        }
    }

    private void openRegister() {
    try {
        // Solo ADMIN, SECRETARIO o NUTRICIONISTA pueden registrar usuarios
        String username = txtUser.getText().trim();
        Optional<Usuario> op = usuarioDAO.findByUsername(username);
        if (op.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe iniciar sesión con un usuario con permisos para registrar usuarios.");
            return;
        }
        Usuario u = op.get();
        if (u.getRol() == Usuario.Role.ADMIN || u.getRol() == Usuario.Role.SECRETARIO
                || u.getRol() == Usuario.Role.NUTRICIONISTA) {
            new RegisterFrame(u).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "No tiene permisos para registrar usuarios.");
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al abrir registro: " + ex.getMessage());
    }
}


    private void setupAdminShortcut() {
        JRootPane root = this.getRootPane();
        KeyStroke ctrlZ = KeyStroke.getKeyStroke("control Z");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ctrlZ, "adminLogin");
        root.getActionMap().put("adminLogin", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setRol(Usuario.Role.ADMIN);
                admin.setNombre("Administrador");

                MainFrame mf = new MainFrame(admin);
                mf.setVisible(true);
                dispose();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
