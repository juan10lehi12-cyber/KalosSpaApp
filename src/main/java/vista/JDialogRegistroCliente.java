package vista;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*; // Importa todo Swing
import libreria.ArchivoUtil;
import libreria.Constantes;

public class JDialogRegistroCliente extends JDialog {

    
    private String codigoClienteAEditar; 

   
    public JDialogRegistroCliente(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        // --- 1. LLAMA AL DISEÑADOR ---
        initComponents(); // ESTA LÍNEA ES CLAVE

      
 
        this.codigoClienteAEditar = null; // Asegura que está en modo creación
        setTitle("Registrar Nuevo Cliente");
        
        txtTipoDoc.setText("DNI"); // Asumiendo que tu JTextField se llama 'txtTipoDoc'
    txtTipoDoc.setEditable(false); // Impide que el usuario lo edite
        txtCod.setText(generarNuevoCodigoCliente());
        txtCod.setEditable(false); // El código no se edita
        setLocationRelativeTo(null);
    }

   
    public JDialogRegistroCliente(JFrame parent, boolean modal, String codigoAEditar) {
        super(parent, modal);
        // --- 1. LLAMA AL DISEÑADOR ---
        initComponents(); // ESTA LÍNEA ES CLAVE

        // --- 2. Lógica Inicial para EDITAR ---
        this.codigoClienteAEditar = codigoAEditar;
        setTitle("Editar Cliente");
        // Asegúrate que el JTextField del código en el diseñador se llame 'txtCod'
        txtCod.setEditable(false); // El código no se edita

        cargarDatosCliente(); // Carga los datos existentes
    }


    // --- MÉTODOS DE LÓGICA (Se mantienen) ---

    /**
     * Carga los datos del cliente a editar en los campos del diseñador.
     */
    private void cargarDatosCliente() {
        // Asegúrate que los nombres (txtCod, txtNombres, etc.) coincidan con el diseñador
        List<String[]> clientes = ArchivoUtil.leerArchivo(Constantes.RUTA_CLIENTES);
        for (String[] campos : clientes) {
            // Asumiendo 7 campos: 0:Cod | 1:Nombres | 2:Apellidos | 3:TipoDoc | 4:NumDoc | 5:Telefono | 6:Direccion
            if (campos.length >= 7 && campos[0].equals(this.codigoClienteAEditar)) {
                txtCod.setText(campos[0]);
                txtNombres.setText(campos[1]);
                txtApellidos.setText(campos[2]);
                txtTipoDoc.setText(campos[3]);
                txtNumDoc.setText(campos[4]);
                txtTelefono.setText(campos[5]);
                txtDireccion.setText(campos[6]);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Error: No se pudieron cargar los datos del cliente.", "Error", JOptionPane.ERROR_MESSAGE);
        dispose();
    }

    /**
     * Genera el siguiente código de cliente (Ej: C001, C002).
     * (Este método se mantiene igual)
     */
    private String generarNuevoCodigoCliente() {
        List<String[]> clientes = ArchivoUtil.leerArchivo(Constantes.RUTA_CLIENTES);
        if (clientes.isEmpty()) {
            return "C001";
        }
        try {
            String[] ultimoCliente = clientes.get(clientes.size() - 1);
            if (ultimoCliente.length == 0 || ultimoCliente[0].trim().isEmpty() || ultimoCliente[0].length() <= 1) {
                 return "C" + String.format("%03d", clientes.size() + 1);
            }
            String ultimoCodigo = ultimoCliente[0];
            String parteNumerica = ultimoCodigo.substring(1);
            int nuevoNumero = Integer.parseInt(parteNumerica) + 1;
            return "C" + String.format("%03d", nuevoNumero);
        } catch (Exception e) {
            System.err.println("Error al generar código de cliente, usando fallback: " + e.getMessage());
            return "C" + String.format("%03d", clientes.size() + 1);
        }
    }

    /**
     * Procesa el guardado (Crear o Editar).
     * (Llamado por el evento del botón Guardar)
     */
    private void procesarGuardado() {
        // Asegúrate que los nombres (txtNombres, txtApellidos, etc.) coincidan con el diseñador
        if (txtNombres.getText().trim().isEmpty() || txtApellidos.getText().trim().isEmpty() || txtNumDoc.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombres, Apellidos y N° Documento son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String lineaDeDatos = String.join("|",
                txtCod.getText(),
                txtNombres.getText(),
                txtApellidos.getText(),
                txtTipoDoc.getText(),
                txtNumDoc.getText(),
                txtTelefono.getText(),
                txtDireccion.getText()
        );

        if (codigoClienteAEditar == null) { // Modo Crear
            ArchivoUtil.escribirLinea(Constantes.RUTA_CLIENTES, lineaDeDatos);
            JOptionPane.showMessageDialog(this, "Cliente registrado exitosamente.");
        } else { // Modo Editar
            actualizarLineaEnArchivo(lineaDeDatos);
            JOptionPane.showMessageDialog(this, "Cliente actualizado exitosamente.");
        }
        dispose(); // Cierra el JDialog
    }

    /**
     * Reemplaza la línea del cliente editado en el archivo.
     * (Este método se mantiene igual)
     */
    private void actualizarLineaEnArchivo(String nuevaLineaDeDatos) {
        String ruta = Constantes.RUTA_CLIENTES;
        List<String[]> lineasOriginales = ArchivoUtil.leerArchivo(ruta);
        List<String> lineasActualizadas = new ArrayList<>();
        for (String[] campos : lineasOriginales) {
            if (campos.length > 0 && campos[0].equals(this.codigoClienteAEditar)) {
                lineasActualizadas.add(nuevaLineaDeDatos);
            } else {
                lineasActualizadas.add(String.join("|", campos));
            }
        }
        ArchivoUtil.reescribirArchivoCompleto(ruta, lineasActualizadas);
    }
    
    // --- NO DEBE HABER NINGÚN "initComponents" NI "main" AQUÍ ---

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
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtCod = new javax.swing.JTextField();
        txtNombres = new javax.swing.JTextField();
        txtApellidos = new javax.swing.JTextField();
        txtTipoDoc = new javax.swing.JTextField();
        txtNumDoc = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("Código:");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 60, -1, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel2.setText("Nombres:");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 90, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel3.setText("Apellidos:");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 120, -1, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel4.setText("Tipo Doc.:");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 150, -1, -1));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel5.setText("N° Doc.:");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 180, -1, -1));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel6.setText("Teléfono");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 210, -1, -1));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel7.setText("Dirección:");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 240, -1, -1));
        getContentPane().add(txtCod, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 60, 100, -1));

        txtNombres.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombresActionPerformed(evt);
            }
        });
        getContentPane().add(txtNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 90, 100, -1));
        getContentPane().add(txtApellidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 120, 100, -1));
        getContentPane().add(txtTipoDoc, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 150, 100, -1));

        txtNumDoc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNumDocActionPerformed(evt);
            }
        });
        getContentPane().add(txtNumDoc, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 180, 100, -1));
        getContentPane().add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 210, 100, -1));
        getContentPane().add(txtDireccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 240, 100, -1));

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));
        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 0, 310, 280));

        btnGuardar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        getContentPane().add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 300, -1, -1));

        btnCancelar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        getContentPane().add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 300, 120, 30));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        procesarGuardado();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void txtNombresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombresActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombresActionPerformed

    private void txtNumDocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNumDocActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNumDocActionPerformed

    /**
     * @param args the command line arguments
     */
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCod;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtNumDoc;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTipoDoc;
    // End of variables declaration//GEN-END:variables
}
