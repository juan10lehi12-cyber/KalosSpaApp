package libreria;

/**
 * Constantes globales para rutas y configuraciones.
 */
public class Constantes {
    
    public static final String BASE_PATH = "data/";

    public static final String RUTA_CLIENTES = BASE_PATH + "Registro_Clientes.txt";
    public static final String RUTA_SERVICIOS = BASE_PATH + "RegistroServicios.txt";
    public static final String RUTA_ENTREGAS = BASE_PATH + "RegistroEntregas.txt";
    public static final String RUTA_PERSONAL = BASE_PATH + "RegistroPersonal.txt";
    public static final String RUTA_USUARIOS = BASE_PATH + "RegistroUsuario.txt";
    
    // <<< CÓDIGO NUEVO >>>
    public static final String RUTA_ANULADOS = BASE_PATH + "RegistroAnulados.txt";
    // <<< FIN CÓDIGO NUEVO >>>

    public static final String FECHA_PATTERN = "dd/MM/yyyy";
    public static final String PREFIJO_SERVICIO = "SERV";
}