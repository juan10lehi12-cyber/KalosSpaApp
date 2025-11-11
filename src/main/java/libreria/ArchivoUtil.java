package libreria;

import libreria.Cliente;
import java.io.*;
import java.io.BufferedWriter; // <--- REEMPLAZA ESTAS
import java.io.File;
import java.io.FileWriter;     // <--- REEMPLAZA ESTAS
import java.io.IOException;    // <--- REEMPLAZA ESTAS
import java.io.PrintWriter;    // (Aunque ya no la uses para escribir, déjala por si acaso)
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ArchivoUtil {

    public static List<Cliente> leerClientes(String ruta) {
        List<Cliente> clientes = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(ruta))) {
            while (scanner.hasNextLine()) {
                String linea = scanner.nextLine();
                if (!linea.trim().isEmpty()) {
                    String[] campos = linea.split("\\|");

                    // --- NUEVA VALIDACIÓN: Ahora esperamos 7 campos ---
                    // 0:Cod | 1:Nombres | 2:Apellidos | 3:TipoDoc | 4:NumDoc | 5:Telefono | 6:Direccion
                    if (campos.length >= 7) { 
                        Cliente cliente = new Cliente(
                            campos[2], // Apellidos
                            campos[1], // Nombres
                            campos[3], // Tipo de doc
                            Integer.parseInt(campos[4]), // Número de doc
                            "",        // Depto (asumido)
                            "",        // Prov (asumido)
                            "",        // Dist (asumido)
                            campos[6], // Direccion
                            campos[5], // Telefono
                            campos[0], // CodCliente
                            "Activo"   // Estado (asumido)
                        );
                        clientes.add(cliente);
                    } else if (campos.length == 6) { 
                         // --- SOPORTE PARA LÍNEAS ANTIGUAS (sin direccion pero con teléfono) ---
                         Cliente cliente = new Cliente(
                            campos[2], // Apellidos
                            campos[1], // Nombres
                            campos[3], // Tipo de doc
                            Integer.parseInt(campos[4]), // Número de doc
                            "", "", "", // Depto, Prov, Dist
                            "", // Direccion vacía
                            campos[5], // Telefono
                            campos[0], // CodCliente
                            "Activo"
                        );
                        clientes.add(cliente);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Archivo no encontrado: " + ruta);
        } catch (NumberFormatException e) {
            System.err.println("Error de formato en una línea del archivo de clientes: " + e.getMessage());
        }
        return clientes;
    }

    public static void reescribirArchivoCompleto(String ruta, List<String> lineas) {
        // new FileWriter(ruta, false) <-- el 'false' le indica que SOBRESCRIBA
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta, false))) {
            for (String linea : lineas) {
                writer.write(linea);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error reescribiendo el archivo: " + e.getMessage());
        }
    }
 
    public static Cliente buscarClientePorCodigo(List<Cliente> lista, String codigo) {
        for (Cliente cliente : lista) {
            if (cliente.getCodCliente().equalsIgnoreCase(codigo)) {
                return cliente; // Devuelve el objeto completo
            }
        }
        return null; // No encontrado
    }
  
  public static void escribirLinea(String ruta, String linea) {
    // Usamos BufferedWriter para que newLine() funcione correctamente
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta, true))) {
        writer.write(linea); // Escribe los datos (ej: E003|aaaaa|...)
        writer.newLine();    // <-- ESTA LÍNEA AÑADE EL SALTO
    } catch (IOException e) {
        System.err.println("Error escribiendo en el archivo: " + e.getMessage());
    }
}

    // --- MEJORA: Bug corregido, este método ahora está implementado ---
    public static String[] buscarPorCodigo(List<String[]> lista, String codigo) {
        // Asume que el código está siempre en la primera columna (índice 0)
        for (String[] array : lista) {
            if (array.length > 0 && array[0].equalsIgnoreCase(codigo)) {
                return array; // Devuelve el array de strings encontrado
            }
        }
        return null; // No encontrado
    }

    public static List<String[]> leerArchivo(String ruta) {
        List<String[]> datos = new ArrayList<>();
        File archivo = new File(ruta);

        if (!archivo.exists()) {
            System.err.println("ERROR: El archivo no fue encontrado en la ruta: " + ruta);
            return datos; // Devuelve la lista vacía
        }

        try (Scanner scanner = new Scanner(archivo)) {
            while (scanner.hasNextLine()) {
                String linea = scanner.nextLine();
                if (!linea.trim().isEmpty()) {
                    String[] campos = linea.split("\\|");
                    datos.add(campos);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Archivo no encontrado (dentro del try-catch): " + ruta);
        }
        return datos;
    }
public static void eliminarLineaPorCodigo(String ruta, String codigoAEliminar, int indiceColumna) {
        List<String[]> lineas = leerArchivo(ruta);
        List<String> lineasAGuardar = new ArrayList<>();

        for (String[] campos : lineas) {
            if (campos.length > indiceColumna && !campos[indiceColumna].equals(codigoAEliminar)) {
                // Si esta NO es la línea que queremos borrar, la guardamos
                lineasAGuardar.add(String.join("|", campos));
            }
        }

       
        escribirArchivoCompleto(ruta, lineasAGuardar);
    }

    
    public static void escribirArchivoCompleto(String ruta, List<String> lineas) {
        try (java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.FileWriter(ruta, false))) { // false = Sobrescribir
            for (String linea : lineas) {
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al escribir archivo completo: " + e.getMessage());
            e.printStackTrace();
        }
    }

}