package modelo;

public class Mascota {
//Atributos
    private int idMascota;
    private String nombre;
    private String especie;
    private String raza;
    private String edad;
    private String nombreDueno;
    private String telefonoDueno;
//Constructor vacio
    public Mascota() {
    }

    public Mascota(String nombre, String especie, String raza, String edad,
            String nombreDueno, String telefonoDueno) {
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.edad = edad;
        this.nombreDueno = nombreDueno;
        this.telefonoDueno = telefonoDueno;
    }

    //getters and setters
    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public String getEdad() {
        return edad;
    }

    public void setEdad(String edad) {
        this.edad = edad;
    }

    public String getNombreDueno() {
        return nombreDueno;
    }

    public void setNombreDueno(String nombreDueno) {
        this.nombreDueno = nombreDueno;
    }

    public String getTelefonoDueno() {
        return telefonoDueno;
    }

    public void setTelefonoDueno(String telefonoDueno) {
        this.telefonoDueno = telefonoDueno;
    }

    // Valida los datos; devuelve el mensaje de error o "" si todo esta bien
    public String validar() {
        if (vacio(nombre) || vacio(especie) || vacio(raza) || vacio(edad)
                || vacio(nombreDueno) || vacio(telefonoDueno)) {
            return "Todos los campos son obligatorios.";
        }
        if (nombre.trim().length() > 50) {
            return "El nombre de la mascota no puede tener más de 50 caracteres.";
        }
        if (raza.trim().length() > 50) {
            return "La raza no puede tener más de 50 caracteres.";
        }
        if (edad.trim().length() > 2 || !soloNumeros(edad.trim())) {
            return "La edad debe ser un número entero entre 0 y 99 (años).";
        }
        if (nombreDueno.trim().length() > 100) {
            return "El nombre del dueño no puede tener más de 100 caracteres.";
        }
        if (telefonoDueno.trim().length() < 8 || telefonoDueno.trim().length() > 20
                || !soloNumeros(telefonoDueno.trim())) {
            return "El teléfono del dueño debe tener entre 8 y 20 números (sin letras ni espacios).";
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
}//Final Mascota
