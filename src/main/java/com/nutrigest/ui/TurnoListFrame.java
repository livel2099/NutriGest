package com.nutrigest.ui;

import com.nutrigest.dao.TurnoDAO;
import com.nutrigest.dao.UsuarioDAO;
import com.nutrigest.dao.jdbc.JDBCUsuarioDAO;
import com.nutrigest.model.Turno;
import com.nutrigest.model.Usuario;
import com.nutrigest.model.Paciente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TurnoListFrame extends JFrame {

    private final TurnoDAO turnoDAO;
    private final UsuarioDAO usuarioDAO = new JDBCUsuarioDAO();
    private final Usuario usuario;
    private final Paciente paciente;  // Filtramos por paciente
    private JTable tablaTurnos;
    private DefaultTableModel modelTabla;

    public TurnoListFrame(Usuario usuario, TurnoDAO turnoDAO, Paciente paciente) {
        super("Turnos de " + paciente.getNombre() + " " + paciente.getApellido());
        this.usuario = usuario;
        this.turnoDAO = turnoDAO;
        this.paciente = paciente;

        setSize(700, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildUI();
        cargarTurnos();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(244, 246, 248));
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("Turnos del paciente");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titulo, BorderLayout.NORTH);

        modelTabla = new DefaultTableModel(
                new Object[]{"ID", "Paciente", "Profesional", "Fecha y Hora", "Estado"}, 0
        );
        tablaTurnos = new JTable(modelTabla);
        JScrollPane scrollPane = new JScrollPane(tablaTurnos);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(new Color(52, 152, 219));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.addActionListener(e -> cargarTurnos());
        mainPanel.add(btnActualizar, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void cargarTurnos() {
        try {
            modelTabla.setRowCount(0);
            List<Turno> turnos = turnoDAO.findAll();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Turno t : turnos) {
                if (t.getPacienteId() == paciente.getId()) {
                    Usuario prof = usuarioDAO.findById(t.getProfesionalId()).orElse(null);
                    String nombreProf = (prof != null) ?
                            prof.getNombre() + (prof.getApellido() != null ? " " + prof.getApellido() : "")
                            : "Sin profesional";

                    modelTabla.addRow(new Object[]{
                            t.getId(),
                            paciente.getNombre() + " " + paciente.getApellido(),
                            nombreProf,
                            t.getFechaHora().format(fmt),
                            t.getEstado().name()
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar turnos: " + e.getMessage());
        }
    }
}
