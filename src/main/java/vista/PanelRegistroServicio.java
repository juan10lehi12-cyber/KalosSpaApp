/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package vista;

import javax.swing.*;
import java.awt.Font; 
import java.io.*; 
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.HashMap; 
import java.util.Map;   
import java.util.ArrayList; 
import libreria.ArchivoUtil;
import libreria.Cliente;
import libreria.Constantes;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import libreria.ServicioItem;

public class PanelRegistroServicio extends javax.swing.JPanel {

  private static int servicioCounterFallback = 1;
    private Map<String, Double> preciosServicios;
    private Cliente clienteActual; // Para guardar el cliente encontrado
    public JAppMenu_Principal menuPrincipal;
    
    public PanelRegistroServicio() {
        initComponents();
        inicializarPrecios();      // Carga precios
        inicializarValores();      // Pone fecha, código, configura ComboBox y campos no editables
        configurarListenersPrecio(); // Activa cálculo automático de precio
        calcularYActualizarTotal();  // Calcula precio inicial
        
        // Ponemos el cursor en el campo de N° Documento (jLabel6)
        TxtNum_Doc.requestFocus(); 
    }

    private void inicializarPrecios() {
        preciosServicios = new HashMap<>();
        
        // PRECIOS PARA DÍAS (CbxDIA)
        preciosServicios.put("-- Seleccione --", 0.0);
        preciosServicios.put("LUNES", 35.0);
        preciosServicios.put("MARTES", 35.0);
        preciosServicios.put("MIERCOLES", 30.0);
        preciosServicios.put("JUEVES", 35.0);
        preciosServicios.put("VIERNES", 35.0);
        preciosServicios.put("SABADO", 40.0);
        preciosServicios.put("DOMINGO", 40.0);
        preciosServicios.put("FERIADO", 40.0);
        
        // PRECIOS PARA SERVICIOS ESPECIALES (CbxTipoServicio)
        preciosServicios.put("JACUZZI CON NARANJAS", 50.0);
        preciosServicios.put("CAMARA SECA", 30.0);
        preciosServicios.put("CAMARA A VAPOR", 35.0);
        preciosServicios.put("BAÑO DE HIELO", 40.0);
        
        // PRECIOS PARA CHECKBOXES
        if (chkLimpieza != null) {
            preciosServicios.put(chkLimpieza.getText(), 50.0);
        }
        if (chkmanosen != null) {
            preciosServicios.put(chkmanosen.getText(), 45.0);
        }
        if (chkmaPODO != null) {
            preciosServicios.put(chkmaPODO.getText(), 40.0); 
        }
        if (chkmaSAJE != null) {
            preciosServicios.put(chkmaSAJE.getText(), 70.0); 
        }
    }
        
    public void inicializarValores() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(Constantes.FECHA_PATTERN + " HH:mm");
        TxtFechaRecepcion.setText(dtf.format(LocalDateTime.now()));
        
        // Código de servicio
        TxtCodigoServicio.setText(generarCodigoServicio());
        
        // --- Configuración de campos de texto ---
        TxtNombres.setEditable(false);
        TxtNum_Doc.setEditable(true);       // Se busca por aquí
        TxtCod_Cliente.setEditable(false);  // Este se rellena solo
        TxtCodigoServicio.setEditable(false);
        TxtFechaRecepcion.setEditable(false);
        TxtPrecio.setEditable(false); 
        TxtPrecio.setHorizontalAlignment(JTextField.RIGHT); 
        
        // --- Configura el ComboBox de Servicios (CbxTipoServicio) ---
        String[] servicios = {"-- Seleccione --", "JACUZZI CON NARANJAS", "CAMARA SECA", "CAMARA A VAPOR", "BAÑO DE HIELO"};
        if (CbxTipoServicio != null) {
            CbxTipoServicio.setModel(new DefaultComboBoxModel<>(servicios));
        }
        
        // --- Configura el ComboBox de Días (CbxDIA) ---
        String[] dias = {"-- Seleccione --", "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO", "FERIADO"};
        if (CbxDIA != null) { 
            CbxDIA.setModel(new DefaultComboBoxModel<>(dias));
        }
    }
        
    private String generarCodigoServicio() {
    
        String fechaHoy = new SimpleDateFormat(Constantes.FECHA_PATTERN).format(new Date());
        int nuevoNumero = 1; // Por defecto, empezamos en 1
        
        List<String[]> servicios = ArchivoUtil.leerArchivo(Constantes.RUTA_SERVICIOS);
        
        if (!servicios.isEmpty()) {
            try {
                // 1. Buscamos el último servicio registrado
                String[] ultimoServicio = servicios.get(servicios.size() - 1);
                String ultimoCodigo = ultimoServicio[0]; 
                String fechaUltimoServicio = ultimoServicio[7]; // ej: 08/11/2025 10:30
                
                // 2. Comparamos la fecha del último servicio con la de hoy
                String fechaCortaUltimo = fechaUltimoServicio.split(" ")[0];

                if (fechaCortaUltimo.equals(fechaHoy)) {
                    // Si es el mismo día, continuamos la numeración
                    String parteNumerica = ultimoCodigo.substring(Constantes.PREFIJO_SERVICIO.length());
                    nuevoNumero = Integer.parseInt(parteNumerica) + 1;
                } else {
                    // Si es un día nuevo, reiniciamos el contador a 1
                    nuevoNumero = 1;
                }
                
            } catch (Exception e) {
                System.err.println("Error al generar código de servicio, usando fallback 1: " + e.getMessage());
                nuevoNumero = 1; 
            }
        }

        return Constantes.PREFIJO_SERVICIO + String.format("%04d", nuevoNumero);
    }
        
    public void limpiarCampos() {
        TxtCod_Cliente.setText("");
        TxtNombres.setText("");
        TxtNum_Doc.setText("");
        TxtTelefono.setText("");
        CbxTipoServicio.setSelectedIndex(0); 
        if (CbxDIA != null) CbxDIA.setSelectedIndex(0); 
        
        TxtObs.setText("");
        
        // Desmarcar todos los Checkboxes
        if (chkLimpieza != null) chkLimpieza.setSelected(false);
        if (chkmanosen != null) chkmanosen.setSelected(false);
        if (chkmaPODO != null) chkmaPODO.setSelected(false);
        if (chkmaSAJE != null) chkmaSAJE.setSelected(false);
        
        calcularYActualizarTotal(); 
        
        // Preparamos el formulario para la siguiente búsqueda
        TxtNum_Doc.setEditable(true);
        TxtNum_Doc.requestFocus();
        TxtCod_Cliente.setEditable(false);
    }
    
        public void prepararParaNuevaBusqueda() {
        TxtNum_Doc.setEditable(true);
        TxtNum_Doc.requestFocus();
        TxtCod_Cliente.setEditable(false); // Nos aseguramos que el código siga bloqueado
    }
    private void calcularYActualizarTotal() {
        double total = 0.0;

        // 1. Sumar ComboBox de Servicio Principal
        String servicioPrincipal = (String) CbxTipoServicio.getSelectedItem();
        if (servicioPrincipal != null && preciosServicios.containsKey(servicioPrincipal)) {
            total += preciosServicios.get(servicioPrincipal);
        }
        
        // 2. Sumar ComboBox de Día
        if (CbxDIA != null) {
            String diaSeleccionado = (String) CbxDIA.getSelectedItem();
            if (diaSeleccionado != null && preciosServicios.containsKey(diaSeleccionado)) {
                total += preciosServicios.get(diaSeleccionado);
            }
        }

        // 3. Sumar todos los CheckBoxes
        if (chkLimpieza != null && chkLimpieza.isSelected() && preciosServicios.containsKey(chkLimpieza.getText())) {
            total += preciosServicios.get(chkLimpieza.getText());
        }
        if (chkmanosen != null && chkmanosen.isSelected() && preciosServicios.containsKey(chkmanosen.getText())) {
            total += preciosServicios.get(chkmanosen.getText());
        }
        if (chkmaPODO != null && chkmaPODO.isSelected() && preciosServicios.containsKey(chkmaPODO.getText())) {
            total += preciosServicios.get(chkmaPODO.getText());
        }
        if (chkmaSAJE != null && chkmaSAJE.isSelected() && preciosServicios.containsKey(chkmaSAJE.getText())) {
            total += preciosServicios.get(chkmaSAJE.getText());
        }

        // 4. Actualizar el JTextField
        if (TxtPrecio != null) {
             TxtPrecio.setText(String.format("%.2f", total));
        }
    }
        
    private void configurarListenersPrecio() {
        if (CbxTipoServicio != null) {
            CbxTipoServicio.addActionListener(e -> calcularYActualizarTotal());
        }
        if (CbxDIA != null) {
            CbxDIA.addActionListener(e -> calcularYActualizarTotal());
        }
        if (chkLimpieza != null) {
             chkLimpieza.addActionListener(e -> calcularYActualizarTotal());
        }
        if (chkmanosen != null) {
             chkmanosen.addActionListener(e -> calcularYActualizarTotal());
        }
        if (chkmaPODO != null) {
             chkmaPODO.addActionListener(e -> calcularYActualizarTotal());
        }
         if (chkmaSAJE != null) {
             chkmaSAJE.addActionListener(e -> calcularYActualizarTotal());
        }
    }
    
    private void buscarCliente() {
        String rutaClientes = Constantes.RUTA_CLIENTES;
        String numDocBuscado = TxtNum_Doc.getText();
        
        if (numDocBuscado.trim().isEmpty()) { 
            JOptionPane.showMessageDialog(this, "Ingrese N° de Documento."); 
            return; 
        }
        
        List<Cliente> listaDeClientes = ArchivoUtil.leerClientes(rutaClientes);
        
        clienteActual = null; // Reinicia el cliente
        for (Cliente cliente : listaDeClientes) {
            if (String.valueOf(cliente.getNum_Doc_Identidad()).equals(numDocBuscado)) {
                clienteActual = cliente; // Guarda el objeto Cliente completo
                break;
            }
        }
        
        if (clienteActual == null) {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado con ese N° de Documento.");
            TxtNombres.setText(""); 
            TxtCod_Cliente.setText(""); 
            TxtTelefono.setText("");
            TxtNum_Doc.setText(""); 
            TxtNum_Doc.requestFocus();
        } else {
            TxtNombres.setText(clienteActual.getNombres() + " " + clienteActual.getApellidos());
            TxtCod_Cliente.setText(clienteActual.getCodCliente()); 
            TxtTelefono.setText(clienteActual.getTelefono() != null ? clienteActual.getTelefono() : "");
            CbxDIA.requestFocus();
        }
    }

    // ERROR CORREGIDO: Método "guardarRegistro()" antiguo eliminado.
    // El código ahora está en "BtnGuardarActionPerformed"
    
    private List<ServicioItem> getServiciosSeleccionados() {
        List<ServicioItem> lista = new ArrayList<>();

        // 1. ComboBox de Día
        if (CbxDIA != null && CbxDIA.getSelectedIndex() > 0) {
            String nombre = (String) CbxDIA.getSelectedItem();
            lista.add(new ServicioItem(nombre, preciosServicios.get(nombre)));
        }

        // 2. ComboBox de Servicio Especial
        if (CbxTipoServicio != null && CbxTipoServicio.getSelectedIndex() > 0) {
            String nombre = (String) CbxTipoServicio.getSelectedItem();
            lista.add(new ServicioItem(nombre, preciosServicios.get(nombre)));
        }

        // 3. CheckBoxes de Extras
        if (chkLimpieza != null && chkLimpieza.isSelected()) {
            String nombre = chkLimpieza.getText();
            lista.add(new ServicioItem(nombre, preciosServicios.get(nombre)));
        }
        if (chkmanosen != null && chkmanosen.isSelected()) {
            String nombre = chkmanosen.getText();
            lista.add(new ServicioItem(nombre, preciosServicios.get(nombre)));
        }
        if (chkmaPODO != null && chkmaPODO.isSelected()) {
            String nombre = chkmaPODO.getText();
            lista.add(new ServicioItem(nombre, preciosServicios.get(nombre)));
        }
        if (chkmaSAJE != null && chkmaSAJE.isSelected()) {
            String nombre = chkmaSAJE.getText();
            lista.add(new ServicioItem(nombre, preciosServicios.get(nombre)));
        }

        return lista;
    }
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        BtnBuscarCliente = new javax.swing.JButton();
        TxtCod_Cliente = new javax.swing.JTextField();
        TxtNombres = new javax.swing.JTextField();
        TxtNum_Doc = new javax.swing.JTextField();
        TxtTelefono = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        TxtCodigoServicio = new javax.swing.JTextField();
        TxtFechaRecepcion = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        CbxDIA = new javax.swing.JComboBox();
        TxtPrecio = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        TxtObs = new javax.swing.JTextArea();
        BtnGuardar = new javax.swing.JButton();
        chkLimpieza = new javax.swing.JCheckBox();
        chkmanosen = new javax.swing.JCheckBox();
        chkmaPODO = new javax.swing.JCheckBox();
        chkmaSAJE = new javax.swing.JCheckBox();
        jLabel12 = new javax.swing.JLabel();
        CbxTipoServicio = new javax.swing.JComboBox();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("REGISTRO DE SERVICIO ");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(261, 11, -1, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel2.setText("INFORMACION DEL CLIENTE");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 50, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel3.setText("INFORMACION DE SERVICIO");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 50, -1, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel4.setText("COD.CLIENTE");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, -1, -1));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel5.setText("NOMBRE");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, -1, -1));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel6.setText("N.DOCUMENTO");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, -1, -1));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel7.setText("TELEFONO");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 220, 100, -1));

        BtnBuscarCliente.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        BtnBuscarCliente.setText("BUSCAR");
        BtnBuscarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBuscarClienteActionPerformed(evt);
            }
        });
        jPanel1.add(BtnBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 100, -1, 20));

        TxtCod_Cliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtCod_ClienteActionPerformed(evt);
            }
        });
        jPanel1.add(TxtCod_Cliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 180, 140, 20));

        TxtNombres.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNombresActionPerformed(evt);
            }
        });
        jPanel1.add(TxtNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 140, 160, -1));

        TxtNum_Doc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNum_DocActionPerformed(evt);
            }
        });
        jPanel1.add(TxtNum_Doc, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 100, 120, 20));
        jPanel1.add(TxtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 220, 160, -1));

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel8.setText("DATOS DEL REGISTRO");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 280, -1, -1));
        jPanel1.add(TxtCodigoServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 320, 160, -1));
        jPanel1.add(TxtFechaRecepcion, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 370, 170, -1));

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel9.setText("COD.SERVICIO");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 320, -1, -1));

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel10.setText("FECHA DE RECEPCION");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 370, 220, 20));

        jLabel11.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel11.setText(" DIA SERVICIO:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 100, -1, -1));

        jLabel13.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel13.setText("PRECIO:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 290, -1, -1));

        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel14.setText("OBSERVACION:");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 330, -1, -1));

        CbxDIA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CbxDIAActionPerformed(evt);
            }
        });
        jPanel1.add(CbxDIA, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 100, 170, 20));
        jPanel1.add(TxtPrecio, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 280, 160, 40));

        TxtObs.setColumns(20);
        TxtObs.setRows(5);
        jScrollPane1.setViewportView(TxtObs);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 330, -1, -1));

        BtnGuardar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        BtnGuardar.setText("SIGUIENTE");
        BtnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnGuardarActionPerformed(evt);
            }
        });
        jPanel1.add(BtnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 440, 160, 30));

        chkLimpieza.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        chkLimpieza.setText("Limpieza Facial");
        chkLimpieza.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkLimpiezaActionPerformed(evt);
            }
        });
        jPanel1.add(chkLimpieza, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 180, 170, 40));

        chkmanosen.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        chkmanosen.setText("Reflexología");
        chkmanosen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkmanosenActionPerformed(evt);
            }
        });
        jPanel1.add(chkmanosen, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 190, -1, -1));

        chkmaPODO.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        chkmaPODO.setText("Pedología");
        chkmaPODO.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkmaPODOActionPerformed(evt);
            }
        });
        jPanel1.add(chkmaPODO, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 230, -1, -1));

        chkmaSAJE.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        chkmaSAJE.setText("Masajes");
        chkmaSAJE.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkmaSAJEActionPerformed(evt);
            }
        });
        jPanel1.add(chkmaSAJE, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 230, -1, -1));

        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel12.setText("TIPO DE SERVICIO:");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 150, -1, -1));

        CbxTipoServicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CbxTipoServicioActionPerformed(evt);
            }
        });
        jPanel1.add(CbxTipoServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 150, 170, 20));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 11, 780, 500));
    }// </editor-fold>//GEN-END:initComponents

    private void BtnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnGuardarActionPerformed
        // 1. Validar que haya un cliente
        if (clienteActual == null) {
            JOptionPane.showMessageDialog(this, "Busque y confirme un cliente válido primero.");
            return;
        }

        // 2. Recolectar todos los servicios seleccionados
        List<ServicioItem> serviciosSeleccionados = getServiciosSeleccionados();

        // 3. Validar que se haya seleccionado al menos un servicio
        if (serviciosSeleccionados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione al menos un servicio, día o extra.");
            return;
        }

        // 4. Enviar los datos al Menú Principal para que él maneje el cambio
        if (menuPrincipal != null) {
            menuPrincipal.irAPanelEntrega(clienteActual, serviciosSeleccionados);
        } else {
            System.err.println("Error: 'menuPrincipal' no está inicializado en PanelRegistroServicio.");
            JOptionPane.showMessageDialog(this, "Error de sistema: No se puede navegar al panel de entrega.");
        }
    
    
    }//GEN-LAST:event_BtnGuardarActionPerformed

    private void CbxDIAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CbxDIAActionPerformed
        calcularYActualizarTotal();
    }//GEN-LAST:event_CbxDIAActionPerformed

    private void TxtNum_DocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNum_DocActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNum_DocActionPerformed

    private void TxtNombresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNombresActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNombresActionPerformed

    private void TxtCod_ClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtCod_ClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtCod_ClienteActionPerformed

    private void BtnBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBuscarClienteActionPerformed
        buscarCliente();
    }//GEN-LAST:event_BtnBuscarClienteActionPerformed

    private void CbxTipoServicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CbxTipoServicioActionPerformed
        calcularYActualizarTotal();
    }//GEN-LAST:event_CbxTipoServicioActionPerformed

    private void chkmanosenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkmanosenActionPerformed
        calcularYActualizarTotal();
    }//GEN-LAST:event_chkmanosenActionPerformed

    private void chkLimpiezaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkLimpiezaActionPerformed
        calcularYActualizarTotal();
    }//GEN-LAST:event_chkLimpiezaActionPerformed

    private void chkmaPODOActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkmaPODOActionPerformed
        calcularYActualizarTotal();
    }//GEN-LAST:event_chkmaPODOActionPerformed

    private void chkmaSAJEActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkmaSAJEActionPerformed
        calcularYActualizarTotal();
    }//GEN-LAST:event_chkmaSAJEActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnBuscarCliente;
    private javax.swing.JButton BtnGuardar;
    private javax.swing.JComboBox CbxDIA;
    private javax.swing.JComboBox CbxTipoServicio;
    private javax.swing.JTextField TxtCod_Cliente;
    private javax.swing.JTextField TxtCodigoServicio;
    private javax.swing.JTextField TxtFechaRecepcion;
    private javax.swing.JTextField TxtNombres;
    private javax.swing.JTextField TxtNum_Doc;
    private javax.swing.JTextArea TxtObs;
    private javax.swing.JTextField TxtPrecio;
    private javax.swing.JTextField TxtTelefono;
    private javax.swing.JCheckBox chkLimpieza;
    private javax.swing.JCheckBox chkmaPODO;
    private javax.swing.JCheckBox chkmaSAJE;
    private javax.swing.JCheckBox chkmanosen;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
