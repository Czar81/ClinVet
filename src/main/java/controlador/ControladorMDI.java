package controlador;

import java.awt.event.*;
import javax.swing.ImageIcon;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;
import java.sql.SQLException;
import modelo.Cita;
import modelo.Mascota;
import modelo.Servicio;
import modelo.Usuario;
import persistencia.CitaDAO;
import persistencia.MascotaDAO;
import persistencia.ServicioDAO;
import persistencia.UsuarioDAO;
import vista.FormLogin;
import vista.FormMDI;
import vista.IFCitas;
import vista.IFMascotas;
import vista.IFServicios;
import vista.IFUsuarios;

// Controlador del MDI: abre los formularios internos (JInternalFrame) desde el menú
public class ControladorMDI {

    private FormMDI vista;
    private Usuario usuarioActual; // usuario que inició sesión (lo manda el ControladorLogin)
    // Las ventanas internas se guardan aquí para no abrir dos veces la misma
    private IFUsuarios ifUsuarios;
    private IFServicios ifServicios;
    private IFMascotas ifMascotas;
    private IFCitas ifCitas;
    private ControladorCita controladorCita; // se guarda para recargar el combo de mascotas
    private MascotaDAO daoMascota = new MascotaDAO();
    private UsuarioDAO daoUsuario = new UsuarioDAO();
    private CitaDAO daoCita = new CitaDAO();
    private ServicioDAO daoServicio = new ServicioDAO();

    public ControladorMDI(FormMDI vista, Usuario usuarioActual) {
        this.vista = vista;
        this.usuarioActual = usuarioActual;
        this.vista.setTitle("clinvet - Sesión: " + usuarioActual.getNombre());
        this.vista.lblSesion.setText("Bienvenido(a), " + usuarioActual.getNombre());
        cargarPanel();

        this.vista.btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarPanel();
            }
        });

        this.vista.itmUsuarios.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Si nunca se abrió o ya la cerraron con la X, se crea de nuevo con su controlador
                if (ifUsuarios == null || ifUsuarios.isClosed()) {
                    ifUsuarios = new IFUsuarios();
                    ControladorUsuarios controlador = new ControladorUsuarios(new Usuario(), ifUsuarios, usuarioActual);
                }
                abrir(ifUsuarios);
            }
        });

        this.vista.itmServicios.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (ifServicios == null || ifServicios.isClosed()) {
                    ifServicios = new IFServicios();
                    ControladorServicio controlador = new ControladorServicio(new Servicio(), ifServicios);
                }
                abrir(ifServicios);
            }
        });

        this.vista.itmUsuarioActual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarUsuarioActual();
            }
        });

        this.vista.itmMascotas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (ifMascotas == null || ifMascotas.isClosed()) {
                    ifMascotas = new IFMascotas();
                    ControladorMascota controlador = new ControladorMascota(new Mascota(), ifMascotas);
                }
                abrir(ifMascotas);
            }
        });

        this.vista.itmCitas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (ifCitas == null || ifCitas.isClosed()) {
                    ifCitas = new IFCitas();
                    controladorCita = new ControladorCita(new Cita(), ifCitas);
                } else {
                    // ya estaba abierta: se recarga el combo por si se registraron mascotas nuevas
                    controladorCita.cargarMascotas();
                }
                abrir(ifCitas);
            }
        });

        this.vista.itmAcerca.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarAcercaDe();
            }
        });

        this.vista.itmCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });
    }//Final constructor

    // Mete el formulario interno en el JDesktopPane (escritorio) y lo muestra
    private void abrir(JInternalFrame formulario) {
        // getParent() == null quiere decir que todavía no está dentro del escritorio
        if (formulario.getParent() == null) {
            vista.escritorio.add(formulario);
        }
        formulario.setVisible(true);
        formulario.toFront(); // la pone encima de las otras ventanas
    }//Final abrir

    // Muestra los datos del usuario que inició sesión
    private void mostrarUsuarioActual() {
        String tipo = "Usuario normal";
        if (usuarioActual.esAdmin()) {
            tipo = "Administrador";
        }
        JOptionPane.showMessageDialog(vista,
                "Nombre: " + usuarioActual.getNombre() + "\nCorreo: " + usuarioActual.getCorreo()
                + "\nTeléfono: " + usuarioActual.getTelefono() + "\nTipo de usuario: " + tipo,
                "Usuario en sesión", JOptionPane.INFORMATION_MESSAGE);
    }//Final mostrarUsuarioActual

    // Llena las tarjetas, la tabla de próximas citas y la de servicios del inicio
    public void cargarPanel() {
        try {
            vista.lblNumMascotas.setText("" + daoMascota.totalMascotas());
            vista.lblNumPendientes.setText("" + daoCita.citasPendientes());
            vista.lblNumHoy.setText("" + daoCita.citasHoy());
            vista.lblNumUsuarios.setText("" + daoUsuario.totalUsuarios());
            vista.tblProximas.setModel(daoCita.proximas());
            vista.tblServicios.setModel(daoServicio.listarPrecios());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, "Error al cargar el panel de inicio: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//Final cargarPanel

    public void mostrarAcercaDe() {
        ImageIcon logo = new ImageIcon(getClass().getResource("/imagenes/logo_verde.png"));
        JOptionPane.showMessageDialog(vista,
                "clinvet\n"
                + "Sistema de gestión de mascotas y citas\n\n"
                + "Versión 1.0\n"
                + "Curso: Programación Cliente Servidor\n"
                + "Desarrollado por: Ian Zuniga Alfaro, Braulio Padilla Tencio y Sofia Castro Mendoza\n"
                + "Profesor: Juan Diego Pacheco Jimenez",
                "Acerca de…", JOptionPane.INFORMATION_MESSAGE, logo);
    }//Final mostrarAcercaDe

    public void cerrarSesion() {
        int respuesta = JOptionPane.showConfirmDialog(vista, "¿Desea cerrar la sesión?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        vista.dispose(); // cierra el MDI
        FormLogin login = new FormLogin();
        ControladorLogin controladorLogin = new ControladorLogin(new Usuario(), login);
        login.setVisible(true);
    }//Final cerrarSesion
}//Final ControladorMDI
