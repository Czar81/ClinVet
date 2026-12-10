package controlador;

import modelo.Usuario;
import vista.FormLogin;

// Clase principal: el sistema inicia con el formulario de Login (Vista + Modelo + Controlador)
public class Principal {

    public static void main(String[] args) {
        Usuario modelo = new Usuario();
        FormLogin vista = new FormLogin();
        ControladorLogin controlador = new ControladorLogin(modelo, vista);
        vista.setVisible(true);
    }
}
