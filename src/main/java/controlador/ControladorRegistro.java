package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Usuario;
import persistencia.UsuarioDAO;
import vista.FormLogin;
import vista.FormRegistro;

// Controlador del Registro de usuarios nuevos
public class ControladorRegistro {

    private Usuario modelo;
    private FormRegistro vista;
    private FormLogin login; // al cerrar el registro se vuelve a mostrar el login
    private UsuarioDAO dao = new UsuarioDAO();

    public ControladorRegistro(Usuario modelo, FormRegistro vista, FormLogin login) {
        this.modelo = modelo;
        this.vista = vista;
        this.login = login;

        this.vista.btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarDatos();
            }
        });

        this.vista.btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarCampos();
            }
        });

        this.vista.btnRegresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vista.dispose();
            }
        });

        // Cuando la ventana se cierra (con el botón o con la X) se regresa al login
        this.vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                login.setVisible(true);
            }
        });
    }//Final constructor

    public void guardarDatos() {
        modelo = new Usuario();
        modelo.setNombre(vista.txtNombre.getText());
        modelo.setTelefono(vista.txtTelefono.getText());
        modelo.setCorreo(vista.txtCorreo.getText());
        modelo.setContrasena(new String(vista.txtContrasena.getPassword()));

        // Validación: campos obligatorios, formato del correo, teléfono y contraseña
        String error = modelo.validar();
        if (error.isEmpty() && !modelo.getContrasena().equals(new String(vista.txtConfirmar.getPassword()))) {
            error = "La confirmación no coincide con la contraseña.";
        }
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(vista, error, "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Validación: el correo no debe estar repetido
            if (dao.correoExiste(modelo.getCorreo())) {
                JOptionPane.showMessageDialog(vista, "Ya existe un usuario registrado con ese correo.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dao.agregar(modelo); // el DAO guarda en MySQL
            JOptionPane.showMessageDialog(vista, "Usuario registrado con éxito. Ya puede iniciar sesión.");
            login.txtCorreo.setText(modelo.getCorreo().trim());
            vista.dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al registrar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final guardarDatos

    public void limpiarCampos() {
        vista.txtNombre.setText("");
        vista.txtTelefono.setText("");
        vista.txtCorreo.setText("");
        vista.txtContrasena.setText("");
        vista.txtConfirmar.setText("");
        vista.txtNombre.requestFocus();
    }//Final limpiarCampos
}//Final ControladorRegistro
