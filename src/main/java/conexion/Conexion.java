package conexion;

import java.sql.*;
import javax.swing.JOptionPane;

//Clase que crea la conexion con la base de datos MySQL
public class Conexion {

    String url = "jdbc:mysql://localhost:3306/clinvet";
    String user = "root";
    String password = "";

    public Conexion() {
    }//Final constructor

    public Connection Conectar() {
        Connection con = null;
        try {
            con = DriverManager.getConnection(url, user, password);
            return con;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo conectar con la base de datos: "
                    + ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
            return null;
        }//Final catch
    }//Final Conectar
}//Final Conexion
