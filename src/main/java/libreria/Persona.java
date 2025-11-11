package libreria;

public class Persona {
    //Atributos
    private String Apellidos;
    private String Nombres;
    private String Tipo_Doc_Identidad;
    private int Num_Doc_Identidad;
    private String Departamento;
    private String Provincia;
    private String Distrito;
    private String Direccion;
    private String Telefono; // <-- NUEVO CAMPO

    // Constructor vacío
    public Persona() {
    }

    // Constructor con parámetros
    public Persona(String Apellidos,
                   String Nombres,
                   String Tipo_Doc_Identidad,
                   int Num_Doc_Identidad,
                   String Departamento,
                   String Provincia,
                   String Distrito,
                   String Direccion,
                   String Telefono) { // <-- NUEVO PARÁMETRO
        this.Apellidos = Apellidos;
        this.Nombres = Nombres;
        this.Tipo_Doc_Identidad = Tipo_Doc_Identidad;
        this.Num_Doc_Identidad = Num_Doc_Identidad;
        this.Departamento = Departamento;
        this.Provincia = Provincia;
        this.Distrito = Distrito;
        this.Direccion = Direccion;
        this.Telefono = Telefono; // <-- NUEVA ASIGNACIÓN
    }

    // --- Getters y Setters ---
    public String getApellidos() { return Apellidos; }
    public void setApellidos(String Apellidos) { this.Apellidos = Apellidos; }
    public String getNombres() { return Nombres; }
    public void setNombres(String Nombres) { this.Nombres = Nombres; }
    public String getTipo_Doc_Identidad() { return Tipo_Doc_Identidad; }
    public void setTipo_Doc_Identidad(String Tipo_Doc_Identidad) { this.Tipo_Doc_Identidad = Tipo_Doc_Identidad; }
    public int getNum_Doc_Identidad() { return Num_Doc_Identidad; }
    public void setNum_Doc_Identidad(int Num_Doc_Identidad) { this.Num_Doc_Identidad = Num_Doc_Identidad; }
    public String getDepartamento() { return Departamento; }
    public void setDepartamento(String Departamento) { this.Departamento = Departamento; }
    public String getProvincia() { return Provincia; }
    public void setProvincia(String Provincia) { this.Provincia = Provincia; }
    public String getDistrito() { return Distrito; }
    public void setDistrito(String Distrito) { this.Distrito = Distrito; }
    public String getDireccion() { return Direccion; }
    public void setDireccion(String Direccion) { this.Direccion = Direccion; }
    
    // --- NUEVOS GETTERS/SETTERS ---
    public String getTelefono() { return Telefono; }
    public void setTelefono(String Telefono) { this.Telefono = Telefono; }
}