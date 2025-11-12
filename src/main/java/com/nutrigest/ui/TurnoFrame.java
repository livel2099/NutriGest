package com.nutrigest.ui;

import com.nutrigest.dao.TurnoDAO;
import com.nutrigest.dao.UsuarioDAO;
import com.nutrigest.model.Paciente;
import com.nutrigest.model.Turno;
import com.nutrigest.model.Usuario;
import com.nutrigest.dao.jdbc.JDBCUsuarioDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class TurnoFrame extends JFrame {

    private final Paciente paciente;
    private final TurnoDAO turnoDAO;
    private final UsuarioDAO usuarioDAO = new JDBCUsuarioDAO();

    private JTable tablaTurnos;
    private DefaultTableModel modelTurnos;
    private JComboBox<Usuario> comboProfesionales;
    private JTextField txtFechaHora; // Formato yyyy-MM-dd HH:mm

    public TurnoFrame(Paciente paciente, TurnoDAO turnoDAO) {
        super("Turnos de " + paciente.getNombre() + " " + paciente.getApellido());
        this.paciente = paciente;
        this.turnoDAO = turnoDAO;

        setSize(750, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildUI();
        cargarProfesionales();
        cargarTurnos();
    }

    private void buildUI() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel lblTitulo = new JLabel("Turnos de " + paciente.getNombre() + " " + paciente.getApellido(), SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(lblTitulo, BorderLayout.NORTH);

        modelTurnos = new DefaultTableModel(new Object[]{"ID", "Profesional", "Fecha y Hora", "Estado"}, 0);
        tablaTurnos = new JTable(modelTurnos);
        JScrollPane scroll = new JScrollPane(tablaTurnos);
        scroll.setPreferredSize(new Dimension(700, 200));
        panel.add(scroll, BorderLayout.CENTER);

        // --- Panel para agregar turno ---
        JPanel panelAlta = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAlta.setBorder(BorderFactory.createTitledBorder("Agregar Turno"));

        comboProfesionales = new JComboBox<>();
        panelAlta.add(new JLabel("Profesional:"));
        panelAlta.add(comboProfesionales);

        txtFechaHora = new JTextField(16);
        txtFechaHora.setToolTipText("Formato: yyyy-MM-dd HH:mm");
        panelAlta.add(new JLabel("Fecha y Hora:"));
        panelAlta.add(txtFechaHora);

        JButton btnAgregar = new JButton("Agregar Turno");
        btnAgregar.setBackground(new Color(46, 204, 113));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.addActionListener(e -> agregarTurno());
        panelAlta.add(btnAgregar);

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(new Color(52, 152, 219));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.addActionListener(e -> cargarTurnos());
        panelAlta.add(btnActualizar);

        panel.add(panelAlta, BorderLayout.SOUTH);
        add(panel);
    }

    private void cargarProfesionales() {
        try {
            comboProfesionales.removeAllItems();
            List<Usuario> profesionales = usuarioDAO.findAll(); // Asumimos que hay un método findAll()
            for (Usuario u : profesionales) {
                comboProfesionales.addItem(u);
            }
            comboProfesionales.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
                if (value != null) return new JLabel(value.getNombre() + " " + value.getApellido());
                return new JLabel("Sin profesional");
            });
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar profesionales: " + e.getMessage());
        }
    }

    private void cargarTurnos() {
        try {
            modelTurnos.setRowCount(0);
            List<Turno> turnos = turnoDAO.findAll();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Turno t : turnos) {
                if (t.getPacienteId() == paciente.getId()) {
                    Optional<Usuario> profOp = usuarioDAO.findById(t.getProfesionalId());
                    String nombreProf = profOp.map(u -> u.getNombre() + " " + u.getApellido()).orElse("Sin profesional");

                    modelTurnos.addRow(new Object[]{
                            t.getId(),
                            nombreProf,
                            t.getFechaHora().format(fmt),
                            t.getEstado().name()
                    });
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar turnos: " + ex.getMessage());
        }
    }

    private void agregarTurno() {
        try {
            Usuario prof = (Usuario) comboProfesionales.getSelectedItem();
            if (prof == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un profesional");
                return;
            }

            String fechaStr = txtFechaHora.getText().trim();
            if (fechaStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese fecha y hora");
                return;
            }

            LocalDateTime fechaHora;
            try {
                fechaHora = LocalDateTime.parse(fechaStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Formato de fecha inválido");
                return;
            }

            Turno t = new Turno();
            t.setPacienteId(paciente.getId());
            t.setProfesionalId(prof.getId());
            t.setFechaHora(fechaHora);
            t.setEstado(Turno.Estado.AGENDADO);

            turnoDAO.create(t);
            JOptionPane.showMessageDialog(this, "Turno agregado correctamente");
            cargarTurnos();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al agregar turno: " + ex.getMessage());
        }
    }
}
