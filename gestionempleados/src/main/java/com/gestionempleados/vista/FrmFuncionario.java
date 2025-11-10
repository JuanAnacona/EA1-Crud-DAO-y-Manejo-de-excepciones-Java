package com.gestionempleados.vista;


import com.gestionempleados.dao.DAOException;
import com.gestionempleados.dao.FuncionarioDAO;
import com.gestionempleados.modelo.Funcionario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class FrmFuncionario extends JFrame {

    private FuncionarioDAO dao = new FuncionarioDAO();

    // Campos del formulario
    private JTextField tfId = new JTextField(6);
    private JComboBox<String> cbTipo = new JComboBox<>(new String[] {"CC","TI","CE"});
    private JTextField tfNumero = new JTextField(12);
    private JTextField tfNombres = new JTextField(20);
    private JTextField tfApellidos = new JTextField(20);
    private JTextField tfEstadoCivil = new JTextField(12);
    private JComboBox<String> cbSexo = new JComboBox<>(new String[] {"M","F","O"});
    private JTextField tfDireccion = new JTextField(25);
    private JTextField tfTelefono = new JTextField(12);
    private JTextField tfFechaNacimiento = new JTextField(10); // yyyy-mm-dd

    private DefaultTableModel tableModel;
    private JTable tabla;

    public FrmFuncionario() {
        super("Gestion Funcionario - CRUD básico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        initUI();
        cargarTabla();
    }

    private void initUI() {
        JPanel pnlForm = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        // Row: ID (no editable)
        c.gridx = 0; c.gridy = row; pnlForm.add(new JLabel("ID:"), c);
        c.gridx = 1; pnlForm.add(tfId, c); tfId.setEditable(false);

        // Tipo y número
        row++;
        c.gridx = 0; c.gridy = row; pnlForm.add(new JLabel("Tipo ID:"), c);
        c.gridx = 1; pnlForm.add(cbTipo, c);
        c.gridx = 2; pnlForm.add(new JLabel("Número ID:"), c);
        c.gridx = 3; pnlForm.add(tfNumero, c);

        // Nombres/Apellidos
        row++;
        c.gridx = 0; c.gridy = row; pnlForm.add(new JLabel("Nombres:"), c);
        c.gridx = 1; pnlForm.add(tfNombres, c);
        c.gridx = 2; pnlForm.add(new JLabel("Apellidos:"), c);
        c.gridx = 3; pnlForm.add(tfApellidos, c);

        // Estado civil / Sexo
        row++;
        c.gridx = 0; c.gridy = row; pnlForm.add(new JLabel("Estado civil:"), c);
        c.gridx = 1; pnlForm.add(tfEstadoCivil, c);
        c.gridx = 2; pnlForm.add(new JLabel("Sexo:"), c);
        c.gridx = 3; pnlForm.add(cbSexo, c);

        // Dirección / Teléfono
        row++;
        c.gridx = 0; c.gridy = row; pnlForm.add(new JLabel("Dirección:"), c);
        c.gridx = 1; c.gridwidth = 3; pnlForm.add(tfDireccion, c); c.gridwidth = 1;

        row++;
        c.gridx = 0; c.gridy = row; pnlForm.add(new JLabel("Teléfono:"), c);
        c.gridx = 1; pnlForm.add(tfTelefono, c);
        c.gridx = 2; pnlForm.add(new JLabel("Fecha Nac (yyyy-mm-dd):"), c);
        c.gridx = 3; pnlForm.add(tfFechaNacimiento, c);

        // Botones
        JPanel pnlButtons = new JPanel();
        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnLimpiar = new JButton("Limpiar");

        pnlButtons.add(btnAgregar);
        pnlButtons.add(btnActualizar);
        pnlButtons.add(btnEliminar);
        pnlButtons.add(btnBuscar);
        pnlButtons.add(btnLimpiar);

        btnAgregar.addActionListener(e -> agregar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnBuscar.addActionListener(e -> buscar());
        btnLimpiar.addActionListener(e -> limpiar());

        // Tabla
        String[] cols = {"ID","Tipo","Número","Nombres","Apellidos","Estado Civil","Sexo","Dirección","Teléfono","Fecha Nac"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(tableModel);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.addMouseListener(new MouseAdapter(){
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) cargarSeleccionATabla();
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);

        // Layout principal (split)
        JPanel left = new JPanel(new BorderLayout());
        left.add(pnlForm, BorderLayout.NORTH);
        left.add(pnlButtons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, scroll);
        split.setDividerLocation(420);
        add(split, BorderLayout.CENTER);
    }

    private void cargarTabla() {
        try {
            List<Funcionario> lista = dao.listarTodos();
            tableModel.setRowCount(0);
            for (Funcionario f : lista) {
                tableModel.addRow(new Object[]{
                        f.getId(),
                        f.getTipoIdentificacion(),
                        f.getNumeroIdentificacion(),
                        f.getNombres(),
                        f.getApellidos(),
                        f.getEstadoCivil(),
                        f.getSexo(),
                        f.getDireccion(),
                        f.getTelefono(),
                        f.getFechaNacimiento()
                });
            }
        } catch (DAOException e) {
            mostrarError("Error al cargar tabla: " + e.getMessage());
        }
    }

    private void cargarSeleccionATabla() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        tfId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        cbTipo.setSelectedItem(tableModel.getValueAt(row,1));
        tfNumero.setText((String)tableModel.getValueAt(row,2));
        tfNombres.setText((String)tableModel.getValueAt(row,3));
        tfApellidos.setText((String)tableModel.getValueAt(row,4));
        tfEstadoCivil.setText((String)tableModel.getValueAt(row,5));
        cbSexo.setSelectedItem(tableModel.getValueAt(row,6));
        tfDireccion.setText((String)tableModel.getValueAt(row,7));
        tfTelefono.setText((String)tableModel.getValueAt(row,8));
        tfFechaNacimiento.setText((String) tableModel.getValueAt(row,9));
    }

    private Funcionario construirDesdeFormulario() {
        Funcionario f = new Funcionario();
        if (!tfId.getText().trim().isEmpty()) {
            try { f.setId(Integer.parseInt(tfId.getText().trim())); }
            catch (NumberFormatException e) { mostrarError("ID inválido."); return null; }
        }
        f.setTipoIdentificacion((String) cbTipo.getSelectedItem());
        f.setNumeroIdentificacion(tfNumero.getText().trim());
        f.setNombres(tfNombres.getText().trim());
        f.setApellidos(tfApellidos.getText().trim());
        f.setEstadoCivil(tfEstadoCivil.getText().trim());
        f.setSexo((String) cbSexo.getSelectedItem());
        f.setDireccion(tfDireccion.getText().trim());
        f.setTelefono(tfTelefono.getText().trim());
        f.setFechaNacimiento(tfFechaNacimiento.getText().trim()); // validar formato yyyy-mm-dd opcionalmente
        return f;
    }

    private void agregar() {
        Funcionario f = construirDesdeFormulario();
        if (f == null) return;
        try {
            int id = dao.crear(f);
            mostrarInfo("Funcionario creado con ID: " + id);
            cargarTabla();
            limpiar();
        } catch (DAOException e) {
            mostrarError("Error al crear: " + e.getMessage());
        }
    }

    private void actualizar() {
        Funcionario f = construirDesdeFormulario();
        if (f == null) return;
        if (f.getId() == 0) { mostrarError("Seleccione o ingrese el ID a actualizar."); return; }
        try {
            dao.actualizar(f);
            mostrarInfo("Funcionario actualizado.");
            cargarTabla();
            limpiar();
        } catch (DAOException e) {
            mostrarError("Error al actualizar: " + e.getMessage());
        }
    }

    private void eliminar() {
        String sId = tfId.getText().trim();
        if (sId.isEmpty()) { mostrarError("Seleccione o ingrese el ID a eliminar."); return; }
        int id;
        try { id = Integer.parseInt(sId); } catch (NumberFormatException ex) { mostrarError("ID inválido."); return; }
        int resp = JOptionPane.showConfirmDialog(this, "¿Eliminar funcionario ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(id);
            mostrarInfo("Funcionario eliminado.");
            cargarTabla();
            limpiar();
        } catch (DAOException e) {
            mostrarError("Error al eliminar: " + e.getMessage());
        }
    }

    private void buscar() {
        String sNumero = tfNumero.getText().trim();
        String sId = tfId.getText().trim();
        try {
            Funcionario f = null;
            if (!sId.isEmpty()) {
                try {
                    f = dao.buscarPorId(Integer.parseInt(sId));
                } catch (NumberFormatException ex) {
                    mostrarError("ID inválido.");
                    return;
                }
            } else if (!sNumero.isEmpty()) {
                f = dao.buscarPorNumeroIdentificacion(sNumero);
            } else {
                mostrarError("Ingrese ID o Número de identificación para buscar.");
                return;
            }

            if (f == null) {
                mostrarInfo("Funcionario no encontrado.");
            } else {
                // Mostrar en formulario
                tfId.setText(String.valueOf(f.getId()));
                cbTipo.setSelectedItem(f.getTipoIdentificacion());
                tfNumero.setText(f.getNumeroIdentificacion());
                tfNombres.setText(f.getNombres());
                tfApellidos.setText(f.getApellidos());
                tfEstadoCivil.setText(f.getEstadoCivil());
                cbSexo.setSelectedItem(f.getSexo());
                tfDireccion.setText(f.getDireccion());
                tfTelefono.setText(f.getTelefono());
                tfFechaNacimiento.setText(f.getFechaNacimiento());
            }

        } catch (DAOException e) {
            mostrarError("Error al buscar: " + e.getMessage());
        }
    }

    private void limpiar() {
        tfId.setText("");
        cbTipo.setSelectedIndex(0);
        tfNumero.setText("");
        tfNombres.setText("");
        tfApellidos.setText("");
        tfEstadoCivil.setText("");
        cbSexo.setSelectedIndex(0);
        tfDireccion.setText("");
        tfTelefono.setText("");
        tfFechaNacimiento.setText("");
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}
