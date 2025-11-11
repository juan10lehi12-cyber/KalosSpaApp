/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package vista;

import java.io.File;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import java.awt.Desktop;
import javax.swing.*;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import libreria.ArchivoUtil;
import libreria.Cliente;
import libreria.Constantes;
import libreria.ServicioItem;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.awt.Color;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import java.awt.GridLayout;

public class PanelEntregaServicio extends JPanel { // Extends JPanel

   public JAppMenu_Principal menuPrincipal;
    private DefaultTableModel modelServicios;
    private Cliente clienteActual;
    private List<ServicioItem> listaServicios;
    private double subtotal;
    private double igv;
    private double total;
    
    public PanelEntregaServicio() {
       
        initComponents();
        mejorarInterfazUsuario();
        
        // Configurar el modelo de la tabla
        String[] columnas = {"Servicio", "Precio (S/)"};
        modelServicios = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblServiciosEntrega.setModel(modelServicios);

        // Configurar botones de acción
        btnQuitarServicio.addActionListener(e -> quitarServicioSeleccionado());
        btnGenerarBoleta.addActionListener(e -> mostrarResumenAntesDeGenerar(false));
        btnGenerarFactura.addActionListener(e -> mostrarResumenAntesDeGenerar(true));
        btnCancelarEntrega.addActionListener(e -> cancelarEntrega());
        btnAgregarServicio.addActionListener(e -> agregarServicioRapido());
    }
    
    private void mejorarInterfazUsuario() {
        // Agregar tooltips
        btnGenerarBoleta.setToolTipText("Generar Boleta de Venta (sin IGV desglosado)");
        btnGenerarFactura.setToolTipText("Generar Factura (con IGV desglosado)");
        btnQuitarServicio.setToolTipText("Eliminar servicio seleccionado");
        btnCancelarEntrega.setToolTipText("Cancelar transacción actual");
        btnAgregarServicio.setToolTipText("Agregar servicio manualmente");
        
        // Colorear botones según función
        btnGenerarBoleta.setBackground(new Color(76, 175, 80)); // Verde
        btnGenerarFactura.setBackground(new Color(33, 150, 243)); // Azul
        btnCancelarEntrega.setBackground(new Color(244, 67, 54)); // Rojo
        btnAgregarServicio.setBackground(new Color(255, 193, 7)); // Amarillo
        btnQuitarServicio.setBackground(new Color(156, 39, 176)); // Púrpura
        
        // Hacer los botones más visibles
        btnGenerarBoleta.setForeground(Color.WHITE);
        btnGenerarFactura.setForeground(Color.WHITE);
        btnCancelarEntrega.setForeground(Color.WHITE);
        btnAgregarServicio.setForeground(Color.WHITE);
        btnQuitarServicio.setForeground(Color.WHITE);
        
        // Hacer campos de solo lectura
        txtClienteNombre.setEditable(false);
        txtClienteDoc.setEditable(false);
        txtSubtotal.setEditable(false);
        txtIGV.setEditable(false);
        txtTotalPagar.setEditable(false);
    }
     
    public void setDatosParaEntrega(Cliente cliente, List<ServicioItem> servicios) {
        this.clienteActual = cliente;
        this.listaServicios = new ArrayList<>(servicios);

        // 1. Llenar datos del cliente
        txtClienteNombre.setText(cliente.getNombres() + " " + cliente.getApellidos());
        txtClienteDoc.setText(String.valueOf(cliente.getNum_Doc_Identidad()));

        // 2. Llenar la tabla de servicios
        modelServicios.setRowCount(0);
        for (ServicioItem item : servicios) {
            modelServicios.addRow(new Object[]{item.getNombre(), String.format("%.2f", item.getPrecio())});
        }

        // 3. Calcular totales para una Boleta (por defecto)
        actualizarTotales(false);
    }

    /**
     * Calcula y muestra los montos (Subtotal, IGV, Total)
     */
    private void actualizarTotales(boolean esFactura) {
        double sumaTotal = 0.0;
        if(listaServicios != null) {
            for (ServicioItem item : listaServicios) {
                sumaTotal += item.getPrecio();
            }
        }

        if (esFactura) {
            total = sumaTotal;
            subtotal = total / 1.18;
            igv = total - subtotal;
        } else {
            subtotal = sumaTotal;
            igv = 0.0;
            total = sumaTotal;
        }

        txtSubtotal.setText(String.format("%.2f", subtotal));
        txtIGV.setText(String.format("%.2f", igv));
        txtTotalPagar.setText(String.format("%.2f", total));
    }

    /**
     * Lógica para el botón "Quitar Servicio"
     */
    private void quitarServicioSeleccionado() {
        int filaSeleccionada = tblServiciosEntrega.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Seleccione un servicio de la tabla para quitarlo.", 
                "Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String servicio = (String) modelServicios.getValueAt(filaSeleccionada, 0);
        double precio = Double.parseDouble(modelServicios.getValueAt(filaSeleccionada, 1).toString());
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar el servicio: " + servicio + "?",
            "Confirmar Eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirmacion == JOptionPane.YES_OPTION) {
            listaServicios.remove(filaSeleccionada);
            modelServicios.removeRow(filaSeleccionada);
            actualizarTotales(false);
        }
    }

    /**
     * Agregar servicio manualmente
     */
    private void agregarServicioRapido() {
        JTextField txtServicio = new JTextField(20);
        JTextField txtPrecio = new JTextField(10);
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Servicio:"));
        panel.add(txtServicio);
        panel.add(new JLabel("Precio (S/):"));
        panel.add(txtPrecio);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Agregar Servicio Rápido", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String nombre = txtServicio.getText().trim();
                double precio = Double.parseDouble(txtPrecio.getText().trim());
                
                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "El nombre del servicio no puede estar vacío.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (precio <= 0) {
                    JOptionPane.showMessageDialog(this, 
                        "El precio debe ser mayor a 0.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                ServicioItem nuevoServicio = new ServicioItem(nombre, precio);
                listaServicios.add(nuevoServicio);
                modelServicios.addRow(new Object[]{nombre, String.format("%.2f", precio)});
                actualizarTotales(false);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "El precio debe ser un número válido.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Validación de datos antes de procesar
     */
    private boolean validarDatosAntesDeProcesar(boolean esFactura) {
        if (clienteActual == null) {
            JOptionPane.showMessageDialog(this, 
                "No hay cliente seleccionado.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (listaServicios == null || listaServicios.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No hay servicios para procesar.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validar que el cliente tenga datos mínimos para factura
        if (esFactura) {
            if (clienteActual.getDireccion() == null || clienteActual.getDireccion().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Para generar una FACTURA el cliente debe tener una dirección registrada.", 
                    "Datos Incompletos", 
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Mostrar resumen antes de generar PDF
     */
    private void mostrarResumenAntesDeGenerar(boolean esFactura) {
        if (!validarDatosAntesDeProcesar(esFactura)) {
            return;
        }
        
        actualizarTotales(esFactura);
        
        StringBuilder resumen = new StringBuilder();
        resumen.append("<html><b>RESUMEN DEL COMPROBANTE</b><br><br>");
        resumen.append("Tipo: ").append(esFactura ? "FACTURA" : "BOLETA").append("<br>");
        resumen.append("Cliente: ").append(clienteActual.getNombres()).append(" ").append(clienteActual.getApellidos()).append("<br>");
        resumen.append("DNI/RUC: ").append(clienteActual.getNum_Doc_Identidad()).append("<br>");
        if (esFactura) {
            resumen.append("Dirección: ").append(clienteActual.getDireccion()).append("<br>");
        }
        resumen.append("Servicios:<br>");
        
        for (ServicioItem item : listaServicios) {
            resumen.append("• ").append(item.getNombre()).append(" - S/ ").append(String.format("%.2f", item.getPrecio())).append("<br>");
        }
        
        resumen.append("<br>");
        if (esFactura) {
            resumen.append("Subtotal: S/ ").append(String.format("%.2f", subtotal)).append("<br>");
            resumen.append("IGV (18%): S/ ").append(String.format("%.2f", igv)).append("<br>");
        }
        resumen.append("<b>TOTAL: S/ ").append(String.format("%.2f", total)).append("</b></html>");
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            resumen.toString(),
            "Confirmar Generación de " + (esFactura ? "Factura" : "Boleta"),
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.INFORMATION_MESSAGE);
    
        if (confirmacion == JOptionPane.OK_OPTION) {
            procesarPagoYGenerarPDF(esFactura);
        }
    }
    
    private void limpiarPanel() {
        this.clienteActual = null;
        this.listaServicios = new ArrayList<>();
        modelServicios.setRowCount(0);
        actualizarTotales(false);
        txtClienteNombre.setText("");
        txtClienteDoc.setText("");
    }

    /**
     * Lógica para el botón "Cancelar"
     */
    private void cancelarEntrega() {
        int resp = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro de cancelar esta transacción?\nLos datos no se guardarán.",
                "Cancelar Transacción", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE);
        
        if (resp == JOptionPane.YES_OPTION) {
            limpiarPanel();
            if (menuPrincipal != null) {
                menuPrincipal.volverAInicio();
            }
        }
    }

    /**
     * Lógica principal: Guarda en archivos y llama al generador de PDF.
     */
    private void procesarPagoYGenerarPDF(boolean esFactura) {
        String nuevoCodServicio = generarCodigoServicio();
        String fechaHoraActual = DateTimeFormatter.ofPattern(Constantes.FECHA_PATTERN + " HH:mm").format(LocalDateTime.now());
        
        StringBuilder descripcionServicios = new StringBuilder();
        for (int i = 0; i < listaServicios.size(); i++) {
            descripcionServicios.append(listaServicios.get(i).getNombre());
            if (i < listaServicios.size() - 1) {
                descripcionServicios.append(", ");
            }
        }

        String precioGuardado = esFactura ? String.format("%.2f", subtotal) : String.format("%.2f", total);

        String lineaServicio = String.join("|",
                nuevoCodServicio,
                clienteActual.getCodCliente(),
                descripcionServicios.toString(),
                "", "", "",
                precioGuardado,
                fechaHoraActual,
                (esFactura ? "FACTURA" : "BOLETA")
        );
        ArchivoUtil.escribirLinea(Constantes.RUTA_SERVICIOS, lineaServicio);

        String lineaEntrega = String.join("|",
                nuevoCodServicio,
                clienteActual.getNombres() + " " + clienteActual.getApellidos(),
                String.format("%.2f", total),
                fechaHoraActual
        );
        ArchivoUtil.escribirLinea(Constantes.RUTA_ENTREGAS, lineaEntrega);

        generarReciboPDF(nuevoCodServicio, fechaHoraActual, esFactura);

        JOptionPane.showMessageDialog(this, 
            (esFactura ? "Factura" : "Boleta") + " " + nuevoCodServicio + " generada exitosamente.",
            "Comprobante Generado",
            JOptionPane.INFORMATION_MESSAGE);
        
        if (menuPrincipal != null) {
            limpiarPanel();
            menuPrincipal.volverAInicio();
        }
    }

    /**
     * Genera el PDF (Boleta o Factura) dibujándolo con código.
     */
    private void generarReciboPDF(String codServicio, String fechaHora, boolean esFactura) {
        String tipoDocumento = esFactura ? "FACTURA" : "BOLETA";
        
        File recibosDir = new File("recibos");
        if (!recibosDir.exists()) { 
            if (!recibosDir.mkdirs()) {
                JOptionPane.showMessageDialog(this, 
                    "Error: No se pudo crear la carpeta 'recibos'", 
                    "Error de Sistema", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        String nombreArchivo = "recibos/" + tipoDocumento + "_" + codServicio + ".pdf";
        
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            
            PDType1Font fontNormal = PDType1Font.HELVETICA;
            PDType1Font fontBold = PDType1Font.HELVETICA_BOLD;
            
            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                // Configuración inicial
                float margin = 50;
                float yPosition = page.getMediaBox().getHeight() - margin;
                float pageWidth = page.getMediaBox().getWidth();
                float contentWidth = pageWidth - (2 * margin);
                
                // --- CABECERA MEJORADA ---
                cs.beginText();
                cs.setFont(fontBold, 18);
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("SAUNA KALOS SPA");
                cs.endText();
                
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(margin, yPosition - 15);
                cs.showText("Av. Principal 123 - Lima");
                cs.endText();
                
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(margin, yPosition - 28);
                cs.showText("Tel: (01) 234-5678 - RUC: 20123456789");
                cs.endText();
                
                // Cuadro del tipo de documento
                float docBoxY = yPosition - 60;
                cs.setLineWidth(1f);
                cs.addRect(pageWidth - margin - 150, docBoxY, 150, 50);
                cs.stroke();
                
                cs.beginText();
                cs.setFont(fontBold, 14);
                cs.newLineAtOffset(pageWidth - margin - 140, docBoxY + 30);
                cs.showText(tipoDocumento);
                cs.endText();
                
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(pageWidth - margin - 140, docBoxY + 15);
                cs.showText("Nº 001-" + codServicio.substring(4));
                cs.endText();
                
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(pageWidth - margin - 140, docBoxY + 5);
                cs.showText("Fecha: " + fechaHora.split(" ")[0]);
                cs.endText();
                
                yPosition -= 100;

                // --- DATOS DEL CLIENTE ---
                cs.setLineWidth(1f);
                cs.addRect(margin, yPosition - 70, contentWidth, 80);
                cs.stroke();
                
                yPosition -= 20;

                // Fila 1: Señor y Fecha
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(margin + 10, yPosition);
                cs.showText("Señor(es): " + clienteActual.getNombres() + " " + clienteActual.getApellidos());
                cs.endText();
                
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(margin + 300, yPosition);
                cs.showText("Fecha: " + fechaHora.split(" ")[0]);
                cs.endText();

                yPosition -= 20;

                // Fila 2: Dirección y Doc. Ident.
                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(margin + 10, yPosition);
                cs.showText("Dirección: " + (clienteActual.getDireccion() != null && !clienteActual.getDireccion().isEmpty() ? clienteActual.getDireccion() : "N/A"));
                cs.endText();

                cs.beginText();
                cs.setFont(fontNormal, 10);
                cs.newLineAtOffset(margin + 300, yPosition);
                cs.showText("Doc. Ident: " + String.valueOf(clienteActual.getNum_Doc_Identidad()));
                cs.endText();

                yPosition -= 40;

                // --- TABLA DE SERVICIOS (CABECERA) ---
                cs.setNonStrokingColor(0.9f);
                cs.addRect(margin, yPosition - 15, contentWidth, 20);
                cs.fill();
                cs.setNonStrokingColor(0f);

                float colCant = margin + 5;
                float colDesc = margin + 50;
                float colPUnit = margin + 350;
                float colImporte = margin + 430;

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(colCant, yPosition);
                cs.showText("CANT.");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(colDesc, yPosition);
                cs.showText("DESCRIPCIÓN");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(colPUnit, yPosition);
                cs.showText("P. UNIT.");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(colImporte, yPosition);
                cs.showText("IMPORTE");
                cs.endText();
                
                yPosition -= 25;
                cs.setFont(fontNormal, 10);

                // --- TABLA DE SERVICIOS (CONTENIDO) ---
                for(ServicioItem item : listaServicios) {
                    if (yPosition < margin + 100) break;

                    cs.beginText(); cs.newLineAtOffset(colCant, yPosition); cs.showText("1"); cs.endText();
                    cs.beginText(); cs.newLineAtOffset(colDesc, yPosition); cs.showText(item.getNombre()); cs.endText();
                    
                    double pUnit = esFactura ? item.getPrecio() / 1.18 : item.getPrecio();
                    cs.beginText(); cs.newLineAtOffset(colPUnit, yPosition); cs.showText(String.format("%.2f", pUnit)); cs.endText();
                    cs.beginText(); cs.newLineAtOffset(colImporte, yPosition); cs.showText(String.format("%.2f", pUnit)); cs.endText();

                    yPosition -= 5;
                    cs.moveTo(margin, yPosition);
                    cs.lineTo(margin + contentWidth, yPosition);
                    cs.stroke();

                    yPosition -= 15;
                }

                // --- TOTALES ---
                yPosition -= 20;
                
                float xTotalLabel = margin + 330;
                float xTotalValue = margin + 430;

                if (esFactura) {
                    // SUB-TOTAL
                    cs.beginText();
                    cs.setFont(fontNormal, 11);
                    cs.newLineAtOffset(xTotalLabel, yPosition); 
                    cs.showText("SUBTOTAL:"); 
                    cs.endText();

                    cs.beginText();
                    cs.setFont(fontNormal, 11);
                    cs.newLineAtOffset(xTotalValue, yPosition); 
                    cs.showText(String.format("S/ %.2f", subtotal)); 
                    cs.endText();

                    yPosition -= 20;

                    // IGV
                    cs.beginText();
                    cs.setFont(fontNormal, 11);
                    cs.newLineAtOffset(xTotalLabel, yPosition); 
                    cs.showText("IGV (18%):"); 
                    cs.endText();

                    cs.beginText();
                    cs.setFont(fontNormal, 11);
                    cs.newLineAtOffset(xTotalValue, yPosition); 
                    cs.showText(String.format("S/ %.2f", igv)); 
                    cs.endText();

                    yPosition -= 20;
                }

                // TOTAL
                cs.beginText();
                cs.setFont(fontBold, 12);
                cs.newLineAtOffset(xTotalLabel, yPosition); 
                cs.showText("TOTAL:"); 
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 12);
                cs.newLineAtOffset(xTotalValue, yPosition); 
                cs.showText(String.format("S/ %.2f", total)); 
                cs.endText();

                // --- PIE DE PÁGINA ---
                yPosition -= 50;
                cs.beginText();
                cs.setFont(fontNormal, 8);
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("¡Gracias por su preferencia!");
                cs.endText();

            }
            
            document.save(nombreArchivo);
            
            int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea abrir el " + tipoDocumento + " generado?",
                tipoDocumento + " Generado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
                
            if (opcion == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(new File(nombreArchivo));
            }
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Error al generar PDF: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Genera código de servicio
     */
    private String generarCodigoServicio() {
        String fechaHoy = new SimpleDateFormat(Constantes.FECHA_PATTERN).format(new Date());
        int nuevoNumero = 1; 
        
        List<String[]> servicios = ArchivoUtil.leerArchivo(Constantes.RUTA_SERVICIOS);
        
        if (!servicios.isEmpty()) {
            try {
                String[] ultimoServicio = servicios.get(servicios.size() - 1);
                String ultimoCodigo = ultimoServicio[0]; 
                String fechaUltimoServicio = ultimoServicio[7]; 
                
                String fechaCortaUltimo = fechaUltimoServicio.split(" ")[0];

                if (fechaCortaUltimo.equals(fechaHoy)) {
                    String parteNumerica = ultimoCodigo.substring(Constantes.PREFIJO_SERVICIO.length());
                    nuevoNumero = Integer.parseInt(parteNumerica) + 1;
                } else {
                    nuevoNumero = 1;
                }
            } catch (Exception e) {
                nuevoNumero = 1; 
            }
        }
        return Constantes.PREFIJO_SERVICIO + String.format("%04d", nuevoNumero);
    }
        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtClienteDoc = new javax.swing.JTextField();
        txtClienteNombre = new javax.swing.JTextField();
        txtSubtotal = new javax.swing.JTextField();
        txtTotalPagar = new javax.swing.JTextField();
        btnGenerarBoleta = new javax.swing.JButton();
        btnQuitarServicio = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblServiciosEntrega = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        txtIGV = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        btnGenerarFactura = new javax.swing.JButton();
        btnCancelarEntrega = new javax.swing.JButton();
        btnAgregarServicio = new javax.swing.JButton();

        setBackground(new java.awt.Color(204, 204, 204));
        setForeground(new java.awt.Color(204, 204, 204));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("DNI/RUC:");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 190, -1, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel2.setText("Cliente:");
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 140, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel3.setText("Servicios Solicitados:");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 420, -1, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel4.setText("Subtotal");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 230, -1, 20));

        txtClienteDoc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtClienteDocActionPerformed(evt);
            }
        });
        add(txtClienteDoc, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 190, 130, -1));
        add(txtClienteNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 140, 130, -1));
        add(txtSubtotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 230, 120, 20));
        add(txtTotalPagar, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 300, 140, 20));

        btnGenerarBoleta.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnGenerarBoleta.setText("Generar Boleta");
        btnGenerarBoleta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarBoletaActionPerformed(evt);
            }
        });
        add(btnGenerarBoleta, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 210, -1, -1));

        btnQuitarServicio.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnQuitarServicio.setText("Quitar Servicio");
        btnQuitarServicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarServicioActionPerformed(evt);
            }
        });
        add(btnQuitarServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 360, -1, -1));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel6.setText("Busque el servicio y confirme datos ");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 70, -1, -1));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel7.setText("Entrega de Servicio");
        add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 30, -1, -1));

        tblServiciosEntrega.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblServiciosEntrega);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 460, 570, 130));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel5.setText("IGV (18%)");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 260, -1, 20));
        add(txtIGV, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 260, 170, 20));

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel8.setText("TOTAL A PAGAR:");
        add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 300, -1, 20));

        btnGenerarFactura.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnGenerarFactura.setText("Generar Factura");
        add(btnGenerarFactura, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 150, -1, -1));

        btnCancelarEntrega.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnCancelarEntrega.setText("Cancelar");
        add(btnCancelarEntrega, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 280, -1, -1));

        btnAgregarServicio.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnAgregarServicio.setText("AgregarServicio");
        add(btnAgregarServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 360, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void btnQuitarServicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarServicioActionPerformed
       
    }//GEN-LAST:event_btnQuitarServicioActionPerformed

    private void txtClienteDocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtClienteDocActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtClienteDocActionPerformed

    private void btnGenerarBoletaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarBoletaActionPerformed
        
    }//GEN-LAST:event_btnGenerarBoletaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarServicio;
    private javax.swing.JButton btnCancelarEntrega;
    private javax.swing.JButton btnGenerarBoleta;
    private javax.swing.JButton btnGenerarFactura;
    private javax.swing.JButton btnQuitarServicio;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblServiciosEntrega;
    private javax.swing.JTextField txtClienteDoc;
    private javax.swing.JTextField txtClienteNombre;
    private javax.swing.JTextField txtIGV;
    private javax.swing.JTextField txtSubtotal;
    private javax.swing.JTextField txtTotalPagar;
    // End of variables declaration//GEN-END:variables
}
