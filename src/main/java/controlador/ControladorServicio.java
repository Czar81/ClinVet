package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Servicio;
import persistencia.ServicioDAO;
import vista.IFServicios;

// Controlador del mantenimiento de Servicios y precios (la lista que se ve en el inicio)
public class ControladorServicio {

    private Servicio modelo;
    private IFServicios vista;
    private ServicioDAO dao = new ServicioDAO(); // DAO que hace el CRUD en la base de datos
    private int idSeleccionado = 0; // 0 = ningun servicio seleccionado

    public ControladorServicio(Servicio modelo, IFServicios vista) {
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
        this.vista.tblServicios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int rec = vista.tblServicios.getSelectedRow();
                if (rec < 0) {
                    return;
                }
                idSeleccionado = Integer.parseInt(vista.tblServicios.getValueAt(rec, 0).toString());
                vista.txtId.setText(vista.tblServicios.getValueAt(rec, 0).toString());
                vista.txtNombre.setText(vista.tblServicios.getValueAt(rec, 1).toString());
                vista.txtPrecio.setText(vista.tblServicios.getValueAt(rec, 2).toString());
            }
        });
    }//Final constructor

    // Revisa los datos con el Modelo y los pasa al objeto Servicio; devuelve false si hay un error
    private boolean leerFormulario() {
        modelo = new Servicio();
        String error = modelo.validar(vista.txtNombre.getText(), vista.txtPrecio.getText());
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(vista, error, "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        modelo.setNombre(vista.txtNombre.getText().trim());
        modelo.setPrecio(Double.parseDouble(vista.txtPrecio.getText().trim()));
        return true;
    }//Final leerFormulario

    public void agregarDatos() {
        if (!leerFormulario()) {
            return;
        }
        try {
            if (dao.nombreExiste(modelo.getNombre(), 0)) {
                JOptionPane.showMessageDialog(vista, "Ya existe un servicio con ese nombre.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.agregar(modelo); // el DAO guarda en MySQL
            JOptionPane.showMessageDialog(vista, "Servicio registrado con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al registrar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final agregarDatos

    public void modificarDatos() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione un servicio de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!leerFormulario()) {
            return;
        }
        modelo.setIdServicio(idSeleccionado);
        try {
            if (dao.nombreExiste(modelo.getNombre(), idSeleccionado)) {
                JOptionPane.showMessageDialog(vista, "Ya existe otro servicio con ese nombre.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.modificar(modelo); // el DAO actualiza en MySQL
            JOptionPane.showMessageDialog(vista, "Servicio actualizado con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al actualizar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final modificarDatos

    public void eliminarDatos() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione un servicio de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Desea eliminar el servicio seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.eliminar(idSeleccionado); // el DAO borra en MySQL
            JOptionPane.showMessageDialog(vista, "Servicio eliminado con éxito");
            limpiarCampos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al eliminar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final eliminarDatos

    // Llena el JTable con los servicios que devuelve el DAO
    public void mostrarDatos() {
        try {
            vista.tblServicios.setModel(dao.listar());
            vista.lblResultados.setText("Servicios registrados: " + vista.tblServicios.getRowCount());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al listar los servicios: " + e.getMessage(),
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
            vista.tblServicios.setModel(dao.buscar(texto));
            vista.lblResultados.setText("Resultados de la búsqueda: " + vista.tblServicios.getRowCount());
            if (vista.tblServicios.getRowCount() == 0) {
                JOptionPane.showMessageDialog(vista, "No se encontraron servicios con ese nombre.",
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
        vista.txtPrecio.setText("");
        vista.tblServicios.clearSelection();
        idSeleccionado = 0;
        vista.txtNombre.requestFocus();
    }//Final limpiarCampos
}//Final ControladorServicio
