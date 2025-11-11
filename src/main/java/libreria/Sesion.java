package libreria;

/**
 * Clase estática para manejar la sesión del usuario en todo el sistema.
 */
public class Sesion {
    
    // Almacena el nombre de usuario (ej: "jvargas")
    private static String usuario; 
    
    // Almacena el rol (ej: "ADMIN" o "USER")
    private static String rol;
    
    // Almacena el nombre completo (ej: "Juan Vargas") para mensajes de bienvenida
    private static String nombreCompleto;

    /**
     * Inicia una nueva sesión.
     * @param usuario El username (ej: "jvargas")
     * @param rol El rol (ej: "ADMIN")
     * @param nombreCompleto El nombre para mostrar (ej: "Juan Vargas")
     */
    public static void iniciarSesion(String usuario, String rol, String nombreCompleto) {
        Sesion.usuario = usuario;
        Sesion.rol = rol;
        Sesion.nombreCompleto = nombreCompleto;
    }
    
    /**
     * Cierra la sesión actual, limpiando todos los datos.
     */
    public static void cerrarSesion() {
        Sesion.usuario = null;
        Sesion.rol = null;
        Sesion.nombreCompleto = null;
    }
    
    /**
     * Obtiene el username (ej: "jvargas") del usuario en sesión.
     * @return El username, o null si no hay sesión.
     */
    public static String getUsuario() {
        return usuario;
    }
    
    /**
     * Obtiene el ROL (ej: "ADMIN") del usuario en sesión.
     * @return El rol, o null si no hay sesión.
     */
    public static String getRol() {
        return rol;
    }

    /**
     * Obtiene el Nombre Completo (ej: "Juan Vargas") del usuario en sesión.
     * @return El nombre completo, o null si no hay sesión.
     */
    public static String getNombreCompleto() {
        return nombreCompleto;
    }
    
    /**
     * Verifica si hay una sesión activa.
     * @return true si hay un usuario logueado.
     */
    public static boolean estaLogueado() {
        return usuario != null && rol != null;
    }
}