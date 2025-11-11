/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package vista;

import java.util.List;
import javax.swing.*; // Importa todo Swing
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import libreria.ArchivoUtil;
import libreria.Cliente;
import libreria.Constantes;

public class PanelGestionClientes extends JPanel {
     
    private DefaultTableModel modelTabla;
    
    public PanelGestionClientes() {
        // --- 1. Llama al Diseñador ---
        initComponents(); // ESTA LÍNEA ES CLAVE

        // --- 2. Lógica Inicial (MANUAL) ---
        configurarTabla(); // Configura el modelo de tabla
        cargarTablaClientes(null); // Carga datos iniciales
        configurarEventosTabla(); // Configura el listener de selección
        btnEliminar.setEnabled(false);
        
        btnEditar.setEnabled(false); // Botón Editar empieza deshabilitado
    }
    
    private void configurarTabla() {
        // Asegúrate que la JTable en el diseñador se llame 'tblClientes'
        String[] columnas = {"Código", "Nombres", "Apellidos", "N° Documento", "Teléfono"};
        modelTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblClientes.setModel(modelTabla); // Asigna el modelo a la tabla del diseñador
    }

     /**
     * Configura el listener para habilitar/deshabilitar el botón Editar.
     */
    private void configurarEventosTabla() {
        tblClientes.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    boolean filaSeleccionada = (tblClientes.getSelectedRow() != -1);
                    btnEditar.setEnabled(filaSeleccionada);
                    btnEliminar.setEnabled(filaSeleccionada); // <-- AÑADE ESTA LÍNEA
                }
            }
        });
    }

  
    private void cargarTablaClientes(String filtro) {
        if (modelTabla == null) return; // Seguridad
        modelTabla.setRowCount(0);
        String filtroBusqueda = (filtro == null) ? "" : filtro.trim().toLowerCase();
        List<Cliente> clientes = ArchivoUtil.leerClientes(Constantes.RUTA_CLIENTES);

        for (Cliente cliente : clientes) {
            String nombreCompleto = (cliente.getNombres() + " " + cliente.getApellidos()).toLowerCase();
            String numDoc = String.valueOf(cliente.getNum_Doc_Identidad());

            if (filtroBusqueda.isEmpty() ||
                nombreCompleto.contains(filtroBusqueda) ||
                numDoc.contains(filtroBusqueda)) {

                Object[] fila = new Object[] {
                    cliente.getCodCliente(),
                    cliente.getNombres(),
                    cliente.getApellidos(),
                    numDoc,
                    cliente.getTelefono()
                };
                modelTabla.addRow(fila);
            }
        }
    }
    
    private boolean clienteTieneServicios(String codigoCliente) {
        List<String[]> servicios = ArchivoUtil.leerArchivo(Constantes.RUTA_SERVICIOS);
        
        // El código de cliente está en la columna 2 (índice 1) del archivo de servicios
        for (String[] servicio : servicios) {
            if (servicio.length > 1 && servicio[1].equals(codigoCliente)) {
                return true; // Encontramos un servicio. Detenemos la búsqueda.
            }
        }
        
        return false; // No se encontró ningún servicio para este cliente.
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        scrollTabla = new javax.swing.JScrollPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        btnEditar = new javax.swing.JButton();
        btnRegistrarNuevo = new javax.swing.JButton();
        btnBuscar = new javax.swing.JButton();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btnEliminar = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5"
            }
        ));
        jScrollPane2.setViewportView(tblClientes);

        scrollTabla.setViewportView(jScrollPane2);

        jPanel2.add(scrollTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 190, 450, 140));

        btnEditar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnEditar.setText("EDITAR SELECCIONADO");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });
        jPanel2.add(btnEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 100, -1, -1));

        btnRegistrarNuevo.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnRegistrarNuevo.setText("REGISTRAR NUEVO CLIENTE ");
        btnRegistrarNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarNuevoActionPerformed(evt);
            }
        });
        jPanel2.add(btnRegistrarNuevo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 100, -1, -1));

        btnBuscar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnBuscar.setText("BUSCAR");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        jPanel2.add(btnBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 40, -1, -1));

        lblBuscar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblBuscar.setText("BUSCAR POR NOMBRE O DNI.:");
        jPanel2.add(lblBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 40, -1, -1));

        txtBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarActionPerformed(evt);
            }
        });
        jPanel2.add(txtBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 40, 130, 30));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/IMG/pedologia.jpg"))); // NOI18N
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 10, 160, 430));

        btnEliminar.setText("ELIMINAR");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        jPanel2.add(btnEliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 140, -1, -1));

        add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 780, 440));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        
    cargarTablaClientes(txtBuscar.getText());
    
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
     
        int filaSeleccionada = tblClientes.getSelectedRow();
        if (filaSeleccionada == -1) { return; }
        String codigoAEditar = (String) modelTabla.getValueAt(filaSeleccionada, 0);
        JFrame framePadre = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialogRegistroCliente dialogEditar = new JDialogRegistroCliente(framePadre, true, codigoAEditar);
        dialogEditar.setVisible(true);
        cargarTablaClientes(null);
        btnEditar.setEnabled(false);
   
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnRegistrarNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarNuevoActionPerformed
       
        JFrame framePadre = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialogRegistroCliente dialog = new JDialogRegistroCliente(framePadre, true);
        dialog.setVisible(true);
        cargarTablaClientes(null);
    
    }//GEN-LAST:event_btnRegistrarNuevoActionPerformed

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
      int filaSeleccionada = tblClientes.getSelectedRow();
        if (filaSeleccionada == -1) { return; } // No hay nada seleccionado

        // Obtenemos los datos del cliente de la tabla
        String codigoCliente = (String) modelTabla.getValueAt(filaSeleccionada, 0);
        String nombreCliente = (String) modelTabla.getValueAt(filaSeleccionada, 1) + " " + (String) modelTabla.getValueAt(filaSeleccionada, 2);

        // --- ¡VERIFICACIÓN IMPORTANTE! ---
        // 1. Revisamos si el cliente tiene historial de servicios
        if (clienteTieneServicios(codigoCliente)) {
            JOptionPane.showMessageDialog(this, 
                "No se puede eliminar al cliente '" + nombreCliente + "'.\nPrimero debe anular o eliminar todos sus servicios registrados.", 
                "Acción Bloqueada", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Si no tiene servicios, pedimos confirmación
        int resp = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro de eliminar permanentemente al cliente?\n\nCódigo: " + codigoCliente + "\nNombre: " + nombreCliente + "\n\nEsta acción no se puede deshacer.", 
                "Confirmar Eliminación", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            // 3. Procedemos a eliminarlo
            try {
                // (Necesitarás este método en ArchivoUtil.java)
                ArchivoUtil.eliminarLineaPorCodigo(Constantes.RUTA_CLIENTES, codigoCliente, 0);
                
                JOptionPane.showMessageDialog(this, "Cliente eliminado exitosamente.", "Eliminado", JOptionPane.INFORMATION_MESSAGE);
                
                // Recargamos la tabla para que se vea el cambio
                cargarTablaClientes(null);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al eliminar el archivo: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
  
    }//GEN-LAST:event_btnEliminarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnRegistrarNuevo;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
