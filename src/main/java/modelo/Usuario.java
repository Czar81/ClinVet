package modelo;

public class Usuario {
//Atributos
    private int idUsuario;
    private String nombre;
    private String telefono;
    private String correo;
    private String contrasena;
    private String fechaRegistro;
//Constructor vacio
    public Usuario() {
    }

    public Usuario(String nombre, String telefono, String correo, String contrasena) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.contrasena = contrasena;
    }

    // Indica si este usuario es el administrador (el que crea el script SQL)
    // Solo el administrador puede eliminar usuarios
    public boolean esAdmin() {
        if (correo == null) {
            return false;
        }
        return correo.equals("admin@clinvet.com");
    }//Final esAdmin

    //getters and setters
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    // Valida los datos del registro; devuelve el mensaje de error o "" si todo esta bien
    public String validar() {
        if (vacio(nombre) || vacio(telefono) || vacio(correo) || vacio(contrasena)) {
            return "Todos los campos son obligatorios.";
        }
        if (nombre.trim().length() < 3 || nombre.trim().length() > 100) {
            return "El nombre completo debe tener entre 3 y 100 caracteres.";
        }
        if (telefono.trim().length() < 8 || telefono.trim().length() > 20 || !soloNumeros(telefono.trim())) {
            return "El teléfono debe tener entre 8 y 20 números (sin letras ni espacios).";
        }
        if (correo.trim().length() > 100) {
            return "El correo no puede tener más de 100 caracteres.";
        }
        if (!correo.contains("@") || !correo.contains(".") || correo.trim().contains(" ")) {
            return "El correo no tiene un formato válido (ejemplo: nombre@dominio.com).";
        }
        if (contrasena.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        return "";
    }//Final validar

    private boolean vacio(String texto) {//Revisa si un campo está vacío
        return texto == null || texto.trim().isEmpty();
    }

    // Revisa que el texto tenga solo números, letra por letra
    private boolean soloNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            if (letra < '0' || letra > '9') {
                return false;
            }
        }
        return true;
    }//Final soloNumeros
}//Final Usuario
