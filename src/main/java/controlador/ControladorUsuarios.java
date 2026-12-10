package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Usuario;
import persistencia.UsuarioDAO;
import vista.IFUsuarios;

// Controlador del módulo de Usuarios: lista los usuarios y permite eliminarlos (solo el administrador)
public class ControladorUsuarios {

    private Usuario modelo;
    private IFUsuarios vista;
    private Usuario usuarioActual; // usuario que inició sesión
    private UsuarioDAO dao = new UsuarioDAO();
    private int idSeleccionado = 0; // 0 = ningun usuario seleccionado
    private String correoSeleccionado = "";

    public ControladorUsuarios(Usuario modelo, IFUsuarios vista, Usuario usuarioActual) {
        this.modelo = modelo;
        this.usuarioActual = usuarioActual;
        this.vista = vista;
        mostrarDatos();

        this.vista.btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarDatos();
                mostrarDatos();
            }
        });

        // Al hacer clic en una fila se guarda el usuario seleccionado
        this.vista.tblUsuarios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int rec = vista.tblUsuarios.getSelectedRow();
                if (rec < 0) {
                    return;
                }
                idSeleccionado = Integer.parseInt(vista.tblUsuarios.getValueAt(rec, 0).toString());
                correoSeleccionado = vista.tblUsuarios.getValueAt(rec, 3).toString();
            }
        });
    }//Final constructor

    public void eliminarDatos() {
        // Regla de permisos: solo el administrador puede eliminar usuarios
        if (!usuarioActual.esAdmin()) {
            JOptionPane.showMessageDialog(vista, "Solo el administrador puede eliminar usuarios.",
                    "Permiso denegado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione un usuario de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (correoSeleccionado.equals("admin@clinvet.com")) {
            JOptionPane.showMessageDialog(vista, "No se puede eliminar al administrador.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Desea eliminar el usuario seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.eliminar(idSeleccionado); // el DAO borra en MySQL
            JOptionPane.showMessageDialog(vista, "Usuario eliminado con éxito");
            idSeleccionado = 0;
            correoSeleccionado = "";
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al eliminar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final eliminarDatos

    // Llena el JTable con los usuarios que devuelve el DAO
    public void mostrarDatos() {
        try {
            vista.tblUsuarios.setModel(dao.listar());
            vista.lblTotal.setText("Total de usuarios: " + vista.tblUsuarios.getRowCount());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al listar los usuarios: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final mostrarDatos
}//Final ControladorUsuarios
