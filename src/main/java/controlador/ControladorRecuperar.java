package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import persistencia.UsuarioDAO;
import vista.FormLogin;
import vista.FormRecuperar;

// Controlador de la recuperación de contraseña.
// Método elegido: si el correo y el teléfono coinciden con un usuario, se le asigna una
// contraseña temporal nueva (se guarda en MySQL) y se le muestra en pantalla.
public class ControladorRecuperar {

    private FormRecuperar vista;
    private FormLogin login;
    private UsuarioDAO dao = new UsuarioDAO();

    public ControladorRecuperar(FormRecuperar vista, FormLogin login) {
        this.vista = vista;
        this.login = login;

        this.vista.btnRecuperar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recuperarContrasena();
            }
        });

        this.vista.btnRegresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vista.dispose();
            }
        });

        this.vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                login.setVisible(true);
            }
        });
    }//Final constructor

    public void recuperarContrasena() {
        String correo = vista.txtCorreo.getText().trim();
        String telefono = vista.txtTelefono.getText().trim();

        if (correo.isEmpty() || telefono.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Digite el correo y el teléfono con los que se registró.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!dao.datosCoinciden(correo, telefono)) {
                JOptionPane.showMessageDialog(vista, "El correo y el teléfono no coinciden con ningún usuario.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Contraseña temporal: "Vet" + el teléfono del usuario (ejemplo: 88881234 -> Vet88881234)
            String temporal = "Vet" + telefono;
            dao.cambiarContrasena(correo, temporal); // el DAO actualiza MySQL
            JOptionPane.showMessageDialog(vista, "Su contraseña temporal es: " + temporal
                    + "\nUse esta contraseña para iniciar sesión.", "Contraseña recuperada",
                    JOptionPane.INFORMATION_MESSAGE);
            login.txtCorreo.setText(correo);
            vista.dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al recuperar la contraseña: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final recuperarContrasena
}//Final ControladorRecuperar
