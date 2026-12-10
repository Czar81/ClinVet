package controlador;

import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Usuario;
import persistencia.UsuarioDAO;
import vista.FormLogin;
import vista.FormMDI;
import vista.FormRecuperar;
import vista.FormRegistro;

// Controlador del Login: valida las credenciales contra MySQL y abre el MDI
public class ControladorLogin {

    private Usuario modelo;
    private FormLogin vista;
    private UsuarioDAO dao = new UsuarioDAO(); // DAO que consulta la base de datos

    public ControladorLogin(Usuario modelo, FormLogin vista) {
        this.modelo = modelo;
        this.vista = vista;

        this.vista.btnIniciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarSesion();
            }
        });

        this.vista.btnOlvido.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirRecuperar();
            }
        });

        this.vista.btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirRegistro();
            }
        });
    }//Final constructor

    public void iniciarSesion() {
        String correo = vista.txtCorreo.getText().trim();
        String contrasena = new String(vista.txtContrasena.getPassword());

        // Validación: los dos campos son obligatorios
        if (correo.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Digite el correo y la contraseña.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Usuario encontrado = dao.login(correo, contrasena); // el DAO consulta MySQL
            if (encontrado == null) {
                JOptionPane.showMessageDialog(vista, "Correo o contraseña incorrectos.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                vista.txtContrasena.setText("");
                vista.txtContrasena.requestFocus();
                return;
            }
            JOptionPane.showMessageDialog(vista, "Bienvenido(a) " + encontrado.getNombre());
            FormMDI mdi = new FormMDI();
            ControladorMDI controladorMDI = new ControladorMDI(mdi, encontrado);
            mdi.setVisible(true);
            vista.dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al iniciar sesión: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final iniciarSesion

    public void abrirRegistro() {
        FormRegistro registro = new FormRegistro();
        ControladorRegistro controladorRegistro = new ControladorRegistro(new Usuario(), registro, vista);
        vista.setVisible(false);
        registro.setVisible(true);
    }//Final abrirRegistro

    public void abrirRecuperar() {
        FormRecuperar recuperar = new FormRecuperar();
        ControladorRecuperar controladorRecuperar = new ControladorRecuperar(recuperar, vista);
        vista.setVisible(false);
        recuperar.setVisible(true);
    }//Final abrirRecuperar
}//Final ControladorLogin
