package modelo;

public class Servicio {
//Atributos
    private int idServicio;
    private String nombre;
    private double precio;
//Constructor vacio
    public Servicio() {
    }

    public Servicio(String nombre, double precio) {
        this.nombre = nombre;
        this.precio = precio;
    }

    // Valida lo que se escribió en el formulario; devuelve el mensaje de error o "" si todo esta bien
    // El precio llega como texto porque viene de un JTextField
    public String validar(String nombreTexto, String precioTexto) {
        if (nombreTexto.trim().isEmpty() || precioTexto.trim().isEmpty()) {
            return "Todos los campos son obligatorios.";
        }
        if (nombreTexto.trim().length() > 60) {
            return "El nombre del servicio no puede tener más de 60 caracteres.";
        }
        try {
            double numero = Double.parseDouble(precioTexto.trim());
            if (numero <= 0) {
                return "El precio debe ser mayor que cero.";
            }
        } catch (NumberFormatException e) { // si escribieron letras
            return "El precio debe ser un número (ejemplo: 12000 o 12000.50).";
        }
        return "";
    }//Final validar

    //getters and setters
    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }
}//Final Servicio
