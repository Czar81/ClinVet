package persistencia;

import conexion.Conexion;
import modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

//gestiona las operaciones de la tabla usuarios en la base de datos
public class UsuarioDAO {

    private Conexion conectar = new Conexion();

    // Pide la conexión a la clase Conexion; si no hay conexión avisa con un error
    private Connection abrirConexion() throws SQLException {
        Connection con = conectar.Conectar();
        if (con == null) {
            throw new SQLException("Sin conexión con la base de datos.");
        }
        return con;
    }//Final abrirConexion

    // LOGIN: busca el usuario con ese correo y contraseña. Devuelve null si no existe
    public Usuario login(String correo, String contrasena) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE correo=? AND contrasena=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, correo.trim());
        pstmt.setString(2, contrasena);
        ResultSet tbl = pstmt.executeQuery();
        Usuario encontrado = null; // si no hay filas se queda en null
        if (tbl.next()) {
            encontrado = new Usuario();
            encontrado.setIdUsuario(tbl.getInt("id_usuario"));
            encontrado.setNombre(tbl.getString("nombre"));
            encontrado.setTelefono(tbl.getString("telefono"));
            encontrado.setCorreo(tbl.getString("correo"));
            encontrado.setFechaRegistro(tbl.getString("fecha_registro"));
        }
        con.close();
        return encontrado;
    }//Final login

    // REGISTRO: revisa si el correo ya existe (correo duplicado)
    public boolean correoExiste(String correo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE correo=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, correo.trim());
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int cantidad = tbl.getInt(1); // cuántos usuarios tienen ese correo
        con.close();
        return cantidad > 0;
    }//Final correoExiste

    // REGISTRO: INSERT del usuario nuevo
    public void agregar(Usuario modelo) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, telefono, correo, contrasena) VALUES (?,?,?,?)";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, modelo.getNombre().trim());
        pstmt.setString(2, modelo.getTelefono().trim());
        pstmt.setString(3, modelo.getCorreo().trim());
        pstmt.setString(4, modelo.getContrasena());
        pstmt.executeUpdate();
        con.close();
    }//Final agregar

    // RECUPERACION: confirma que el correo y el teléfono pertenecen al mismo usuario
    public boolean datosCoinciden(String correo, String telefono) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE correo=? AND telefono=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, correo.trim());
        pstmt.setString(2, telefono.trim());
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int cantidad = tbl.getInt(1);
        con.close();
        return cantidad > 0;
    }//Final datosCoinciden

    // RECUPERACION: UPDATE de la contraseña
    public void cambiarContrasena(String correo, String nueva) throws SQLException {
        String sql = "UPDATE usuarios SET contrasena=? WHERE correo=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, nueva);
        pstmt.setString(2, correo.trim());
        pstmt.executeUpdate();
        con.close();
    }//Final cambiarContrasena

    // MODULO DE USUARIOS: SELECT de todos los usuarios, listos para el JTable
    public DefaultTableModel listar() throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("NOMBRE COMPLETO");
        tabla.addColumn("TELEFONO");
        tabla.addColumn("CORREO");
        tabla.addColumn("FECHA DE REGISTRO");
        String sql = "SELECT * FROM usuarios ORDER BY id_usuario";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) { // una vuelta por cada fila de la tabla usuarios
            tabla.addRow(new Object[]{tbl.getInt("id_usuario"), tbl.getString("nombre"),
                tbl.getString("telefono"), tbl.getString("correo"), tbl.getString("fecha_registro")});
        }//Final while
        con.close();
        return tabla;
    }//Final listar

    // Elimina el usuario seleccionado DELETE
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id_usuario=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
        con.close();
    }//Final eliminar

    // Total de usuarios para la tarjeta del inicio del MDI
    public int totalUsuarios() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int total = tbl.getInt(1);
        con.close();
        return total;
    }//Final totalUsuarios
}//Final UsuarioDAO
