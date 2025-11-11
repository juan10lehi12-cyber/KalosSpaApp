package vista;
import java.awt.BorderLayout; 
import java.awt.CardLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import libreria.ArchivoUtil;
import libreria.Cliente;
import libreria.Constantes;
import libreria.Sesion;

import com.toedter.calendar.JCalendar;
import com.toedter.calendar.JDateChooser;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

// Imports para PDF (Solo Desktop, ya no creamos PDF aquí)
import java.awt.Desktop;
import libreria.ServicioItem; // <-- Importación añadida

// Imports para Gráficos
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

   public class JAppMenu_Principal extends JFrame {

    private CardLayout cardLayout; 
    private PanelRegistroServicio panelRegistro;
    private PanelEntregaServicio panelEntrega;
    private PanelGestionClientes panelClientes;
    private PanelGestionUsuarios panelUsuarios;
    
    // --- (Variables de Modelos de Tabla) ---
    private DefaultTableModel modelTablaPendientes;
    private DefaultTableModel modelHistorialCliente;
    private DefaultTableModel modelServiciosDia;
    
    // --- Listas de estado (Caché) ---
    private List<String> listaEntregados;
    private List<String> listaAnulados;
       
    public JAppMenu_Principal() {
       initComponents(); 
        setTitle("Sistema de Gestión - kalospawysauna");
        setLocationRelativeTo(null); 
        this.getRootPane().setDefaultButton(null); 

        // --- 3. Inicialización del CardLayout y Paneles ---
        inicializarCardLayoutYPaneles();

        // --- 4. Configurar nuevas tablas y listeners ---
        configurarNuevasTablas();
        configurarListenersNuevos();
        
        // --- 5. CÓDIGO NUEVO: Dar a los paneles la referencia a este Frame ---
        panelRegistro.menuPrincipal = this;
        panelEntrega.menuPrincipal = this; // Asumiendo que panelEntrega es PanelEntregaServicio
        // --- Fin Código Nuevo ---

        if (cardLayout != null && panelPrincipalConCartas != null) {
             cardLayout.show(panelPrincipalConCartas, "inicio"); 
        } else {
             System.err.println("Error: CardLayout o Panel Principal no inicializado correctamente.");
        }

        if (panelMenu != null && btnIrAUsuarios != null && !"ADMIN".equals(Sesion.getRol())) {
           btnIrAUsuarios.setVisible(false);
        }
    }
    
    public void irAPanelEntrega(Cliente cliente, List<ServicioItem> servicios) {
        // 1. Pasa los datos al panel de entrega
        panelEntrega.setDatosParaEntrega(cliente, servicios);
        
        // 2. Cambia la vista (la "carta")
        cardLayout.show(panelPrincipalConCartas, "entrega");
    }
    
public void volverAInicio() {
        // Recarga la tabla del día actual
        cargarTablaServiciosDia(jcalServiciosDia.getDate());
        // Muestra el panel "inicio"
        cardLayout.show(panelPrincipalConCartas, "inicio");
    }

    private void inicializarCardLayoutYPaneles() {
        if (panelPrincipalConCartas != null && panelPrincipalConCartas.getLayout() instanceof CardLayout) {
             cardLayout = (CardLayout) panelPrincipalConCartas.getLayout();
        } else {
             System.err.println("Error: 'panelPrincipalConCartas' no encontrado o no tiene CardLayout configurado en el Diseñador!");
             cardLayout = new CardLayout();
             if (panelPrincipalConCartas == null) {
                 panelPrincipalConCartas = new JPanel(); 
                 add(panelPrincipalConCartas, BorderLayout.CENTER); 
             }
             panelPrincipalConCartas.setLayout(cardLayout);
        }
        
        // Crear instancias de los paneles funcionales
        panelRegistro = new PanelRegistroServicio();
        panelEntrega = new PanelEntregaServicio();
        panelClientes = new PanelGestionClientes();
        panelUsuarios = new PanelGestionUsuarios();
        
        // Añadir paneles funcionales al CardLayout
        panelPrincipalConCartas.add(panelRegistro, "registro");
        panelPrincipalConCartas.add(panelEntrega, "entrega");
        panelPrincipalConCartas.add(panelClientes, "clientes");
        panelPrincipalConCartas.add(panelUsuarios, "usuarios");
    }

    private void configurarPaginacionTablas() {
    // Configurar paginación para tablas grandes
    tblHistorialCliente.setAutoCreateRowSorter(true);
    tblServiciosDia.setAutoCreateRowSorter(true);
}
    
    private void agregarFiltrosAvanzados() {
    // Agregar filtro por rango de fechas en servicios por día
    JPanel panelFiltros = new JPanel();
    panelFiltros.add(new JLabel("Filtrar por fecha:"));
    JDateChooser fechaInicio = new JDateChooser();
    JDateChooser fechaFin = new JDateChooser();
    panelFiltros.add(fechaInicio);
    panelFiltros.add(new JLabel("a"));
    panelFiltros.add(fechaFin);
    
    // Agregar al panel principal
    }
    
    private List<Object[]> obtenerDetallesServiciosPendientes() {
       return new ArrayList<>();
    }

    private void configurarNuevasTablas() {
        // Modelo para Pestaña 1: Historial por Cliente
        String[] colsHistorial = {"Cod. Servicio", "Fecha", "Servicio", "Precio", "Estado"};
        modelHistorialCliente = new DefaultTableModel(colsHistorial, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblHistorialCliente.setModel(modelHistorialCliente);

        // Modelo para Pestaña 2: Servicios por Día
        String[] colsDia = {"Cod. Servicio", "Cliente", "Servicio", "Precio", "Estado"};
        modelServiciosDia = new DefaultTableModel(colsDia, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblServiciosDia.setModel(modelServiciosDia);
    }

    /**
     * Asigna los eventos a los nuevos botones y al calendario.
     */
    private void configurarListenersNuevos() {
        
        // --- PESTAÑA 1 (HISTORIAL CLIENTE) ---
      btnBuscarDniHistorial.addActionListener(e -> {
           cargarTablaHistorialCliente(txtBuscarDniHistorial.getText());
        });
        
        btnVerReciboCliente.addActionListener(e -> {
            int fila = tblHistorialCliente.getSelectedRow();
            if (fila != -1) {
                String codServ = (String) modelHistorialCliente.getValueAt(fila, 0);
                String estado = (String) modelHistorialCliente.getValueAt(fila, 4);
                if(estado.equals("Pagado")) {
                    // --- LLAMA AL NUEVO MÉTODO ---
                    abrirReciboExistente(codServ);
                } else {
                    JOptionPane.showMessageDialog(this, "Solo se pueden ver recibos de servicios 'Pagados'.");
                }
            }
        });
        
        tblHistorialCliente.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean filaSeleccionada = tblHistorialCliente.getSelectedRow() != -1;
                btnVerReciboCliente.setEnabled(filaSeleccionada);
            }
        });

        // --- PESTAÑA 2 (SERVICIOS DÍA) ---
        jcalServiciosDia.addPropertyChangeListener("calendar", (PropertyChangeEvent evt) -> {
            Date fechaSeleccionada = jcalServiciosDia.getDate();
            cargarTablaServiciosDia(fechaSeleccionada);
        });
        
        btnVerReciboDia.addActionListener(e -> {
            int fila = tblServiciosDia.getSelectedRow();
            if (fila != -1) {
                String codServ = (String) modelServiciosDia.getValueAt(fila, 0);
                String estado = (String) modelServiciosDia.getValueAt(fila, 4);
                if(estado.equals("Pagado")) {
                    // --- LLAMA AL NUEVO MÉTODO ---
                    abrirReciboExistente(codServ);
                } else {
                    JOptionPane.showMessageDialog(this, "Solo se pueden ver recibos de servicios 'Pagados'.");
                }
            }
        });
        
        btnAnularServicio.addActionListener(e -> {
             int fila = tblServiciosDia.getSelectedRow();
            if (fila != -1) {
                String codServ = (String) modelServiciosDia.getValueAt(fila, 0);
                String estado = (String) modelServiciosDia.getValueAt(fila, 4);
                anularServicio(codServ, estado);
            }
        });

        // --- CÓDIGO CORREGIDO (LISTENER DE LA TABLA) ---
        tblServiciosDia.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblServiciosDia.getSelectedRow();
                if (fila == -1) {
                    btnVerReciboDia.setEnabled(false);
                    btnAnularServicio.setEnabled(false);
                    return;
                }
                
                String estado = (String) modelServiciosDia.getValueAt(fila, 4);

                // Habilitar "Ver Recibo" solo si está "Pagado"
                btnVerReciboDia.setEnabled(estado.equals("Pagado"));

                // Habilitar "Anular" si está "Pendiente" O "Pagado"
                boolean puedeAnular = estado.equals("Pendiente") || estado.equals("Pagado");
                btnAnularServicio.setEnabled(puedeAnular);
            }
        });
        // --- FIN CÓDIGO CORREGIDO ---
        
        // Carga inicial de la tabla del día
        cargarTablaServiciosDia(new Date()); 
    }

  
    
    private void cargarCacheEstados() {
        listaEntregados = new ArrayList<>();
        List<String[]> entregas = ArchivoUtil.leerArchivo(Constantes.RUTA_ENTREGAS);
        for (String[] e : entregas) { if (e.length > 0) listaEntregados.add(e[0]); }
        
        listaAnulados = new ArrayList<>();
        List<String[]> anulados = ArchivoUtil.leerArchivo(Constantes.RUTA_ANULADOS);
        for (String[] a : anulados) { if (a.length > 0) listaAnulados.add(a[0]); }
    }

    /**
     * Lógica para Pestaña 1: Busca al cliente por DNI y llena su historial de servicios.
     */
    private void cargarTablaHistorialCliente(String dniCliente) {
        if (dniCliente == null || dniCliente.trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Por favor, ingrese un DNI.", "Error", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // Validar formato de DNI
    if (!dniCliente.matches("\\d{8}")) {
        JOptionPane.showMessageDialog(this, "El DNI debe tener 8 dígitos numéricos.", "Error", JOptionPane.WARNING_MESSAGE);
        return;
    }
        
        // 1. Encontrar el Código de Cliente ("C001") a partir del DNI
        List<Cliente> clientes = ArchivoUtil.leerClientes(Constantes.RUTA_CLIENTES);
        String codClienteEncontrado = null;
        for (Cliente c : clientes) {
            if (String.valueOf(c.getNum_Doc_Identidad()).equals(dniCliente.trim())) {
                codClienteEncontrado = c.getCodCliente();
                break;
            }
        }
        
        if (codClienteEncontrado == null) {
            JOptionPane.showMessageDialog(this, "No se encontró ningún cliente con ese DNI.");
            modelHistorialCliente.setRowCount(0);
            return;
        }
        
        // 2. Cargar estados y servicios
        modelHistorialCliente.setRowCount(0);
        cargarCacheEstados();
        List<String[]> todosServicios = ArchivoUtil.leerArchivo(Constantes.RUTA_SERVICIOS);

        // 3. Filtrar servicios por el cliente
        for (String[] serv : todosServicios) {
            if (serv.length >= 8 && serv[1].equals(codClienteEncontrado)) {
                String codServ = serv[0];
                String fecha = serv[7].split(" ")[0]; // Solo fecha
                String tipoServ = serv[2];
                String precio = serv[6];
                String estado = determinarEstadoServicio(codServ);
                
                modelHistorialCliente.addRow(new Object[]{codServ, fecha, tipoServ, precio, estado});
            }
        }
    }

    /**
     * Lógica para Pestaña 2: Carga todos los servicios de la fecha seleccionada.
     */
    private void cargarTablaServiciosDia(Date fechaSeleccionada) {
        if (fechaSeleccionada == null) return;
        
        String fechaFiltro = new SimpleDateFormat(Constantes.FECHA_PATTERN).format(fechaSeleccionada);
        
        modelServiciosDia.setRowCount(0);
        cargarCacheEstados();
        List<String[]> todosServicios = ArchivoUtil.leerArchivo(Constantes.RUTA_SERVICIOS);
        List<Cliente> todosClientes = ArchivoUtil.leerClientes(Constantes.RUTA_CLIENTES);

        for (String[] serv : todosServicios) {
            if (serv.length >= 8 && serv[7].startsWith(fechaFiltro)) {
                String codServ = serv[0];
                String codCli = serv[1];
                String tipoServ = serv[2];
                String precio = serv[6];
                String estado = determinarEstadoServicio(codServ);
                
                // Buscar nombre del cliente
                String nombreCliente = "Desconocido";
                for (Cliente c : todosClientes) {
                    if (c.getCodCliente().equals(codCli)) {
                        nombreCliente = c.getNombres() + " " + c.getApellidos();
                        break;
                    }
                }
                
                modelServiciosDia.addRow(new Object[]{codServ, nombreCliente, tipoServ, precio, estado});
            }
        }
    }

    /**
     * Helper para saber el estado de un servicio.
     */
    private String determinarEstadoServicio(String codServicio) {
       if (listaAnulados.contains(codServicio)) {
            return "Anulado";
        }
        
        // 2. Si no está anulado, revisamos si está pagado.
        if (listaEntregados.contains(codServicio)) {
            return "Pagado";
        }
        
        // 3. Si no está ni anulado ni pagado, está pendiente.
        return "Pendiente";
    }

    /**
     * Lógica para el nuevo botón "Anular Servicio".
     */
    private void anularServicio(String codServicio, String estadoActual) {
        if (estadoActual.equals("Anulado")) {
             JOptionPane.showMessageDialog(this, "Este servicio ya se encuentra anulado.");
             return;
        }

        // Mensaje diferente si ya estaba pagado
        String mensaje = estadoActual.equals("Pagado")
            ? "¿Está seguro de ANULAR este servicio? (El recibo de PAGO ya fue generado)"
            : "¿Está seguro de ANULAR este servicio PENDIENTE?";
        
        int resp = JOptionPane.showConfirmDialog(this, 
                mensaje + "\nServicio: " + codServicio + "\nEsta acción no se puede deshacer.",
                "Confirmar Anulación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (resp == JOptionPane.YES_OPTION) {
            // Escribimos solo el código en el archivo de anulados
            ArchivoUtil.escribirLinea(Constantes.RUTA_ANULADOS, codServicio);
            
            // Recargamos la caché de estados
            cargarCacheEstados(); 
            // Recargamos la tabla para que muestre el estado "Anulado"
            cargarTablaServiciosDia(jcalServiciosDia.getDate());
        }
    }

    /**
     * MÉTODO CORREGIDO
     * Abre el PDF (Boleta o Factura) que YA FUE CREADO por PanelEntregaServicio.
     * Ya no crea un PDF nuevo.
     */
    private void abrirReciboExistente(String codServicio) {
        
        // 1. Necesitamos saber si fue Boleta o Factura. Lo buscamos en RegistroServicios.txt
        List<String[]> servicios = ArchivoUtil.leerArchivo(Constantes.RUTA_SERVICIOS);
    
    // --- INICIO DE LA CORRECCIÓN ---
    // En lugar de usar buscarPorCodigo (que puede agarrar el primero),
    // buscamos manualmente el ÚLTIMO que coincida.
    String[] servData = null;
    for (int i = servicios.size() - 1; i >= 0; i--) { // Iteramos en reversa
        String[] serv = servicios.get(i);
        if (serv.length > 0 && serv[0].equals(codServicio)) {
            // Encontramos el más reciente, lo guardamos y salimos del bucle
            servData = serv;
            break;
        }
    }
    // --- FIN DE LA CORRECCIÓN ---

    if (servData == null || servData.length < 9) {
        JOptionPane.showMessageDialog(this, "Error: No se encontraron datos completos del servicio " + codServicio);
        return;
    }
    
    // El campo 8 (índice 8) guarda "BOLETA" o "FACTURA"
    String tipoDocumento = servData[8]; 
    
    // 2. Construimos el nombre del archivo que DEBERÍA existir
    String nombreArchivo = "recibos/" + tipoDocumento + "_" + codServicio + ".pdf";
    File archivoPDF = new File(nombreArchivo);

    try {
        if (archivoPDF.exists()) {
            // Si el PDF existe, lo abrimos
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(archivoPDF);
            } else {
                JOptionPane.showMessageDialog(this, "Error: El sistema no soporta abrir archivos automáticamente.");
            }
        } else {
            // Si no existe, informamos al usuario.
            JOptionPane.showMessageDialog(this, "Error: No se encontró el archivo PDF:\n" + nombreArchivo + "\nEs posible que haya sido borrado o movido.", "Archivo no encontrado", JOptionPane.ERROR_MESSAGE);
        }
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Error al abrir PDF: " + e.getMessage());
        e.printStackTrace();
    }
}


    /**
     * Muestra un gráfico de barras con el total de ventas.
     * MÉTODO CORREGIDO: Ya no usa filtros.
     */
    public void mostrarGraficoDeVentas() {
        
        // 1. Crear el dataset (el contenedor de datos)
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // 2. Leer los datos de tu archivo (sin filtros)
        Map<LocalDate, Double> ventasPorDia = leerDatosDeVentas();

        // 3. Llenar el dataset con los datos leídos
        ventasPorDia.entrySet().stream()
            .sorted(Map.Entry.comparingByKey()) // Ordena por fecha
            .forEach(entry -> {
                LocalDate fecha = entry.getKey();
                Double monto = entry.getValue();
                // JFreeChart usa (valor, "serie", "categoría")
                dataset.addValue(monto, "Ventas", fecha.format(DateTimeFormatter.ofPattern("dd-MMM")));
            });

        // 4. Crear el gráfico
        JFreeChart graficoDeBarras = ChartFactory.createBarChart(
                "Reporte de Ventas por Día", // Título
                "Día",                     // Eje X
                "Monto Recaudado (S/)",     // Eje Y
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        // 5. Crear un panel para el gráfico
        ChartPanel chartPanel = new ChartPanel(graficoDeBarras);
        chartPanel.setPreferredSize(new java.awt.Dimension(800, 600));

        // 6. Mostrar el gráfico en una nueva ventana (JFrame)
        JFrame ventanaGrafico = new JFrame("Reporte Gráfico de Ventas");
        ventanaGrafico.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Solo cierra esta ventana
        ventanaGrafico.setContentPane(chartPanel);
        ventanaGrafico.pack();
        ventanaGrafico.setLocationRelativeTo(this); // Lo centra sobre la ventana principal
        ventanaGrafico.setVisible(true);
    }

    /**
     * Lee el archivo de entregas y suma los totales por día.
     * MÉTODO CORREGIDO: Ya no usa filtros y maneja ambos formatos de fecha.
     * @return Un Map donde la clave es la Fecha y el valor es la suma de ventas.
     */
    private Map<LocalDate, Double> leerDatosDeVentas() {
       Map<LocalDate, Double> ventas = new HashMap<>();
        
       
            cargarCacheEstados();
        

        // 2. Leemos el archivo de entregas (pagos)
        List<String[]> lineas = ArchivoUtil.leerArchivo(Constantes.RUTA_ENTREGAS);
        
        // Formateador COMPLETO (con hora, para datos nuevos)
        DateTimeFormatter dtfCompleto = DateTimeFormatter.ofPattern(Constantes.FECHA_PATTERN + " HH:mm");
        // Formateador CORTO (sin hora, para datos antiguos)
        DateTimeFormatter dtfCorto = DateTimeFormatter.ofPattern(Constantes.FECHA_PATTERN);

        for (String[] campos : lineas) {
            try {
                // 0: codigo, 1: cliente, 2: total_pagado, 3: fechaHora
                String codigoServicio = campos[0];
                
                // --- ¡AQUÍ ESTÁ LA CORRECCIÓN! ---
                // 3. Verificamos si este servicio (que fue pagado) está en la lista de anulados
                if (this.listaAnulados.contains(codigoServicio)) {
                    continue; // Si está anulado, no lo sumes. Pasa al siguiente.
                }
                // --- FIN DE LA CORRECCIÓN ---

                // 4. Si NO está anulado, procesamos el pago
                double total = Double.parseDouble(campos[2]);
                String fechaHoraStr = campos[3];
                
                LocalDate fecha;
                try {
                    // Intenta leer la fecha con el formato completo (con hora)
                    fecha = LocalDateTime.parse(fechaHoraStr, dtfCompleto).toLocalDate();
                } catch (java.time.format.DateTimeParseException e) {
                    // Si falla, intenta leer la fecha con el formato corto (sin hora)
                    fecha = LocalDate.parse(fechaHoraStr, dtfCorto);
                }
                
                // 5. Sumamos el total al día correspondiente
                ventas.put(fecha, ventas.getOrDefault(fecha, 0.0) + total);
                
            } catch (Exception e) {
                // Si la línea está corrupta (ej. mal número), la ignora
                System.err.println("Error FATAL al procesar línea, omitiendo: " + String.join("|", campos));
            }
        }
        
        return ventas;
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelMenu = new javax.swing.JPanel();
        btnIrAInicio = new javax.swing.JButton();
        btnIrARegistro = new javax.swing.JButton();
        btnIrAUsuarios = new javax.swing.JButton();
        btnIrAClientes = new javax.swing.JButton();
        btnIrAEntrega = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();
        panelPrincipalConCartas = new javax.swing.JPanel();
        panelInicio = new javax.swing.JPanel();
        lblTituloPendientes = new javax.swing.JLabel();
        panelPestañas = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtBuscarDniHistorial = new javax.swing.JTextField();
        btnBuscarDniHistorial = new javax.swing.JButton();
        scrollHistorialCliente = new javax.swing.JScrollPane();
        tblHistorialCliente = new javax.swing.JTable();
        btnVerReciboCliente = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jcalServiciosDia = new com.toedter.calendar.JCalendar();
        scrollServiciosDia = new javax.swing.JScrollPane();
        tblServiciosDia = new javax.swing.JTable();
        btnVerReciboDia = new javax.swing.JButton();
        btnAnularServicio = new javax.swing.JButton();
        btnReporteVentas = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelMenu.setBackground(new java.awt.Color(255, 255, 255));
        panelMenu.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        btnIrAInicio.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnIrAInicio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/lupa.png"))); // NOI18N
        btnIrAInicio.setText("inicio");
        btnIrAInicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIrAInicioActionPerformed(evt);
            }
        });

        btnIrARegistro.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnIrARegistro.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/nuevo.png"))); // NOI18N
        btnIrARegistro.setText("RESGISTRO DE SERVICIO");
        btnIrARegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIrARegistroActionPerformed(evt);
            }
        });

        btnIrAUsuarios.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnIrAUsuarios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/GuardarTodo.png"))); // NOI18N
        btnIrAUsuarios.setText("GESTIONAR USUARIOS");
        btnIrAUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIrAUsuariosActionPerformed(evt);
            }
        });

        btnIrAClientes.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnIrAClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/GuardarTodo.png"))); // NOI18N
        btnIrAClientes.setText("GESTIONAR CLIENTES");
        btnIrAClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIrAClientesActionPerformed(evt);
            }
        });

        btnIrAEntrega.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnIrAEntrega.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/nuevo.png"))); // NOI18N
        btnIrAEntrega.setText("ENTREGA DE BOLETA");
        btnIrAEntrega.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIrAEntregaActionPerformed(evt);
            }
        });

        btnCerrarSesion.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnCerrarSesion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/eliminar.png"))); // NOI18N
        btnCerrarSesion.setText("CERRAR SESION");
        btnCerrarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarSesionActionPerformed(evt);
            }
        });

        panelPrincipalConCartas.setBorder(new javax.swing.border.MatteBorder(null));
        panelPrincipalConCartas.setLayout(new java.awt.CardLayout());

        panelInicio.setBackground(new java.awt.Color(204, 204, 204));
        panelInicio.setBorder(new javax.swing.border.MatteBorder(null));

        lblTituloPendientes.setBackground(new java.awt.Color(255, 153, 153));
        lblTituloPendientes.setFont(new java.awt.Font("Tahoma", 3, 36)); // NOI18N
        lblTituloPendientes.setForeground(new java.awt.Color(255, 102, 102));
        lblTituloPendientes.setText("KalosSpa");

        jLabel1.setText("Buscar por DNI");

        txtBuscarDniHistorial.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarDniHistorialActionPerformed(evt);
            }
        });

        btnBuscarDniHistorial.setText("Buscar");

        tblHistorialCliente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollHistorialCliente.setViewportView(tblHistorialCliente);

        btnVerReciboCliente.setText("Ver Recibo");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollHistorialCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 534, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(39, 39, 39)
                        .addComponent(txtBuscarDniHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(btnBuscarDniHistorial)
                        .addGap(65, 65, 65)
                        .addComponent(btnVerReciboCliente)))
                .addContainerGap(306, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(66, 66, 66)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarDniHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscarDniHistorial)
                    .addComponent(jLabel1)
                    .addComponent(btnVerReciboCliente))
                .addGap(28, 28, 28)
                .addComponent(scrollHistorialCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(98, Short.MAX_VALUE))
        );

        panelPestañas.addTab("Historial por Cliente", jPanel1);

        tblServiciosDia.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollServiciosDia.setViewportView(tblServiciosDia);

        btnVerReciboDia.setText("Ver Recibo");

        btnAnularServicio.setText("Anular Servicio");

        btnReporteVentas.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnReporteVentas.setText("Reporte de Ventas\"");
        btnReporteVentas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReporteVentasActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(btnReporteVentas)
                        .addGap(48, 48, 48)
                        .addComponent(btnVerReciboDia)
                        .addGap(18, 18, 18)
                        .addComponent(btnAnularServicio)
                        .addGap(28, 28, 28)
                        .addComponent(jcalServiciosDia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(scrollServiciosDia, javax.swing.GroupLayout.PREFERRED_SIZE, 524, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 181, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnVerReciboDia)
                            .addComponent(btnAnularServicio)
                            .addComponent(btnReporteVentas)))
                    .addComponent(jcalServiciosDia, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                .addComponent(scrollServiciosDia, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );

        panelPestañas.addTab("Servicios por Día", jPanel2);

        javax.swing.GroupLayout panelInicioLayout = new javax.swing.GroupLayout(panelInicio);
        panelInicio.setLayout(panelInicioLayout);
        panelInicioLayout.setHorizontalGroup(
            panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelInicioLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTituloPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(308, 308, 308))
            .addGroup(panelInicioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelPestañas, javax.swing.GroupLayout.PREFERRED_SIZE, 888, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelInicioLayout.setVerticalGroup(
            panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelInicioLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(lblTituloPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 120, Short.MAX_VALUE)
                .addComponent(panelPestañas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35))
        );

        panelPrincipalConCartas.add(panelInicio, "inicio");

        javax.swing.GroupLayout panelMenuLayout = new javax.swing.GroupLayout(panelMenu);
        panelMenu.setLayout(panelMenuLayout);
        panelMenuLayout.setHorizontalGroup(
            panelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMenuLayout.createSequentialGroup()
                .addGap(65, 65, 65)
                .addComponent(btnIrAInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(panelMenuLayout.createSequentialGroup()
                .addGroup(panelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelMenuLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(panelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnIrAUsuarios)
                            .addComponent(btnIrAClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnIrAEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(btnIrARegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 293, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelMenuLayout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addComponent(btnCerrarSesion)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 111, Short.MAX_VALUE)
                .addComponent(panelPrincipalConCartas, javax.swing.GroupLayout.PREFERRED_SIZE, 911, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(83, 83, 83))
        );
        panelMenuLayout.setVerticalGroup(
            panelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMenuLayout.createSequentialGroup()
                .addGap(73, 73, 73)
                .addComponent(btnIrAInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addComponent(btnIrARegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnIrAEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(btnIrAClientes)
                .addGap(44, 44, 44)
                .addComponent(btnIrAUsuarios)
                .addGap(56, 56, 56)
                .addComponent(btnCerrarSesion)
                .addContainerGap(300, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelMenuLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(panelPrincipalConCartas, javax.swing.GroupLayout.PREFERRED_SIZE, 610, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        panelPrincipalConCartas.getAccessibleContext().setAccessibleName("");

        getContentPane().add(panelMenu, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 1400, 720));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed

     Sesion.cerrarSesion();
        new JAppInicio_Sesion().setVisible(true);
        dispose();

    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnIrAEntregaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIrAEntregaActionPerformed
        cardLayout.show(panelPrincipalConCartas, "entrega");
    }//GEN-LAST:event_btnIrAEntregaActionPerformed

    private void btnIrAClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIrAClientesActionPerformed
        cardLayout.show(panelPrincipalConCartas, "clientes");
    }//GEN-LAST:event_btnIrAClientesActionPerformed

    private void btnIrAUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIrAUsuariosActionPerformed

        if ("ADMIN".equals(Sesion.getRol())) {
            cardLayout.show(panelPrincipalConCartas, "usuarios");
        } else {
            JOptionPane.showMessageDialog(this, "Acceso denegado. Solo administradores.");
        }

    }//GEN-LAST:event_btnIrAUsuariosActionPerformed

    private void btnIrARegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIrARegistroActionPerformed
       panelRegistro.limpiarCampos();
        panelRegistro.inicializarValores();
        
        panelRegistro.prepararParaNuevaBusqueda();
        
        cardLayout.show(panelPrincipalConCartas, "registro");
    
    }//GEN-LAST:event_btnIrARegistroActionPerformed

    private void btnIrAInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIrAInicioActionPerformed
        cargarTablaServiciosDia(jcalServiciosDia.getDate());
        cardLayout.show(panelPrincipalConCartas, "inicio");
    }//GEN-LAST:event_btnIrAInicioActionPerformed

    private void txtBuscarDniHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarDniHistorialActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarDniHistorialActionPerformed

    private void btnReporteVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReporteVentasActionPerformed
        mostrarGraficoDeVentas();
    }//GEN-LAST:event_btnReporteVentasActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(JAppMenu_Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JAppMenu_Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JAppMenu_Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JAppMenu_Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JAppMenu_Principal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnularServicio;
    private javax.swing.JButton btnBuscarDniHistorial;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnIrAClientes;
    private javax.swing.JButton btnIrAEntrega;
    private javax.swing.JButton btnIrAInicio;
    private javax.swing.JButton btnIrARegistro;
    private javax.swing.JButton btnIrAUsuarios;
    private javax.swing.JButton btnReporteVentas;
    private javax.swing.JButton btnVerReciboCliente;
    private javax.swing.JButton btnVerReciboDia;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private com.toedter.calendar.JCalendar jcalServiciosDia;
    private javax.swing.JLabel lblTituloPendientes;
    private javax.swing.JPanel panelInicio;
    private javax.swing.JPanel panelMenu;
    private javax.swing.JTabbedPane panelPestañas;
    private javax.swing.JPanel panelPrincipalConCartas;
    private javax.swing.JScrollPane scrollHistorialCliente;
    private javax.swing.JScrollPane scrollServiciosDia;
    private javax.swing.JTable tblHistorialCliente;
    private javax.swing.JTable tblServiciosDia;
    private javax.swing.JTextField txtBuscarDniHistorial;
    // End of variables declaration//GEN-END:variables
}
