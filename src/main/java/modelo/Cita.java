package modelo;


public class Cita {
//Atributos
    private int idCita;
    private int idMascota;
    private String nombreMascota; // solo para mostrar en la tabla (viene del JOIN con mascotas)
    private String fecha;         // formato aaaa-mm-dd
    private String hora;          // formato hh:mm
    private String motivo;
    private String veterinario;
    private String estado;
//Constructor vacio
    public Cita() {
    }

    public Cita(int idMascota, String fecha, String hora, String motivo,
            String veterinario, String estado) {
        this.idMascota = idMascota;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.veterinario = veterinario;
        this.estado = estado;
    }

    //getters and setters
    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        this.nombreMascota = nombreMascota;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(String veterinario) {
        this.veterinario = veterinario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Valida los datos; devuelve el mensaje de error o "" si todo esta bien
    public String validar() {
        if (idMascota <= 0) {
            return "Debe seleccionar una mascota (primero registre una en el mantenimiento de Mascotas).";
        }
        if (vacio(fecha) || vacio(hora) || vacio(motivo) || vacio(veterinario) || vacio(estado)) {
            return "Todos los campos son obligatorios.";
        }
        if (!fechaValida(fecha.trim())) {
            return "La fecha no es válida. Use el formato aaaa-mm-dd (ejemplo: 2026-12-15).";
        }
        if (!horaValida(hora.trim())) {
            return "La hora no es válida. Use el formato hh:mm en 24 horas (ejemplo: 14:30).";
        }
        if (motivo.trim().length() > 150) {
            return "El motivo no puede tener más de 150 caracteres.";
        }
        if (veterinario.trim().length() > 100) {
            return "El nombre del veterinario no puede tener más de 100 caracteres.";
        }
        return "";
    }//Final validar

    // Revisa que la fecha tenga el formato aaaa-mm-dd. Se revisa letra por letra con charAt
    // (charAt(i) devuelve la letra que está en la posición i; se cuenta desde 0)
    //   2 0 2 6 - 1 2 - 1 5
    //   0 1 2 3 4 5 6 7 8 9
    private boolean fechaValida(String texto) {
        if (texto.length() != 10) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            if (i == 4 || i == 7) {
                if (letra != '-') { // en la posición 4 y 7 van los guiones
                    return false;
                }
            } else if (letra < '0' || letra > '9') { // en las demás posiciones van números
                return false;
            }
        }
        // El mes (posiciones 5 y 6) va de 01 a 12
        if (texto.charAt(5) > '1') {
            return false;
        }
        if (texto.charAt(5) == '1' && texto.charAt(6) > '2') {
            return false;
        }
        if (texto.charAt(5) == '0' && texto.charAt(6) == '0') {
            return false;
        }
        // El día (posiciones 8 y 9) va de 01 a 31
        if (texto.charAt(8) > '3') {
            return false;
        }
        if (texto.charAt(8) == '3' && texto.charAt(9) > '1') {
            return false;
        }
        if (texto.charAt(8) == '0' && texto.charAt(9) == '0') {
            return false;
        }
        return true;
    }//Final fechaValida

    // Revisa que la hora tenga el formato hh:mm (24 horas)
    //   1 4 : 3 0
    //   0 1 2 3 4
    private boolean horaValida(String texto) {
        if (texto.length() != 5) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            if (i == 2) {
                if (letra != ':') { // en la posición 2 van los dos puntos
                    return false;
                }
            } else if (letra < '0' || letra > '9') {
                return false;
            }
        }
        // La hora va de 00 a 23
        if (texto.charAt(0) > '2') {
            return false;
        }
        if (texto.charAt(0) == '2' && texto.charAt(1) > '3') {
            return false;
        }
        // Los minutos van de 00 a 59
        if (texto.charAt(3) > '5') {
            return false;
        }
        return true;
    }//Final horaValida

    private boolean vacio(String texto) {//Revisa si un campo está vacío
        return texto == null || texto.trim().isEmpty();
    }
}//Final Cita
