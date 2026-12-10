# clinvet

Proyecto programado - Programación Cliente Servidor.
Sistema de gestión de mascotas y citas para una clínica veterinaria (Java + NetBeans + MySQL).

## Integrantes

- Ian Zuniga Alfaro
- Braulio Padilla Tencio
- Sofia Castro Mendoza

Profesor: Juan Diego Pacheco Jimenez

## Cómo ejecutarlo

1. Abrir MySQL Workbench y ejecutar `SQLScripts/clinvet.sql` (crea la base de datos `clinvet`, las tablas y datos de ejemplo).
2. Revisar en `conexion/Conexion.java` el usuario y la contraseña de MySQL (por defecto `root` y sin contraseña).
3. Abrir la carpeta del proyecto en NetBeans (File > Open Project). La primera vez Maven descarga el driver de MySQL y AbsoluteLayout, por eso se necesita internet.
4. Ejecutar `controlador/Principal.java` (clic derecho > Run File). Se abre el Login.

## Usuario de prueba

| Correo | Contraseña |
|---|---|
| `admin@clinvet.com` | `Admin123` |

## Estructura (MVC + DAO)

| Paquete | Contenido |
|---|---|
| `conexion` | `Conexion`: conexión JDBC con MySQL |
| `modelo` | `Usuario`, `Mascota`, `Cita` y `Servicio` (con su `validar()`) |
| `persistencia` | DAO con `INSERT`, `SELECT`, `UPDATE` y `DELETE`: `UsuarioDAO`, `MascotaDAO`, `CitaDAO`, `ServicioDAO` |
| `vista` | `FormLogin`, `FormRegistro`, `FormRecuperar`, `FormMDI` e `IFUsuarios`, `IFMascotas`, `IFCitas`, `IFServicios` |
| `controlador` | Un controlador por formulario y `Principal` (inicio del sistema) |
| `imagenes` | Logo y huella usados en las ventanas |

## Recuperación de contraseña

Se digita el correo y el teléfono registrados. Si coinciden, el sistema asigna una contraseña temporal
(`Vet` + el teléfono, por ejemplo `Vet88881234`), la guarda en MySQL y la muestra en pantalla.

## Inicio del MDI

Al entrar se ve un panel con el total de mascotas, citas pendientes, citas de hoy y usuarios, la tabla de las
próximas citas y la lista de servicios con sus precios. El botón Actualizar panel recarga los datos.

## Otras funciones

- Mantenimientos > Servicios y precios: agregar, actualizar y eliminar los precios del inicio.
- Buscar (Mascotas, Citas y Servicios): escriba el nombre exacto y presione Buscar; con el campo vacío se muestra todo.
- Usuarios: solo el administrador (`admin@clinvet.com`) puede eliminar usuarios.
- Sesión > Usuario actual muestra los datos de quien inició sesión.

## Notas de la versión final

Se dejó el código con lo visto en clase: sin `LocalDate`/`LocalTime`, sin `Math.random`, sin encriptación SHA-256,
sin expresiones regulares (`matches`), sin `try (...)` automático y sin `equalsIgnoreCase`.
Las tablas se llenan directo del `ResultSet` con `DefaultTableModel`, la fecha y la hora de las citas se validan
a mano letra por letra con `charAt`, y cada DAO cierra la conexión con `con.close()`.
