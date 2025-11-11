package libreria;

import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;

public class Cliente extends Persona { 
    // Atributos propios de la Subclase
    private String CodCliente;
    private String Estado_Cliente;

    // Constructor vacío
    public Cliente() {
        super();
    }

    // Constructor con parámetros
    public Cliente(String Cli_Apellidos,
                   String Cli_Nombres,
                   String Cli_Tipo_Doc_Identidad,
                   int Cli_Num_Doc_Identidad,
                   String Cli_Departamento,
                   String Cli_Provincia,
                   String Cli_Distrito,
                   String Cli_Direccion,
                   String Cli_Telefono, // <-- 9no parámetro
                   String Cli_CodCliente, // <-- 10mo parámetro
                   String Cli_Estado_Cliente) { // <-- 11vo parámetro

        // --- Pasa los 9 atributos correctos a Persona ---
        super(Cli_Apellidos, Cli_Nombres, Cli_Tipo_Doc_Identidad, Cli_Num_Doc_Identidad,
              Cli_Departamento, Cli_Provincia, Cli_Distrito, Cli_Direccion,
              Cli_Telefono); // <-- super() ahora tiene 9 parámetros

        // --- Asigna los 2 atributos propios de Cliente ---
        this.CodCliente = Cli_CodCliente;
        this.Estado_Cliente = Cli_Estado_Cliente;
    }

    // Getters y Setters para los atributos de Cliente
    public String getCodCliente() { return CodCliente; }
    public void setCodCliente(String CodCliente) { this.CodCliente = CodCliente; }
    public String getEstado_Cliente() { return Estado_Cliente; }
    public void setEstado_Cliente(String Estado_Cliente) { this.Estado_Cliente = Estado_Cliente; }
}