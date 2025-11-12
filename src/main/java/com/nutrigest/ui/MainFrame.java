package com.nutrigest.ui;

import com.nutrigest.dao.*;
import com.nutrigest.dao.jdbc.*;
import com.nutrigest.model.*;
import com.nutrigest.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


public class MainFrame extends JFrame {

    private final PacienteDAO pacienteDAO = new JDBCPacienteDAO();
    private final TurnoDAO turnoDAO = new JDBCTurnoDAO();
    private final UsuarioDAO usuarioDAO = new JDBCUsuarioDAO();
    private final EvaluacionService evaluacionService = new EvaluacionService();
    private final ReportService reportService = new ReportService();

    private final PlanDAO planDAO;
    private final PlanService planService;

    private final Usuario usuario;
    private final JTextField txtDocumento = new JTextField(12);
    private final JLabel lblPaciente = new JLabel("Paciente: --");

    private JTable tablaEvaluaciones;
    private DefaultTableModel modelEvaluaciones;

    private JTable tablaTurnos;
    private DefaultTableModel modelTurnos;

    private JTable tablaPlanes;
    private DefaultTableModel modelPlanes;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public MainFrame(Usuario usuario) {
        super("NutriGest - Panel Principal");
        this.usuario = usuario;

        // Inicializar PlanDAO
        PlanDAO tempDAO;
        PlanService tempService;
        try {
            tempDAO = new JDBCPlanDAO();
            tempService = new PlanService(tempDAO);
        } catch (Exception ex) {
            ex.printStackTrace();
            tempDAO = null;
            tempService = null;
            JOptionPane.showMessageDialog(this, "Error al inicializar PlanDAO: " + ex.getMessage());
        }
        this.planDAO = tempDAO;
        this.planService = tempService;

        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        cargarPlanes();
    }

    private void buildUI() {
        JPanel main = new JPanel();
        main.setBackground(new Color(245, 255, 250));
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Panel búsqueda paciente ---
        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBuscar.setBackground(main.getBackground());
        panelBuscar.add(new JLabel("Documento Paciente:"));
        panelBuscar.add(txtDocumento);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(46, 204, 113));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.addActionListener(this::buscarPaciente);
        panelBuscar.add(btnBuscar);
        main.add(panelBuscar);
        main.add(Box.createVerticalStrut(10));

        // --- Panel paciente ---
        JPanel panelPaciente = new JPanel();
        panelPaciente.setBackground(Color.WHITE);
        panelPaciente.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 200), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panelPaciente.setLayout(new BoxLayout(panelPaciente, BoxLayout.Y_AXIS));
        panelPaciente.add(lblPaciente);
        panelPaciente.add(Box.createVerticalStrut(10));

        // Botones según rol
        if (usuario.getRol() == Usuario.Role.ADMIN ||
            usuario.getRol() == Usuario.Role.SECRETARIO ||
            usuario.getRol() == Usuario.Role.NUTRICIONISTA) {

            JButton btnRegistrarUsuario = new JButton("Registrar Usuario");
            btnRegistrarUsuario.setBackground(new Color(52, 152, 219));
            btnRegistrarUsuario.setForeground(Color.WHITE);
            btnRegistrarUsuario.addActionListener(e -> new RegisterFrame(usuario).setVisible(true));
            panelPaciente.add(btnRegistrarUsuario);
            panelPaciente.add(Box.createVerticalStrut(8));
        }

        if (usuario.getRol() == Usuario.Role.ADMIN ||
            usuario.getRol() == Usuario.Role.NUTRICIONISTA ||
            usuario.getRol() == Usuario.Role.SECRETARIO) {

            JButton btnAltaPaciente = new JButton("Alta Paciente");
            btnAltaPaciente.setBackground(new Color(46, 204, 113));
            btnAltaPaciente.setForeground(Color.WHITE);
            btnAltaPaciente.addActionListener(this::altaPaciente);
            panelPaciente.add(btnAltaPaciente);
            panelPaciente.add(Box.createVerticalStrut(8));

            JButton btnRegistrarEval = new JButton("Registrar Evaluación");
            btnRegistrarEval.setBackground(new Color(46, 204, 113));
            btnRegistrarEval.setForeground(Color.WHITE);
            btnRegistrarEval.addActionListener(this::registrarEvaluacion);
            panelPaciente.add(btnRegistrarEval);
            panelPaciente.add(Box.createVerticalStrut(8));

            JButton btnTurnos = new JButton("Ver / Registrar Turnos");
            btnTurnos.setBackground(new Color(155, 89, 182));
            btnTurnos.setForeground(Color.WHITE);
            btnTurnos.addActionListener(e -> abrirTurnoFrame());
            panelPaciente.add(btnTurnos);
            panelPaciente.add(Box.createVerticalStrut(8));
        }

        JButton btnExport = new JButton("Exportar historial a PDF");
        btnExport.setBackground(new Color(52, 152, 219));
        btnExport.setForeground(Color.WHITE);
        btnExport.addActionListener(this::exportarPdf);
        panelPaciente.add(btnExport);
        panelPaciente.add(Box.createVerticalStrut(10));

        // --- Tablas ---
        modelEvaluaciones = new DefaultTableModel(new Object[]{"Fecha", "Peso (kg)", "Talla (m)", "IMC"}, 0);
        tablaEvaluaciones = new JTable(modelEvaluaciones);
        tablaEvaluaciones.setBackground(new Color(230, 255, 230));
        JScrollPane scrollEval = new JScrollPane(tablaEvaluaciones);
        scrollEval.setPreferredSize(new Dimension(950, 150));
        panelPaciente.add(scrollEval);
        panelPaciente.add(Box.createVerticalStrut(10));

        modelTurnos = new DefaultTableModel(new Object[]{"ID", "Profesional", "Fecha y Hora", "Estado"}, 0);
        tablaTurnos = new JTable(modelTurnos);
        tablaTurnos.setBackground(new Color(240, 255, 240));
        JScrollPane scrollTurnos = new JScrollPane(tablaTurnos);
        scrollTurnos.setPreferredSize(new Dimension(950, 150));
        panelPaciente.add(scrollTurnos);
        panelPaciente.add(Box.createVerticalStrut(10));

        modelPlanes = new DefaultTableModel(new Object[]{"ID", "Nombre", "Tipo", "Fecha Creación"}, 0);
        tablaPlanes = new JTable(modelPlanes);
        tablaPlanes.setBackground(new Color(235, 255, 235));
        JScrollPane scrollPlanes = new JScrollPane(tablaPlanes);
        scrollPlanes.setPreferredSize(new Dimension(950, 150));
        panelPaciente.add(new JLabel("Planes alimentarios:"));
        panelPaciente.add(scrollPlanes);
        panelPaciente.add(Box.createVerticalStrut(8));

        JPanel panelPlanesBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCrearPlan = new JButton("Crear Plan");
        btnCrearPlan.setBackground(new Color(46, 204, 113));
        btnCrearPlan.setForeground(Color.WHITE);
        btnCrearPlan.addActionListener(e -> abrirPlanFrame(null));

        JButton btnVerPlan = new JButton("Ver / Editar Plan");
        btnVerPlan.setBackground(new Color(52, 152, 219));
        btnVerPlan.setForeground(Color.WHITE);
        btnVerPlan.addActionListener(e -> {
            int fila = tablaPlanes.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelPlanes.getValueAt(fila, 0);
                try {
                    Plan p = planService.obtenerPlan(id);
                    if (p != null) abrirPlanFrame(p);
                    else JOptionPane.showMessageDialog(this, "Plan no encontrado.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error al cargar plan: " + ex.getMessage());
                }
            } else JOptionPane.showMessageDialog(this, "Seleccione un plan.");
        });
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.setBackground(new Color(231, 76, 60)); // rojo suave
        btnCerrarSesion.setForeground(Color.WHITE);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        panelPaciente.add(btnCerrarSesion);
        panelPaciente.add(Box.createVerticalStrut(10));

        JButton btnBorrarPlan = new JButton("Borrar Plan");
        btnBorrarPlan.setBackground(new Color(255, 102, 102));
        btnBorrarPlan.setForeground(Color.WHITE);
        btnBorrarPlan.addActionListener(e -> borrarPlan());

        panelPlanesBtns.add(btnCrearPlan);
        panelPlanesBtns.add(btnVerPlan);
        panelPlanesBtns.add(btnBorrarPlan);
        panelPaciente.add(panelPlanesBtns);

        main.add(panelPaciente);
        add(main);
    }

    // =================== MÉTODOS PACIENTE ===================
    private void mostrarPaciente(Paciente p) {
        if (p == null) {
            lblPaciente.setText("Paciente: No encontrado");
            return;
        }
        String info = String.format(
                "<html>Paciente: %s %s<br>Documento: %s<br>Fecha Nac: %s<br>Sexo: %s<br>Contacto: %s<br>Email: %s</html>",
                p.getNombre(),
                p.getApellido(),
                p.getDocumento() != null ? p.getDocumento() : "--",
                p.getFechaNacimiento() != null ? p.getFechaNacimiento().toString() : "--",
                p.getSexo() != null ? p.getSexo().name() : "--",
                p.getContacto() != null ? p.getContacto() : "--",
                p.getEmail() != null ? p.getEmail() : "--"
        );
        lblPaciente.setText(info);
    }

    private void buscarPaciente(ActionEvent e) {
        try {
            String doc = txtDocumento.getText().trim();
            if (doc.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese documento del paciente"); return; }

            Optional<Paciente> op = pacienteDAO.findByDocumento(doc);
            if (op.isPresent()) {
                Paciente p = op.get();
                mostrarPaciente(p);
                actualizarEvaluaciones(p);
                actualizarTurnos(p);
            } else {
                mostrarPaciente(null);
                modelEvaluaciones.setRowCount(0);
                modelTurnos.setRowCount(0);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar paciente: " + ex.getMessage());
        }
    }

private void altaPaciente(ActionEvent e) {
    try {
        String doc = txtDocumento.getText().trim();
        if (doc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese documento");
            return;
        }

        String nombre = JOptionPane.showInputDialog(this, "Nombre del paciente:");
        String apellido = JOptionPane.showInputDialog(this, "Apellido del paciente:");

        // Fecha de nacimiento
        String fechaStr = JOptionPane.showInputDialog(this, "Fecha de nacimiento (yyyy-mm-dd):");
        LocalDate fechaNacimiento = null;
        if (fechaStr != null && !fechaStr.isBlank()) {
            try {
                fechaNacimiento = LocalDate.parse(fechaStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Formato de fecha inválido, se ignorará.");
            }
        }

        // Sexo
        String[] sexos = {"M", "F", "O"};
        String sexo = (String) JOptionPane.showInputDialog(this, "Sexo:", "Seleccione sexo",
                JOptionPane.QUESTION_MESSAGE, null, sexos, "O");

        String contacto = JOptionPane.showInputDialog(this, "Teléfono o contacto:");
        String email = JOptionPane.showInputDialog(this, "Email:");
        String direccion = JOptionPane.showInputDialog(this, "Dirección:");
        String antecedentes = JOptionPane.showInputDialog(this, "Antecedentes médicos:");
        String alergias = JOptionPane.showInputDialog(this, "Alergias:");

        // Crear objeto Paciente
        Paciente p = new Paciente();
        p.setDocumento(doc);
        p.setNombre(nombre != null ? nombre : "SinNombre");
        p.setApellido(apellido != null ? apellido : "SinApellido");
        p.setFechaNacimiento(fechaNacimiento);
        p.setSexo(sexo != null ? Paciente.Sexo.valueOf(sexo) : Paciente.Sexo.O);
        p.setContacto(contacto);
        p.setEmail(email);
        p.setDireccion(direccion);
        p.setAntecedentes(antecedentes);
        p.setAlergias(alergias);
        p.setActivo(true);

        // Guardar en la base de datos
        pacienteDAO.create(p);
        JOptionPane.showMessageDialog(this, "Paciente registrado con ID=" + p.getId());

        // Actualizar la UI
        mostrarPaciente(p);
        actualizarEvaluaciones(p);
        actualizarTurnos(p);

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al crear paciente: " + ex.getMessage());
    }
}


    private void registrarEvaluacion(ActionEvent e) {
        try {
            String doc = txtDocumento.getText().trim();
            if (doc.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese documento"); return; }

            Optional<Paciente> op = pacienteDAO.findByDocumento(doc);
            if (op.isEmpty()) { JOptionPane.showMessageDialog(this, "Paciente no encontrado"); return; }

            Paciente p = op.get();
            double peso = Double.parseDouble(JOptionPane.showInputDialog(this, "Peso (kg):"));
            double talla = Double.parseDouble(JOptionPane.showInputDialog(this, "Talla (m):"));

            Evaluacion eval = new Evaluacion();
            eval.setPacienteId(p.getId());
            eval.setPesoKg(peso);
            eval.setTallaM(talla);
            eval.setFecha(LocalDateTime.now());

            evaluacionService.registrarEvaluacion(eval);
            JOptionPane.showMessageDialog(this, "Evaluación registrada. IMC: " + eval.getImc());
            actualizarEvaluaciones(p);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos válidos.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al registrar evaluación: " + ex.getMessage());
        }
    }

    private void exportarPdf(ActionEvent e) {
        try {
            String doc = txtDocumento.getText().trim();
            if (doc.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese documento"); return; }

            Optional<Paciente> op = pacienteDAO.findByDocumento(doc);
            if (op.isEmpty()) { JOptionPane.showMessageDialog(this, "Paciente no encontrado"); return; }

            Paciente p = op.get();
            List<Evaluacion> historial = evaluacionService.historialPaciente(p.getId());
            reportService.exportEvaluacionesToPdf(p.getId(), historial, "historial_paciente_" + p.getId() + ".pdf");
            JOptionPane.showMessageDialog(this, "PDF generado correctamente.");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + ex.getMessage());
        }
    }

    private void actualizarEvaluaciones(Paciente p) throws Exception {
        modelEvaluaciones.setRowCount(0);
        List<Evaluacion> historial = evaluacionService.historialPaciente(p.getId());
        for (Evaluacion e : historial) {
            modelEvaluaciones.addRow(new Object[]{
                    e.getFecha().format(fmt),
                    e.getPesoKg(),
                    e.getTallaM(),
                    e.getImc()
            });
        }
    }

    private void actualizarTurnos(Paciente p) throws Exception {
        modelTurnos.setRowCount(0);
        List<Turno> turnos = turnoDAO.findAll();
        for (Turno t : turnos) {
            if (t.getPacienteId() == p.getId()) {
                Optional<Usuario> profOp = usuarioDAO.findById(t.getProfesionalId());
                String nombreProf = profOp.map(u -> u.getNombre() + " " + u.getApellido()).orElse("Sin profesional");
                modelTurnos.addRow(new Object[]{t.getId(), nombreProf, t.getFechaHora().format(fmt), t.getEstado().name()});
            }
        }
    }

    private void abrirTurnoFrame() {
        try {
            String doc = txtDocumento.getText().trim();
            if (doc.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese documento del paciente"); return; }
            Optional<Paciente> op = pacienteDAO.findByDocumento(doc);
            if (op.isEmpty()) { JOptionPane.showMessageDialog(this, "Paciente no encontrado"); return; }

            TurnoFrame tf = new TurnoFrame(op.get(), turnoDAO);
            tf.setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al abrir TurnoFrame: " + ex.getMessage());
        }
    }

    // ================= PLANES =================
    private void cargarPlanes() {
        if (planService == null) return;
        try {
            modelPlanes.setRowCount(0);
            List<Plan> planes = planService.listarPlanes();
            for (Plan p : planes) {
                modelPlanes.addRow(new Object[]{p.getId(), p.getNombre(), p.getTipo(), p.getFechaCreacion()});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar planes: " + ex.getMessage());
        }
    }

    private void abrirPlanFrame(Plan plan) {
        if (planService == null) return;
        PlanFrame pf = new PlanFrame(planService);
        if (plan != null) pf.cargarPlanExistente(plan);
        pf.setVisible(true);
        pf.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                cargarPlanes(); // Recarga tabla al cerrar PlanFrame
            }
        });
    }

    private void borrarPlan() {
        if (planService == null) return;
        int fila = tablaPlanes.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un plan."); return; }

        int id = (int) modelPlanes.getValueAt(fila, 0);
        if (JOptionPane.showConfirmDialog(this, "¿Está seguro de borrar el plan seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                planService.borrarPlan(id);
                JOptionPane.showMessageDialog(this, "Plan borrado correctamente.");
                cargarPlanes();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error al borrar plan: " + ex.getMessage());
            }
        }
    }
    private void cerrarSesion() {
    // Cierra el MainFrame actual
    this.dispose();

    // Abre el LoginFrame nuevamente
    LoginFrame login = new LoginFrame();
    login.setVisible(true);
}

}
