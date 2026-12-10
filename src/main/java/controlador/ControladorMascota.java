package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Mascota;
import persistencia.MascotaDAO;
import vista.IFMascotas;

// Controlador del mantenimiento de Mascotas
public class ControladorMascota {

    private Mascota modelo;
    private IFMascotas vista;
    private MascotaDAO dao = new MascotaDAO(); // DAO que hace el CRUD en la base de datos
    private int idSeleccionado = 0; // 0 = ninguna mascota seleccionada

    public ControladorMascota(Mascota modelo, IFMascotas vista) {
        this.modelo = modelo;
        this.vista = vista;
        mostrarDatos();

        this.vista.btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarDatos();
                mostrarDatos();
            }
        });

        this.vista.btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarDatos();
                mostrarDatos();
            }
        });

        this.vista.btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarDatos();
                mostrarDatos();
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

        // Al hacer clic en una fila de la tabla, sus datos pasan a los campos
        this.vista.tblMascotas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int rec = vista.tblMascotas.getSelectedRow();
                if (rec < 0) {
                    return;
                }
                idSeleccionado = Integer.parseInt(vista.tblMascotas.getValueAt(rec, 0).toString());
                vista.txtId.setText(vista.tblMascotas.getValueAt(rec, 0).toString());
                vista.txtNombre.setText(vista.tblMascotas.getValueAt(rec, 1).toString());
                vista.cmbEspecie.setSelectedItem(vista.tblMascotas.getValueAt(rec, 2).toString());
                vista.txtRaza.setText(vista.tblMascotas.getValueAt(rec, 3).toString());
                vista.txtEdad.setText(vista.tblMascotas.getValueAt(rec, 4).toString());
                vista.txtDueno.setText(vista.tblMascotas.getValueAt(rec, 5).toString());
                vista.txtTelefono.setText(vista.tblMascotas.getValueAt(rec, 6).toString());
            }
        });
    }//Final constructor

    // Pasa los datos de los campos al objeto Mascota
    private void leerFormulario() {
        modelo = new Mascota();
        modelo.setNombre(vista.txtNombre.getText());
        // el combo es editable: se toma lo que esté escrito o seleccionado
        if (vista.cmbEspecie.getSelectedItem() == null) {
            modelo.setEspecie("");
        } else {
            modelo.setEspecie(vista.cmbEspecie.getSelectedItem().toString());
        }
        modelo.setRaza(vista.txtRaza.getText());
        modelo.setEdad(vista.txtEdad.getText());
        modelo.setNombreDueno(vista.txtDueno.getText());
        modelo.setTelefonoDueno(vista.txtTelefono.getText());
    }//Final leerFormulario

    public void agregarDatos() {
        leerFormulario();

        // Validación: evita registrar campos vacíos o con formato incorrecto
        String error = modelo.validar();
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(vista, error, "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dao.agregar(modelo); // el DAO guarda en MySQL
            JOptionPane.showMessageDialog(vista, "Mascota registrada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al registrar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final agregarDatos

    public void modificarDatos() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione una mascota de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        leerFormulario();
        modelo.setIdMascota(idSeleccionado);

        String error = modelo.validar();
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(vista, error, "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dao.modificar(modelo); // el DAO actualiza en MySQL
            JOptionPane.showMessageDialog(vista, "Mascota actualizada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al actualizar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final modificarDatos

    public void eliminarDatos() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione una mascota de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Desea eliminar la mascota seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // La llave foránea no deja borrar una mascota que tiene citas, por eso se revisa antes
            if (dao.tieneCitas(idSeleccionado)) {
                JOptionPane.showMessageDialog(vista, "No se puede eliminar: la mascota tiene citas registradas.\n"
                        + "Elimine primero sus citas.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dao.eliminar(idSeleccionado); // el DAO borra en MySQL
            JOptionPane.showMessageDialog(vista, "Mascota eliminada con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al eliminar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final eliminarDatos

    // Llena el JTable con las mascotas que devuelve el DAO
    public void mostrarDatos() {
        try {
            vista.tblMascotas.setModel(dao.listar());
            vista.lblResultados.setText("Mascotas registradas: " + vista.tblMascotas.getRowCount());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al listar las mascotas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final mostrarDatos

    // Busca por nombre exacto; si el campo está vacío vuelve a mostrar todo
    public void buscarDatos() {
        String texto = vista.txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            mostrarDatos();
            return;
        }
        try {
            vista.tblMascotas.setModel(dao.buscar(texto));
            vista.lblResultados.setText("Resultados de la búsqueda: " + vista.tblMascotas.getRowCount());
            if (vista.tblMascotas.getRowCount() == 0) {
                JOptionPane.showMessageDialog(vista, "No se encontraron mascotas con ese nombre.",
                        "Buscar", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al buscar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final buscarDatos

    public void limpiarCampos() {
        vista.txtId.setText("");
        vista.txtNombre.setText("");
        vista.cmbEspecie.setSelectedIndex(0);
        vista.txtRaza.setText("");
        vista.txtEdad.setText("");
        vista.txtDueno.setText("");
        vista.txtTelefono.setText("");
        vista.tblMascotas.clearSelection();
        idSeleccionado = 0;
        vista.txtNombre.requestFocus();
    }//Final limpiarCampos
}//Final ControladorMascota
