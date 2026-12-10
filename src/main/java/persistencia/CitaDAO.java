package persistencia;

import conexion.Conexion;
import modelo.Cita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

//gestiona las operaciones de la tabla citas en la base de datos
public class CitaDAO {

    private Conexion conectar = new Conexion();

    // Pide la conexión a la clase Conexion; si no hay conexión avisa con un error
    private Connection abrirConexion() throws SQLException {
        Connection con = conectar.Conectar();
        if (con == null) {
            throw new SQLException("Sin conexión con la base de datos.");
        }
        return con;
    }//Final abrirConexion

    // Registra una cita nueva INSERT
    public void agregar(Cita modelo) throws SQLException {
        String sql = "INSERT INTO citas (id_mascota, fecha, hora, motivo, veterinario, estado) "
                + "VALUES (?,?,?,?,?,?)";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, modelo.getIdMascota()); // la llave foránea
        pstmt.setString(2, modelo.getFecha().trim());
        pstmt.setString(3, modelo.getHora().trim());
        pstmt.setString(4, modelo.getMotivo().trim());
        pstmt.setString(5, modelo.getVeterinario().trim());
        pstmt.setString(6, modelo.getEstado().trim());
        pstmt.executeUpdate();
        con.close();
    }//Final agregar

    // Consulta las citas SELECT con INNER JOIN a mascotas (para mostrar el nombre y no solo el id)
    // estado "" = todas las citas
    public DefaultTableModel listar(String estado) throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("MASCOTA");
        tabla.addColumn("FECHA");
        tabla.addColumn("HORA");
        tabla.addColumn("MOTIVO");
        tabla.addColumn("VETERINARIO");
        tabla.addColumn("ESTADO");
        Connection con = abrirConexion();
        PreparedStatement pstmt;
        if (estado.isEmpty()) {
            // sin filtro: todas las citas
            String sql = "SELECT c.*, m.nombre AS nombre_mascota FROM citas c "
                    + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                    + "ORDER BY c.fecha, c.hora";
            pstmt = con.prepareStatement(sql);
        } else {
            // con filtro: solo las citas de ese estado
            String sql = "SELECT c.*, m.nombre AS nombre_mascota FROM citas c "
                    + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                    + "WHERE c.estado=? "
                    + "ORDER BY c.fecha, c.hora";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, estado);
        }
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getInt("id_cita"), tbl.getString("nombre_mascota"),
                tbl.getString("fecha"), tbl.getString("hora"), tbl.getString("motivo"),
                tbl.getString("veterinario"), tbl.getString("estado")});
        }//Final while
        con.close();
        return tabla;
    }//Final listar

    // Busca las citas de la mascota con ese nombre (nombre exacto)
    public DefaultTableModel buscar(String nombreMascota) throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("MASCOTA");
        tabla.addColumn("FECHA");
        tabla.addColumn("HORA");
        tabla.addColumn("MOTIVO");
        tabla.addColumn("VETERINARIO");
        tabla.addColumn("ESTADO");
        String sql = "SELECT c.*, m.nombre AS nombre_mascota FROM citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "WHERE m.nombre=? "
                + "ORDER BY c.fecha, c.hora";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, nombreMascota.trim());
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getInt("id_cita"), tbl.getString("nombre_mascota"),
                tbl.getString("fecha"), tbl.getString("hora"), tbl.getString("motivo"),
                tbl.getString("veterinario"), tbl.getString("estado")});
        }//Final while
        con.close();
        return tabla;
    }//Final buscar

    // Citas pendientes desde hoy en adelante para el inicio del MDI
    public DefaultTableModel proximas() throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("FECHA");
        tabla.addColumn("HORA");
        tabla.addColumn("MASCOTA");
        tabla.addColumn("MOTIVO");
        tabla.addColumn("VETERINARIO");
        String sql = "SELECT c.*, m.nombre AS nombre_mascota FROM citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "WHERE c.estado='Pendiente' AND c.fecha >= CURDATE() "
                + "ORDER BY c.fecha, c.hora";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getString("fecha"), tbl.getString("hora"),
                tbl.getString("nombre_mascota"), tbl.getString("motivo"), tbl.getString("veterinario")});
        }//Final while
        con.close();
        return tabla;
    }//Final proximas

    // Actualiza los datos de la cita seleccionada UPDATE
    public void modificar(Cita modelo) throws SQLException {
        String sql = "UPDATE citas SET id_mascota=?, fecha=?, hora=?, motivo=?, veterinario=?, "
                + "estado=? WHERE id_cita=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, modelo.getIdMascota());
        pstmt.setString(2, modelo.getFecha().trim());
        pstmt.setString(3, modelo.getHora().trim());
        pstmt.setString(4, modelo.getMotivo().trim());
        pstmt.setString(5, modelo.getVeterinario().trim());
        pstmt.setString(6, modelo.getEstado().trim());
        pstmt.setInt(7, modelo.getIdCita());
        pstmt.executeUpdate();
        con.close();
    }//Final modificar

    // Cambia solo el estado de la cita (se usa para cancelar) UPDATE
    public void cambiarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE citas SET estado=? WHERE id_cita=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, estado);
        pstmt.setInt(2, id);
        pstmt.executeUpdate();
        con.close();
    }//Final cambiarEstado

    // Elimina la cita seleccionada DELETE
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM citas WHERE id_cita=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
        con.close();
    }//Final eliminar

    // Citas pendientes para la tarjeta del inicio del MDI
    public int citasPendientes() throws SQLException {
        return contar("SELECT COUNT(*) FROM citas WHERE estado='Pendiente'");
    }//Final citasPendientes

    // Citas pendientes de hoy para la tarjeta del inicio del MDI
    public int citasHoy() throws SQLException {
        return contar("SELECT COUNT(*) FROM citas WHERE fecha=CURDATE() AND estado='Pendiente'");
    }//Final citasHoy

    // Ejecuta un SELECT COUNT(*) y devuelve el número
    private int contar(String sql) throws SQLException {
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int total = tbl.getInt(1);
        con.close();
        return total;
    }//Final contar
}//Final CitaDAO
