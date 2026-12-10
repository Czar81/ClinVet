package persistencia;

import conexion.Conexion;
import modelo.Mascota;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;

//gestiona las operaciones de la tabla mascotas en la base de datos
public class MascotaDAO {

    private Conexion conectar = new Conexion();

    // Pide la conexión a la clase Conexion; si no hay conexión avisa con un error
    private Connection abrirConexion() throws SQLException {
        Connection con = conectar.Conectar();
        if (con == null) {
            throw new SQLException("Sin conexión con la base de datos.");
        }
        return con;
    }//Final abrirConexion

    // Registra una mascota nueva INSERT
    public void agregar(Mascota modelo) throws SQLException {
        String sql = "INSERT INTO mascotas (nombre, especie, raza, edad, nombre_dueno, telefono_dueno) "
                + "VALUES (?,?,?,?,?,?)";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, modelo.getNombre().trim());
        pstmt.setString(2, modelo.getEspecie().trim());
        pstmt.setString(3, modelo.getRaza().trim());
        pstmt.setInt(4, Integer.parseInt(modelo.getEdad().trim()));
        pstmt.setString(5, modelo.getNombreDueno().trim());
        pstmt.setString(6, modelo.getTelefonoDueno().trim());
        pstmt.executeUpdate();
        con.close();
    }//Final agregar

    // Consulta todas las mascotas SELECT y las deja listas para el JTable
    public DefaultTableModel listar() throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("NOMBRE");
        tabla.addColumn("ESPECIE");
        tabla.addColumn("RAZA");
        tabla.addColumn("EDAD");
        tabla.addColumn("DUEÑO");
        tabla.addColumn("TELEFONO");
        String sql = "SELECT * FROM mascotas ORDER BY id_mascota";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) { // una vuelta por cada mascota
            tabla.addRow(new Object[]{tbl.getInt("id_mascota"), tbl.getString("nombre"),
                tbl.getString("especie"), tbl.getString("raza"), tbl.getString("edad"),
                tbl.getString("nombre_dueno"), tbl.getString("telefono_dueno")});
        }//Final while
        con.close();
        return tabla;
    }//Final listar

    // Busca las mascotas que tengan ese nombre o cuyo dueño tenga ese nombre (nombre exacto)
    public DefaultTableModel buscar(String texto) throws SQLException {
        DefaultTableModel tabla = new DefaultTableModel();
        tabla.addColumn("ID");
        tabla.addColumn("NOMBRE");
        tabla.addColumn("ESPECIE");
        tabla.addColumn("RAZA");
        tabla.addColumn("EDAD");
        tabla.addColumn("DUEÑO");
        tabla.addColumn("TELEFONO");
        String sql = "SELECT * FROM mascotas WHERE nombre=? OR nombre_dueno=? ORDER BY id_mascota";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, texto.trim());
        pstmt.setString(2, texto.trim());
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            tabla.addRow(new Object[]{tbl.getInt("id_mascota"), tbl.getString("nombre"),
                tbl.getString("especie"), tbl.getString("raza"), tbl.getString("edad"),
                tbl.getString("nombre_dueno"), tbl.getString("telefono_dueno")});
        }//Final while
        con.close();
        return tabla;
    }//Final buscar

    // Llena el combo de las citas con el nombre de cada mascota
    public void llenarCombo(JComboBox<String> combo) throws SQLException {
        combo.removeAllItems(); // se vacía antes de llenarlo otra vez
        String sql = "SELECT nombre FROM mascotas ORDER BY nombre";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        while (tbl.next()) {
            combo.addItem(tbl.getString("nombre"));
        }//Final while
        con.close();
    }//Final llenarCombo

    // Traduce el nombre que se eligió en el combo a su id_mascota (la llave foránea de la cita)
    public int obtenerId(String nombre) throws SQLException {
        String sql = "SELECT id_mascota FROM mascotas WHERE nombre=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, nombre);
        ResultSet tbl = pstmt.executeQuery();
        int id = 0; // si no la encuentra se queda en 0
        if (tbl.next()) {
            id = tbl.getInt("id_mascota");
        }
        con.close();
        return id;
    }//Final obtenerId

    // Actualiza los datos de la mascota seleccionada UPDATE
    public void modificar(Mascota modelo) throws SQLException {
        String sql = "UPDATE mascotas SET nombre=?, especie=?, raza=?, edad=?, nombre_dueno=?, "
                + "telefono_dueno=? WHERE id_mascota=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setString(1, modelo.getNombre().trim());
        pstmt.setString(2, modelo.getEspecie().trim());
        pstmt.setString(3, modelo.getRaza().trim());
        pstmt.setInt(4, Integer.parseInt(modelo.getEdad().trim()));
        pstmt.setString(5, modelo.getNombreDueno().trim());
        pstmt.setString(6, modelo.getTelefonoDueno().trim());
        pstmt.setInt(7, modelo.getIdMascota());
        pstmt.executeUpdate();
        con.close();
    }//Final modificar

    // Revisa si la mascota tiene citas. La llave foránea no deja borrar una mascota con citas
    public boolean tieneCitas(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM citas WHERE id_mascota=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, id);
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int cantidad = tbl.getInt(1);
        con.close();
        return cantidad > 0;
    }//Final tieneCitas

    // Elimina la mascota seleccionada DELETE
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE id_mascota=?";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
        con.close();
    }//Final eliminar

    // Total de mascotas para la tarjeta del inicio del MDI
    public int totalMascotas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM mascotas";
        Connection con = abrirConexion();
        PreparedStatement pstmt = con.prepareStatement(sql);
        ResultSet tbl = pstmt.executeQuery();
        tbl.next();
        int total = tbl.getInt(1);
        con.close();
        return total;
    }//Final totalMascotas
}//Final MascotaDAO
