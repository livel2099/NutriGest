package com.nutrigest.ui;

import com.nutrigest.dao.UsuarioDAO;
import com.nutrigest.dao.jdbc.JDBCUsuarioDAO;
import com.nutrigest.model.Usuario;
import com.nutrigest.util.PasswordUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegisterFrame extends JFrame {

    private final Usuario usuarioLogueado;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmar;
    private JComboBox<Usuario.Role> comboRol;

    public RegisterFrame(Usuario usuarioLogueado) {
        this.usuarioLogueado = usuarioLogueado;
        setTitle("Registrar Usuario - NutriGest");
        setSize(500, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(245, 245, 245));

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(420, 480));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Registrar Nuevo Usuario", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel lblNombre = new JLabel("Nombre:");
        txtNombre = new JTextField(15);
        txtNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblApellido = new JLabel("Apellido:");
        txtApellido = new JTextField(15);
        txtApellido.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblUsuario = new JLabel("Nombre de usuario:");
        txtUsuario = new JTextField(15);
        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblPassword = new JLabel("Contraseña:");
        txtPassword = new JPasswordField(15);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblConfirmar = new JLabel("Confirmar contraseña:");
        txtConfirmar = new JPasswordField(15);
        txtConfirmar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblRol = new JLabel("Rol:");
        comboRol = new JComboBox<>();
        comboRol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        // Control de permisos
        comboRol.removeAllItems();
        if (usuarioLogueado.getRol() == Usuario.Role.ADMIN) {
            comboRol.addItem(Usuario.Role.ADMIN);
            comboRol.addItem(Usuario.Role.NUTRICIONISTA);
            comboRol.addItem(Usuario.Role.SECRETARIO);
            comboRol.addItem(Usuario.Role.ASISTENTE);
        } else {
            comboRol.addItem(Usuario.Role.NUTRICIONISTA);
            comboRol.setEnabled(false);
        }

        JButton btnRegistrar = new JButton("Registrar");
        btnRegistrar.setBackground(new Color(46, 204, 113));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegistrar.addActionListener(this::registrarUsuario);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(new Color(231, 76, 60));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCancelar.addActionListener(e -> dispose());

        // Agregar componentes al card
        card.add(lblTitulo);
        card.add(lblNombre);
        card.add(txtNombre);
        card.add(Box.createVerticalStrut(10));
        card.add(lblApellido);
        card.add(txtApellido);
        card.add(Box.createVerticalStrut(10));
        card.add(lblUsuario);
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(10));
        card.add(lblPassword);
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(10));
        card.add(lblConfirmar);
        card.add(txtConfirmar);
        card.add(Box.createVerticalStrut(10));
        card.add(lblRol);
        card.add(comboRol);
        card.add(Box.createVerticalStrut(20));
        card.add(btnRegistrar);
        card.add(Box.createVerticalStrut(10));
        card.add(btnCancelar);

        background.add(card);
        add(background);
    }

    private void registrarUsuario(ActionEvent e) {
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String nombreUsuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());
        Usuario.Role rol = (Usuario.Role) comboRol.getSelectedItem();

        if (nombre.isEmpty() || apellido.isEmpty() || nombreUsuario.isEmpty() || password.isEmpty() || confirmar.isEmpty() || rol == null) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmar)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            UsuarioDAO usuarioDAO = new JDBCUsuarioDAO();
            if (usuarioDAO.findByUsername(nombreUsuario).isPresent()) {
                JOptionPane.showMessageDialog(this, "El nombre de usuario ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Usuario nuevo = new Usuario();
            nuevo.setNombre(nombre);
            nuevo.setApellido(apellido);
            nuevo.setUsername(nombreUsuario);
            nuevo.setPasswordHash(PasswordUtil.hash(password));
            nuevo.setRol(rol);
            nuevo.setCreadoEn(java.time.LocalDateTime.now());

            usuarioDAO.create(nuevo);

            JOptionPane.showMessageDialog(this, "Usuario registrado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al registrar usuario:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
