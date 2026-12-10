package persistencia;

import conexion.Conexion;
import modelo.Servicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

//gestiona la tabla servicios (lista de precios que se muestra en el inicio del MDI)
public class ServicioDAO {

    private Conexion conectar = new Conexion();

    // Pide la conexión a la clase Conexion; si no hay conexión avisa con un error
    private Connection abrirConexion() throws SQLException {
        Connection con = conectar.Conectar();
        if (con == null) {
            throw new SQLException("Sin conexión con la base de datos.");
        }
        return con;
    }//Final abrirConexion

    // Consulta todos los servicios SELECT y los deja listos para el JTable del mantenimiento
    public DefaultTableModel listar() throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("SERVICIO");
        tabla.addColumn("PRECIO (₡)");
        String sql = "SELECT * FROM servicios ORDER BY id_servicio";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getInt("id_servicio"), tbl.getString("nombre"),
                tbl.getString("precio")});
        }//Final while
        con.close();
        return tabla;
    }//Final listar

    // Busca el servicio con ese nombre (nombre exacto)
    public DefaultTableModel buscar(String nombre) throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("SERVICIO");
        tabla.addColumn("PRECIO (₡)");
        String sql = "SELECT * FROM servicios WHERE nombre=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, nombre.trim());
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getInt("id_servicio"), tbl.getString("nombre"),
                tbl.getString("precio")});
        }//Final while
        con.close();
        return tabla;
    }//Final buscar

    // Lista de precios que se ve en el inicio del MDI (solo nombre y precio)
    public DefaultTableModel listarPrecios() throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("SERVICIO");
        tabla.addColumn("PRECIO");
        String sql = "SELECT nombre, precio FROM servicios ORDER BY id_servicio";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getString("nombre"), "₡" + tbl.getString("precio")});
        }//Final while
        con.close();
        return tabla;
    }//Final listarPrecios

    // Revisa si ya existe un servicio con ese nombre (idExcluir = el que se está editando, 0 si es nuevo)
    public boolean nombreExiste(String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM servicios WHERE nombre = ? AND id_servicio <> ?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, nombre.trim());
        pstmt.setInt(2, idExcluir);
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int cantidad = tbl.getInt(1);
        con.close();
        return cantidad > 0;
    }//Final nombreExiste

    // Registra un servicio nuevo INSERT
    public void agregar(Servicio modelo) throws SQLException {
        String sql = "INSERT INTO servicios (nombre, precio) VALUES (?,?)";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, modelo.getNombre().trim());
        pstmt.setDouble(2, modelo.getPrecio());
        pstmt.executeUpdate();
        con.close();
    }//Final agregar

    // Actualiza el servicio seleccionado UPDATE
    public void modificar(Servicio modelo) throws SQLException {
        String sql = "UPDATE servicios SET nombre=?, precio=? WHERE id_servicio=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, modelo.getNombre().trim());
        pstmt.setDouble(2, modelo.getPrecio());
        pstmt.setInt(3, modelo.getIdServicio());
        pstmt.executeUpdate();
        con.close();
    }//Final modificar

    // Elimina el servicio seleccionado DELETE
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM servicios WHERE id_servicio=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
        con.close();
    }//Final eliminar
}//Final ServicioDAO
