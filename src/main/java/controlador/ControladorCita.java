package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Cita;
import persistencia.CitaDAO;
import persistencia.MascotaDAO;
import vista.IFCitas;

// Controlador del mantenimiento de Citas
public class ControladorCita {

    private Cita modelo;
    private IFCitas vista;
    private CitaDAO dao = new CitaDAO(); // DAO que hace el CRUD en la base de datos
    private MascotaDAO daoMascota = new MascotaDAO(); // para llenar el combo de mascotas
    private int idSeleccionado = 0; // 0 = ninguna cita seleccionada

    public ControladorCita(Cita modelo, IFCitas vista) {
        this.modelo = modelo;
        this.vista = vista;
        cargarMascotas();
        mostrarTodo();

        this.vista.btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarDatos();
                mostrarTodo();
            }
        });

        this.vista.btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarDatos();
                mostrarTodo();
            }
        });

        this.vista.btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarDatos();
                mostrarTodo();
            }
        });

        this.vista.btnCancelarCita.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelarCita();
                mostrarTodo();
            }
        });

        this.vista.btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarDatos();
            }
        });

        this.vista.btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarCampos();
            }
        });

        // Al elegir un estado en el filtro la tabla se actualiza de una vez
        this.vista.cmbFiltroEstado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filtrarPorEstado();
            }
        });

        this.vista.btnTodos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarTodo();
            }
        });

        // Al hacer clic en una fila de la tabla, sus datos pasan a los campos
        this.vista.tblCitas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int rec = vista.tblCitas.getSelectedRow();
                if (rec < 0) {
                    return;
                }
                idSeleccionado = Integer.parseInt(vista.tblCitas.getValueAt(rec, 0).toString());
                vista.txtId.setText(vista.tblCitas.getValueAt(rec, 0).toString());
                vista.cmbMascota.setSelectedItem(vista.tblCitas.getValueAt(rec, 1).toString()); // columna MASCOTA
                vista.txtFecha.setText(vista.tblCitas.getValueAt(rec, 2).toString());
                vista.txtHora.setText(vista.tblCitas.getValueAt(rec, 3).toString());
                vista.txtMotivo.setText(vista.tblCitas.getValueAt(rec, 4).toString());
                vista.txtVeterinario.setText(vista.tblCitas.getValueAt(rec, 5).toString());
                vista.cmbEstado.setSelectedItem(vista.tblCitas.getValueAt(rec, 6).toString());
            }
        });
    }//Final constructor

    // Llena el combo con los nombres de las mascotas registradas
    public void cargarMascotas() {
        try {
            daoMascota.llenarCombo(vista.cmbMascota);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al cargar las mascotas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final cargarMascotas

    // Pasa los datos de los campos al objeto Cita
    private void leerFormulario() {
        modelo = new Cita();
        // El combo muestra el nombre, pero en la cita se guarda el id (la llave foránea)
        // por eso se le pide al DAO que traduzca el nombre a id
        if (vista.cmbMascota.getSelectedItem() != null) {
            try {
                modelo.setIdMascota(daoMascota.obtenerId(vista.cmbMascota.getSelectedItem().toString()));
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(vista, "Error al buscar la mascota: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        modelo.setFecha(vista.txtFecha.getText());
        modelo.setHora(vista.txtHora.getText());
        modelo.setMotivo(vista.txtMotivo.getText());
        modelo.setVeterinario(vista.txtVeterinario.getText());
        modelo.setEstado(vista.cmbEstado.getSelectedItem().toString());
    }//Final leerFormulario

    public void agregarDatos() {
        leerFormulario();

        // Validación: evita registrar campos vacíos, fecha u hora con formato incorrecto
        String error = modelo.validar();
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(vista, error, "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dao.agregar(modelo); // el DAO guarda en MySQL
            JOptionPane.showMessageDialog(vista, "Cita registrada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al registrar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final agregarDatos

    public void modificarDatos() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione una cita de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        leerFormulario();
        modelo.setIdCita(idSeleccionado);

        String error = modelo.validar();
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(vista, error, "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dao.modificar(modelo); // el DAO actualiza en MySQL
            JOptionPane.showMessageDialog(vista, "Cita actualizada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al actualizar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final modificarDatos

    public void eliminarDatos() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione una cita de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Desea eliminar la cita seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(idSeleccionado); // el DAO borra en MySQL
            JOptionPane.showMessageDialog(vista, "Cita eliminada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al eliminar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final eliminarDatos

    // Muestra todas las citas y deja el filtro de estado en "Todos"
    public void mostrarTodo() {
        vista.cmbFiltroEstado.setSelectedIndex(0); // "Todos"
        mostrarDatos("");
    }//Final mostrarTodo

    // Filtra la tabla según el estado elegido en el combo ("Todos" = todas las citas)
    public void filtrarPorEstado() {
        if (vista.cmbFiltroEstado.getSelectedIndex() == 0) {
            mostrarDatos(""); // "" = todas
        } else {
            mostrarDatos(vista.cmbFiltroEstado.getSelectedItem().toString());
        }
    }//Final filtrarPorEstado

    // Cancela la cita seleccionada: solo cambia su estado a "Cancelada" (no la borra)
    public void cancelarCita() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione la cita que desea cancelar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int rec = vista.tblCitas.getSelectedRow();
        String estado = "";
        if (rec >= 0) {
            estado = vista.tblCitas.getValueAt(rec, 6).toString(); // columna ESTADO
        }
        if (estado.equals("Cancelada")) {
            JOptionPane.showMessageDialog(vista, "Esa cita ya está cancelada.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (estado.equals("Atendida")) {
            JOptionPane.showMessageDialog(vista, "No se puede cancelar una cita que ya fue atendida.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Desea cancelar la cita seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.cambiarEstado(idSeleccionado, "Cancelada"); // el DAO actualiza en MySQL
            JOptionPane.showMessageDialog(vista, "Cita cancelada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al cancelar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final cancelarCita

    // Llena el JTable con las citas que devuelve el DAO ("" = todas)
    public void mostrarDatos(String estado) {
        try {
            vista.tblCitas.setModel(dao.listar(estado));
            vista.lblResultados.setText("Citas mostradas: " + vista.tblCitas.getRowCount());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al listar las citas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final mostrarDatos

    // Busca por nombre exacto; si el campo está vacío vuelve a mostrar todo
    public void buscarDatos() {
        String texto = vista.txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            mostrarTodo();
            return;
        }
        try {
            vista.tblCitas.setModel(dao.buscar(texto));
            vista.lblResultados.setText("Resultados de la búsqueda: " + vista.tblCitas.getRowCount());
            if (vista.tblCitas.getRowCount() == 0) {
                JOptionPane.showMessageDialog(vista, "No se encontraron citas de una mascota con ese nombre.",
                        "Buscar", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al buscar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final buscarDatos

    public void limpiarCampos() {
        vista.txtId.setText("");
        if (vista.cmbMascota.getItemCount() > 0) {
            vista.cmbMascota.setSelectedIndex(0);
        }
        vista.txtFecha.setText("");
        vista.txtHora.setText("");
        vista.txtMotivo.setText("");
        vista.txtVeterinario.setText("");
        vista.cmbEstado.setSelectedIndex(0);
        vista.tblCitas.clearSelection();
        idSeleccionado = 0;
        vista.txtFecha.requestFocus();
    }//Final limpiarCampos
}//Final ControladorCita
